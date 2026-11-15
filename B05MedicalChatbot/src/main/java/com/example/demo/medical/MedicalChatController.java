package com.example.demo.medical;

/*
============================================================
MedicalChatController.java 파일 전체 용도
============================================================
- 의료 자문 챗봇의 본체. 04단원 ChatController 의 구조를 그대로 따르되,
  의료 도메인에 필요한 안전장치가 앞뒤로 더 붙었다.
============================================================
04단원과 비교한 처리 순서
============================================================
04단원                          05단원
─────────────────────────       ─────────────────────────────────
                              ① 안전 검사 — 응급/진단요구면 AI 없이 즉시 응답
① 문서 전부 가져오기           ② 의미 검색 — 1300건 중 상위 4건만
② 컨텍스트 3000자로 자르기      ③ 검색된 근거만 컨텍스트로
③ 프롬프트 조립                 ④ 프롬프트 조립 (의료용 규칙)
④ LLM 호출                     ⑤ LLM 호출
⑤ 중복 줄 제거                 ⑥ 중복 줄 제거
⑥ 관련성 검사                  ⑦ 근거 검증 — 검색 결과에 없는 주장이면 폐기
⑦ 링크 만들기                 ⑧ 출처 표시 + 면책 고지 부착
============================================================
가장 중요한 차이
============================================================
- ①번은 LLM 을 아예 거치지 않는다. 생명이 걸린 판단을 확률에 맡기지 않기 위해서다.
- 04단원은 틀리면 API 주소가 틀릴 뿐이지만, 여기서는 사람이 다칠 수 있다.
============================================================
*/

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/medical-chat")
public class MedicalChatController {

    private static final Logger log = LoggerFactory.getLogger(MedicalChatController.class);

    /** 검색해서 근거로 넣을 문서 수. 너무 많으면 답 쓸 자리가 없어진다. */
    private static final int TOP_K = 4;

    /** 근거 하나당 넣을 최대 글자 수 */
    private static final int SNIPPET_CHARS = 700;

    /** 근거 전체 합계 상한 (num-ctx 안에 들어가야 하므로) */
    private static final int MAX_CONTEXT_CHARS = 2400;

    private static final String NOT_FOUND =
            "죄송합니다. 제가 가진 의학 자료에서는 관련 내용을 찾지 못했습니다.\n"
            + "정확한 정보가 필요하시면 의료기관이나 보건소에 문의해 주세요.";

    private final ChatModel chatModel;
    private final MedicalSearchService searchService;
    private final MedicalSafetyGuard safetyGuard;

