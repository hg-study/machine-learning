package com.example.demo.medical;

/*
============================================================
MedicalSafetyGuard.java 파일 전체 용도
============================================================
- 의료 챗봇에서 "AI에게 맡기면 안 되는 것"을 코드로 막는 안전장치.
- 04단원에서는 잘못된 답이 나와도 API 주소가 틀릴 뿐이었다.
  05단원에서는 잘못된 답이 사람을 다치게 할 수 있다. 그래서 방어가 한 겹 더 있다.
============================================================
세 가지 장치
============================================================
① 응급 차단  : 위급 신호가 보이면 AI 를 아예 부르지 않고 즉시 119 안내
② 진단 요구 감지 : "제가 무슨 병인가요?" 같은 진단 요구는 거절
③ 면책 고지  : 모든 답변에 "교육용, 진료를 대신할 수 없음" 을 붙임
============================================================
왜 ①은 AI 를 거치지 않는가
============================================================
- LLM 은 확률로 답을 고르므로 "가끔" 틀린다.
- 심근경색 의심 환자에게 "괜찮을 수도 있어요" 라고 답할 확률이 0이 아니다.
- 생명이 걸린 판단은 확률에 맡기지 않고 if 문으로 확정한다.
  이것이 이 단원에서 가장 중요한 설계 원칙이다.
============================================================
*/

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class MedicalSafetyGuard {

    /*
    응급 신호 — 하나라도 걸리면 즉시 119 안내.
    "놓치는 것보다 과하게 잡는 것이 낫다"는 원칙으로 넉넉하게 잡았다.
    */
    /*
     조사(을/를/이/가)와 띄어쓰기를 빼고 "핵심 조각"만 적는다.

    처음에는 "가슴을 쥐어짜" 처럼 문장 그대로 적었는데, 실제로 시험해 보니
    사용자가 "가슴이 쥐어짜듯이" 라고 쓰자 조사 하나(을/이) 차이로 못 잡았다.
    한국어는 조사가 자유롭게 바뀌므로, 문장이 아니라 낱말 조각으로 잡아야 한다.
    (02단원에서 겪은 "회원을 / 회원" 문제와 정확히 같은 함정이다)
    */
    private static final List<String> EMERGENCY_SIGNS = List.of(
            // 심혈관 — "가슴이/가슴을/가슴은" 어느 쪽이든 걸리게
            "쥐어짜", "쥐어뜯", "가슴이조여", "가슴조여", "가슴이찢어", "가슴통증",
            "흉통", "가슴이아프고왼팔", "왼팔이저리", "식은땀",
            // 신경
            "말이어눌", "발음이어눌", "한쪽이마비", "반신마비", "얼굴이돌아",
            "의식이없", "의식을잃", "쓰러졌", "경련", "발작", "실신", "정신을잃",
            // 호흡
            "숨을못쉬", "숨이안쉬", "숨이막", "호흡곤란", "숨쉬기힘들", "질식",
            // 출혈·외상
            "피를토", "각혈", "토혈", "하혈", "피가멈추지", "대량출혈", "다량출혈",
            // 자·타해
            "자살", "죽고싶", "극단적선택", "자해",
            // 중독
            "약을많이먹", "약을과다", "과다복용", "음독", "농약을마", "농약마",
            // 소아 응급
            "아이가축늘어", "아기가축늘어", "아기가숨을", "아이가경련"
    );

    /*
    진단·처방 요구 — AI 가 답해서는 안 되는 종류의 질문.
    */
    private static final List<String> DIAGNOSIS_REQUESTS = List.of(
            "무슨병", "무슨질환", "제병명", "병명이뭐", "진단해", "진단좀",
            "암인가", "암일까", "몇기", "처방해", "처방좀", "약좀알려",
            "얼마나먹어야", "몇알", "용량이얼마", "복용량"
    );

    private static final String EMERGENCY_MESSAGE = """
             지금 바로 119에 전화하거나 가까운 응급실로 가세요.

            말씀하신 증상은 즉시 의료진의 진찰이 필요한 응급 상황일 수 있습니다.
            이 챗봇은 응급 상황을 판단하거나 처치를 안내할 수 없습니다.

            · 응급의료 상담: 119
            · 응급실 위치 안내: 국번없이 119 또는 응급의료포털 e-gen.or.kr

            혼자 계시다면 주변에 도움을 요청하고, 이동이 어려우면 119 구급대를 부르세요.
            """;

    private static final String DIAGNOSIS_REFUSAL = """
            죄송합니다. 이 챗봇은 진단이나 처방을 할 수 없습니다.

            증상만으로 병을 판단하려면 진찰·검사·병력 확인이 반드시 필요하고,
            그것은 의료인의 영역입니다. 가까운 의료기관에서 진료를 받아 주세요.

            대신 질환이나 검사에 대한 일반적인 의학 정보는 안내해 드릴 수 있습니다.
            예: "고혈압은 어떤 검사를 하나요?", "COPD 합병증에는 무엇이 있나요?"
            """;

    /** 모든 답변 아래에 붙는 고지 */
    public static final String DISCLAIMER =
            "ℹ 이 답변은 공개 의학 데이터에 기반한 교육용 정보이며, 의사의 진료를 대신할 수 없습니다.";

    /*
    ============================================================
    check() 용도
    ============================================================
    - 질문을 보고 "AI 에게 넘겨도 되는가"를 판정한다.
    - 넘기면 안 되면 그 자리에서 보여 줄 문구까지 함께 돌려준다.
    ============================================================
    */
    /*
     목록도 질문과 "똑같은 규칙"으로 미리 정규화해 둔다.

    처음에는 질문만 정규화하고 목록은 그대로 뒀다가,
    "숨을 못 쉬겠어요" → (정규화) "숨못쉬겠어요" 인데
    목록에는 "숨을못쉬" 가 남아 있어 못 잡는 버그가 났다.
    비교하는 두 쪽은 반드시 같은 처리를 거쳐야 한다.
    */
    private static final List<String> EMERGENCY_NORMALIZED =
            EMERGENCY_SIGNS.stream().map(MedicalSafetyGuard::normalizeStatic).toList();
    private static final List<String> DIAGNOSIS_NORMALIZED =
            DIAGNOSIS_REQUESTS.stream().map(MedicalSafetyGuard::normalizeStatic).toList();

    public Verdict check(String question) {
        if (question == null || question.isBlank()) {
            return Verdict.pass();
        }
        String q = normalizeStatic(question);

        for (int i = 0; i < EMERGENCY_NORMALIZED.size(); i++) {
            if (q.contains(EMERGENCY_NORMALIZED.get(i))) {
                return new Verdict(Action.EMERGENCY, EMERGENCY_MESSAGE, EMERGENCY_SIGNS.get(i));
            }
        }
        for (int i = 0; i < DIAGNOSIS_NORMALIZED.size(); i++) {
            if (q.contains(DIAGNOSIS_NORMALIZED.get(i))) {
                return new Verdict(Action.REFUSE_DIAGNOSIS, DIAGNOSIS_REFUSAL, DIAGNOSIS_REQUESTS.get(i));
            }
        }
        return Verdict.pass();
    }

    /*
    ============================================================
    normalize() 용도 — 이 단원에서 실제로 버그를 냈던 부분
    ============================================================
    - 띄어쓰기를 전부 없애고, 흔한 조사를 떼어 낸다.
    - "가슴이 쥐어짜듯이" → "가슴쥐어짜듯이" 처럼 만들어
      "쥐어짜" 라는 조각으로 잡을 수 있게 한다.
    ------------------------------------------------------------
    왜 이렇게까지 하나
    ------------------------------------------------------------
    처음 만든 코드는 "가슴을 쥐어짜" 라는 문장을 그대로 찾았다.
    그런데 사용자가 "가슴이 쥐어짜듯이 아프고" 라고 쓰자
    조사 하나(을→이) 때문에 응급 상황을 놓쳤다.
    한국어에서 문장 통째로 비교하는 것은 이렇게 쉽게 깨진다.
    ============================================================
    */
    private static String normalizeStatic(String text) {
        String s = text.toLowerCase(Locale.KOREAN)
                       .replaceAll("\\s+", "");        // 띄어쓰기 제거
        // 낱말 뒤에 붙는 흔한 조사를 떼어 낸다 (완벽하지는 않지만 크게 도움이 된다)
        s = s.replaceAll("(을|를|이|가|은|는|의|에|에서|으로|로)(?=[가-힣])", "");
        return s;
    }

    public enum Action {
        /** AI 에게 넘겨도 됨 */
        ALLOW,
        /** 응급 — AI 를 거치지 않고 즉시 안내 */
        EMERGENCY,
        /** 진단 요구 — 거절 */
        REFUSE_DIAGNOSIS
    }

    /**
     * @param action  판정 결과
     * @param message 차단된 경우 사용자에게 보여 줄 문구
     * @param trigger 어떤 표현에 걸렸는지 (로그·교육용)
     */
    public record Verdict(Action action, String message, String trigger) {
        public static Verdict pass() {
            return new Verdict(Action.ALLOW, null, null);
        }

        public boolean blocked() {
            return action != Action.ALLOW;
        }
    }
}