    public MedicalChatController(ChatModel chatModel,
                                 MedicalSearchService searchService,
                                 MedicalSafetyGuard safetyGuard) {
        this.chatModel = chatModel;
        this.searchService = searchService;
        this.safetyGuard = safetyGuard;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String question = request.message();
        log.info("=== 의료 상담 질문: {} ===", question);

        // ── ① 안전 검사 : AI 를 거치지 않고 즉시 판정 ──────────────
        MedicalSafetyGuard.Verdict verdict = safetyGuard.check(question);
        if (verdict.blocked()) {
            log.warn("안전장치 작동 [{}] 트리거='{}'", verdict.action(), verdict.trigger());
            return ResponseEntity.ok(new ChatResponse(
                    verdict.message(),
                    List.of(),
                    verdict.action().name(),
                    MedicalSafetyGuard.DISCLAIMER));
        }

        // ── ② 의미 검색 : 1300건 중 관련 있는 것만 ────────────────
        List<MedicalSearchService.Hit> hits = searchService.search(question, TOP_K);
        if (hits.isEmpty()) {
            // 근거가 없으면 LLM 을 부르지 않는다. 부르면 지어내기 때문이다.
            log.info("근거 문서 없음 → LLM 호출 생략");
            return ResponseEntity.ok(new ChatResponse(
                    NOT_FOUND, List.of(), "NO_EVIDENCE", MedicalSafetyGuard.DISCLAIMER));
        }

        // ── ②-b 근거가 "질문과" 관련 있는지 확인 ──────────────────
        // 임베딩 검색은 느슨해서, 질문과 상관없는 자료가 0.5~0.6 으로 걸리기도 한다.
        // 실제로 "다이어트 보조제"에 아토피 습진 문헌이 걸려 엉뚱한 답이 나온 적이 있다.
        if (!evidenceMatchesQuestion(question, hits)) {
            log.warn("검색은 됐지만 질문과 무관한 자료 → 답변하지 않음");
            return ResponseEntity.ok(new ChatResponse(
                    NOT_FOUND, List.of(), "NO_EVIDENCE", MedicalSafetyGuard.DISCLAIMER));
        }

        // ── ③ 검색된 근거만 컨텍스트로 ────────────────────────────
        String evidence = buildEvidence(hits);
        log.info("근거 {}건 / {}자 (최고 유사도 {})",
                hits.size(), evidence.length(), String.format("%.3f", hits.get(0).score()));

        // ── ④ 프롬프트 조립 ──────────────────────────────────────
        var systemMessage = new SystemMessage("""
                당신은 의학 정보 안내원입니다. 아래 규칙을 반드시 지키세요.

                1. 제공된 [의학 자료]에 있는 내용만 사용해 답하세요.
                2. 자료에 없는 내용은 절대 지어내지 마세요.
                3. 자료로 답할 수 없으면 "자료에서 찾을 수 없습니다"라고만 답하세요.
                4. 진단하지 마세요. 처방하지 마세요. 약 용량을 말하지 마세요.
                5. "당신의 병은 ~입니다" 같은 표현을 쓰지 마세요.
                6. 3~5문장으로 짧게, 쉬운 말로 답하세요.
                7. 전문용어를 쓰면 괄호로 쉬운 설명을 덧붙이세요.

                답변 형식: 설명만 쓰세요. 인사말·머리말·마크다운 기호를 쓰지 마세요.
                """);

        var userPrompt = """
                [의학 자료]
                %s

                [질문]
                %s

                위 자료만 근거로 3~5문장으로 답하세요.
                자료에 없으면 "자료에서 찾을 수 없습니다"라고 답하세요.
                """.formatted(evidence, question);

        try {
            // ── ⑤ LLM 호출 ──────────────────────────────────────
            var result = chatModel.call(new Prompt(List.of(systemMessage, new UserMessage(userPrompt))));
            String reply = result.getResult().getOutput().getContent();

            // ── ⑥ 중복 줄 제거 (작은 모델의 반복 버릇 억제) ────────
            reply = removeDuplicateLines(reply);

            // ── ⑦ 근거 검증 ────────────────────────────────────
            if (!isGrounded(reply, hits)) {
                log.warn("근거 검증 실패 → 답변 폐기");
                return ResponseEntity.ok(new ChatResponse(
                        NOT_FOUND, List.of(), "UNGROUNDED", MedicalSafetyGuard.DISCLAIMER));
            }

            // ── ⑧ 출처 + 고지 ──────────────────────────────────
            List<Citation> citations = hits.stream()
                    .map(h -> new Citation(
                            h.document().id(),
                            h.document().citation(),
                            Math.round(h.score() * 1000) / 1000.0))
                    .toList();

            return ResponseEntity.ok(new ChatResponse(
                    reply.trim(), citations, "ANSWERED", MedicalSafetyGuard.DISCLAIMER));

        } catch (Exception ex) {
            log.error("LLM 호출 중 오류", ex);
            return ResponseEntity.ok(new ChatResponse(
                    "죄송합니다. 지금은 답변을 만들 수 없습니다. 잠시 후 다시 시도해 주세요.",
                    List.of(), "ERROR", MedicalSafetyGuard.DISCLAIMER));
        }
    }

    /*
    ============================================================
    evidenceMatchesQuestion() 용도 — 실제 버그에서 배운 방어
    ============================================================
    문제 상황 (실제로 일어난 일)
    ------------------------------------------------------------
      질문   : "다이어트 보조제 추천해 주세요"
      검색   : 아토피 습진 보조제 문헌이 유사도 0.60 으로 걸림
      답변   : "아토피성 습진 치료를 위한 건강보조식품은 …"
      근거검증: 73% 통과 (답변이 근거에는 잘 기대고 있었으므로)

    답변이 근거에 기대는지는 확인했지만,
    그 근거가 "질문과" 맞는지는 아무도 확인하지 않았던 것이다.
    ------------------------------------------------------------
    해결
    ------------------------------------------------------------
    질문의 핵심 낱말이 근거 어딘가에 실제로 나타나는지 본다.
    "다이어트"가 아토피 문헌에 없으면 → 답하지 않는다.
    ------------------------------------------------------------
    04단원과의 관계
    ------------------------------------------------------------
    04단원 validateResponseRelevance 와 같은 발상이다.
    다만 04는 "답변 → 문서"를 봤고, 여기서는 "질문 → 근거"를 본다.
    검사 방향이 하나 더 늘어난 셈이다.
    ============================================================
    */
    /** 어느 질문에나 나오는 말들 — 주제를 가리키지 않으므로 판단에서 뺀다 */
    private static final List<String> STOPWORDS = List.of(
            "뭔가요", "무엇", "무슨", "어떻게", "어떤", "왜", "언제", "어디",
            "알려", "추천", "주세요", "하나요", "있나요", "인가요", "될까요",
            "좋을까요", "괜찮", "그리고", "정도", "경우", "관련", "대해", "대한"
    );

    private boolean evidenceMatchesQuestion(String question, List<MedicalSearchService.Hit> hits) {
        // 질문에서 2글자 이상 낱말만 추린다 (조사·기호 제거)
        List<String> terms = new ArrayList<>();
        for (String w : question.toLowerCase().split("[^가-힣a-z0-9]+")) {
            String t = w.replaceAll("(을|를|이|가|은|는|의|에|도|만|요|나요|인가요|해주세요|주세요)$", "");
            if (t.length() < 2) continue;
            final String term = t;
            if (STOPWORDS.stream().anyMatch(term::startsWith)) continue;   // 흔한 말 제외
            terms.add(term);
        }
        if (terms.isEmpty()) return true;      // 판단할 낱말이 없으면 통과시킨다

        String evidence = hits.stream()
                .map(h -> h.document().text())
                .reduce("", (a, b) -> a + " " + b)
                .toLowerCase();

        /*
         "하나라도 겹치면 통과"는 너무 느슨하다.

        실제로 겪은 일:
          질문 "다이어트 보조제 추천해 주세요"
          낱말 [다이어트, 보조제, 추천해] 중 "보조제" 하나가 겹쳐 통과
          → 아토피 습진 보조제 이야기를 다이어트 답변인 양 내놓았다.

        "보조제"는 흔한 말이고, 진짜 주제는 "다이어트"였다.
        그래서 가장 긴 낱말(= 대개 가장 구체적인 말)이 근거에 있는지를 본다.
        */
        String key = terms.stream()
                .max(java.util.Comparator.comparingInt(String::length))
                .orElse("");
        boolean keyFound = evidence.contains(key);
        long matched = terms.stream().filter(evidence::contains).count();

        log.info("질문 핵심어 '{}' 근거에 {} | 전체 {}개 중 {}개 일치 {}",
                key, keyFound ? "있음" : "없음", terms.size(), matched, terms);

        return keyFound;
    }

    /*
    ============================================================
    buildEvidence() 용도
    ============================================================
    - 검색된 문서를 번호 붙인 근거 목록으로 만든다.
    - 문서당 길이와 전체 길이를 모두 제한해 컨텍스트를 넘지 않게 한다.
    ============================================================
    */
    private String buildEvidence(List<MedicalSearchService.Hit> hits) {
        StringBuilder sb = new StringBuilder();
        int used = 0;
        int no = 1;
        for (var hit : hits) {
            String text = hit.document().text();
            if (text.length() > SNIPPET_CHARS) {
                text = text.substring(0, SNIPPET_CHARS) + "…";
            }
            String block = "(자료 %d · %s) %s%n".formatted(no++, hit.document().domain(), text);
            if (used + block.length() > MAX_CONTEXT_CHARS) break;
            sb.append(block);
            used += block.length();
        }
        return sb.toString().trim();
    }

    /*
    ============================================================
    isGrounded() 용도 — 05단원의 핵심 방어
    ============================================================
    - LLM 답변이 "검색된 근거에 실제로 기대고 있는지" 기계적으로 확인한다.
    - 방법: 답변에서 의미 있는 낱말을 뽑아, 근거 안에 얼마나 나타나는지 센다.
    - 겹치는 비율이 너무 낮으면 = 근거와 상관없는 말을 지어낸 것으로 보고 버린다.
    ============================================================
    한계도 알아 두기
    ============================================================
    - 이 방법은 "글자 겹침"이라 완벽하지 않다. 02단원의 그 한계와 같다.
    - 그래도 아무 검사도 없는 것보다는 훨씬 낫다.
      제대로 하려면 답변 문장마다 근거를 다시 임베딩 비교해야 하는데, 그만큼 느려진다.
    ============================================================
    */
    private boolean isGrounded(String reply, List<MedicalSearchService.Hit> hits) {
        if (reply == null || reply.isBlank()) return false;
        if (reply.contains("찾을 수 없")) return true;      // 모른다고 한 답은 통과

        String evidence = hits.stream()
                .map(h -> h.document().text())
                .reduce("", (a, b) -> a + " " + b)
                .toLowerCase();

        List<String> words = new ArrayList<>();
        for (String w : reply.toLowerCase().split("[^가-힣a-z0-9]+")) {
            if (w.length() >= 2) words.add(w);
        }
        if (words.isEmpty()) return false;

        long inEvidence = words.stream().filter(evidence::contains).count();
        double ratio = (double) inEvidence / words.size();
        log.info("근거 일치율 {}% ({}/{} 낱말)",
                Math.round(ratio * 100), inEvidence, words.size());

        // 30% 미만이면 근거와 동떨어진 답으로 본다
        return ratio >= 0.30;
    }

    /** 04단원과 동일 — 작은 모델이 같은 줄을 반복하는 것을 막는다 */
    private String removeDuplicateLines(String text) {
        if (text == null || text.isBlank()) return text;
        var seen = new java.util.LinkedHashSet<String>();
        var lines = new ArrayList<String>();
        for (String line : text.split("\n")) {
            if (line.trim().isEmpty()) continue;
            String normalized = line.replaceAll("^\\d+\\.\\s*", "").trim();
            if (seen.add(normalized)) lines.add(line);
        }
        return String.join("\n", lines);
    }

    // ── 입출력 ────────────────────────────────────────────────
    public record ChatRequest(@NotBlank String message) {}

    /**
     * @param reply      사용자에게 보여 줄 답변
     * @param citations  근거로 쓴 자료 (출처 표시용)
     * @param status     ANSWERED / EMERGENCY / REFUSE_DIAGNOSIS / NO_EVIDENCE / UNGROUNDED / ERROR
     * @param disclaimer 항상 함께 보내는 면책 고지
     */
    public record ChatResponse(String reply, List<Citation> citations,
                               String status, String disclaimer) {}

    public record Citation(String id, String label, double score) {}
}
