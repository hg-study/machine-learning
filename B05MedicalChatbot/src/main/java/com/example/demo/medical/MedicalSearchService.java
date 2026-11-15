package com.example.demo.medical;

/*
============================================================
MedicalSearchService.java 파일 전체 용도
============================================================
- 의학 지식 1300건을 "의미로" 검색하는 엔진.
- 04단원의 VectorSearchService 와 결정적으로 다른 점:
    04 : 글자가 겹치는 만큼 점수를 준다(BoW). 만들어만 놓고 쓰지 않았다.
    05 : 임베딩 모델(bge-m3)로 뜻을 숫자로 바꿔 비교한다. 실제로 쓴다.
============================================================
왜 05단원에서는 검색이 필수인가
============================================================
- 04단원은 API 설명 15개(약 700자)라 "전부 프롬프트에 넣기"가 가능했다.
- 05단원은 지식이 1300건, 약 180만 자다. 컨텍스트 한도의 약 600배.
- 즉 "전부 넣기"가 물리적으로 불가능하므로 골라 넣어야 한다.
============================================================
동작 순서
============================================================
1) 앱 기동 시 index() 가 문서 1300건을 임베딩으로 바꿔 보관 (수 분 소요)
2) 질문이 오면 질문도 임베딩으로 바꾼다
3) 코사인 유사도가 높은 순으로 정렬해 상위 K건만 돌려준다
============================================================
*/

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class MedicalSearchService {

    private static final Logger log = LoggerFactory.getLogger(MedicalSearchService.class);

    /**
     * 이 값보다 유사도가 낮으면 "관련 없음"으로 보고 버린다.
     * 너무 높으면 답할 수 있는 질문도 못 찾고,
     * 너무 낮으면 엉뚱한 문서를 근거랍시고 들이민다.
     */
    private static final double MIN_SIMILARITY = 0.45;

    /** 한 번에 임베딩을 요청할 문서 수 (너무 크면 타임아웃) */
    private static final int BATCH_SIZE = 16;

    private final EmbeddingClient embeddingClient;
    private final ObjectMapper mapper = new ObjectMapper();

    /** 임베딩 결과를 저장해 둘 파일. 두 번째 실행부터는 여기서 읽는다. */
    private final String cacheFile;

    /** 캐시가 어느 모델로 만들어졌는지 기록해 두기 위한 이름 */
    private final String embeddingModelName;

    /** 인덱싱 결과. 통째로 교체하므로 검색 중에 바뀌어도 안전하다. */
    private final AtomicReference<List<Indexed>> indexed = new AtomicReference<>(List.of());

    public MedicalSearchService(EmbeddingClient embeddingClient,
                                @Value("${medical.embedding.cache-file:medical-embeddings.json}") String cacheFile,
                                @Value("${medical.embedding.model:paraphrase-multilingual}") String embeddingModelName) {
        this.embeddingClient = embeddingClient;
        this.cacheFile = cacheFile;
        this.embeddingModelName = embeddingModelName;
    }

    /*
    ============================================================
    index() 용도
    ============================================================
    - 문서 목록을 받아 전부 임베딩으로 바꿔 보관한다.
    - 1300건이면 CPU 기준 수 분이 걸리므로, 진행 상황을 로그로 남긴다.
    ============================================================
    */
    public void index(List<MedicalDocument> docs) {
        if (docs == null || docs.isEmpty()) {
            indexed.set(List.of());
            log.warn("인덱싱할 의학 지식이 없습니다.");
            return;
        }

        // ── 캐시가 있으면 그대로 쓴다 (두 번째 실행부터는 즉시 기동) ──
        List<Indexed> cached = loadCache(docs);
        if (cached != null) {
            indexed.set(cached);
            log.info("의학 지식 {}건을 캐시에서 불러왔습니다. ({})", cached.size(), cacheFile);
            return;
        }

        log.warn("임베딩 캐시가 없어 새로 만듭니다. CPU 기준 20~40분이 걸립니다.");
        log.warn("한 번만 만들면 다음 실행부터는 즉시 뜹니다. ({})", cacheFile);

        long started = System.currentTimeMillis();
        List<Indexed> built = new ArrayList<>(docs.size());

        for (int i = 0; i < docs.size(); i += BATCH_SIZE) {
            List<MedicalDocument> chunk = docs.subList(i, Math.min(i + BATCH_SIZE, docs.size()));
            List<String> texts = chunk.stream()
                    // 임베딩 모델의 입력 길이 한계를 고려해 앞부분만 사용
                    .map(d -> d.text().length() > 1500 ? d.text().substring(0, 1500) : d.text())
                    .toList();
            try {
                List<double[]> vectors = embeddingClient.embed(texts);
                for (int j = 0; j < chunk.size() && j < vectors.size(); j++) {
                    built.add(new Indexed(chunk.get(j), normalize(vectors.get(j))));
                }
            } catch (Exception ex) {
                log.error("임베딩 실패 (문서 {}~{}) — 이 구간은 건너뜁니다.", i, i + chunk.size(), ex);
            }
            if ((i / BATCH_SIZE) % 10 == 0) {
                log.info("  의학 지식 인덱싱 {}/{}", Math.min(i + BATCH_SIZE, docs.size()), docs.size());
            }
        }

        indexed.set(List.copyOf(built));
        log.info("의학 지식 {}건 인덱싱 완료 ({}초)",
                built.size(), (System.currentTimeMillis() - started) / 1000);
        saveCache(built);
    }

    /*
    ============================================================
    임베딩 캐시 — 왜 필요한가
    ============================================================
    - 1300건 임베딩에 CPU 로 30분 안팎이 걸린다.
    - 서버를 켤 때마다 30분을 기다릴 수는 없다.
    - 그래서 한 번 계산한 결과를 파일로 저장해 두고 다음부터는 읽기만 한다.
    - 05단원 교재의 "캐싱" 주제이자, YOLO 05단원의 마스크 캐싱과 같은 발상이다.
    ============================================================
    캐시가 어긋나지 않게 하는 법
    ============================================================
    - 문서가 바뀌었는데 옛날 캐시를 쓰면 엉뚱한 검색 결과가 나온다.
    - 그래서 "문서 개수 + 모델 이름"을 함께 저장해 두고, 다르면 캐시를 버린다.
    ============================================================
    */
    private List<Indexed> loadCache(List<MedicalDocument> docs) {
        Path path = Path.of(cacheFile);
        if (!Files.isRegularFile(path)) return null;
        try {
            JsonNode root = mapper.readTree(Files.readString(path, StandardCharsets.UTF_8));
            if (root.path("count").asInt(-1) != docs.size()) {
                log.warn("캐시의 문서 수가 달라 무시합니다. (캐시 {} / 현재 {})",
                        root.path("count").asInt(-1), docs.size());
                return null;
            }
            if (!embeddingModelName.equals(root.path("model").asText(""))) {
                log.warn("캐시의 임베딩 모델이 달라 무시합니다.");
                return null;
            }
            JsonNode vectors = root.path("vectors");
            if (!vectors.isArray() || vectors.size() != docs.size()) return null;

            List<Indexed> out = new ArrayList<>(docs.size());
            for (int i = 0; i < docs.size(); i++) {
                JsonNode row = vectors.get(i);
                double[] v = new double[row.size()];
                for (int j = 0; j < row.size(); j++) v[j] = row.get(j).asDouble();
                out.add(new Indexed(docs.get(i), v));   // 저장할 때 이미 정규화해 둔다
            }
            return List.copyOf(out);
        } catch (Exception ex) {
            log.warn("캐시를 읽지 못해 새로 인덱싱합니다: {}", ex.getMessage());
            return null;
        }
    }

    private void saveCache(List<Indexed> built) {
        try {
            List<double[]> vectors = built.stream().map(Indexed::vector).toList();
            var payload = new java.util.LinkedHashMap<String, Object>();
            payload.put("model", embeddingModelName);
            payload.put("count", built.size());
            payload.put("vectors", vectors);
            Files.writeString(Path.of(cacheFile),
                    mapper.writeValueAsString(payload), StandardCharsets.UTF_8);
            log.info("임베딩 캐시를 저장했습니다: {}", cacheFile);
        } catch (Exception ex) {
            log.warn("캐시 저장 실패(동작에는 지장 없음): {}", ex.getMessage());
        }
    }

    /*
    ============================================================
    search() 용도
    ============================================================
    - 질문과 뜻이 가까운 문서를 상위 topK 건 돌려준다.
    - 유사도가 기준에 못 미치면 아무것도 돌려주지 않는다(=모른다고 말하게 만든다).
    ============================================================
    */
    public List<Hit> search(String question, int topK) {
        List<Indexed> docs = indexed.get();
        if (docs.isEmpty() || question == null || question.isBlank()) {
            return Collections.emptyList();
        }

        double[] qv;
        try {
            qv = normalize(embeddingClient.embed(List.of(question)).get(0));
        } catch (Exception ex) {
            log.error("질문 임베딩 실패 — 검색을 건너뜁니다.", ex);
            return Collections.emptyList();
        }

        List<Hit> hits = docs.stream()
                .map(d -> new Hit(d.document(), cosine(qv, d.vector())))
                .filter(h -> h.score() >= MIN_SIMILARITY)
                .sorted(Comparator.comparingDouble(Hit::score).reversed())
                .limit(Math.max(topK, 1))
                .toList();

        if (hits.isEmpty()) {
            log.info("질문 '{}' — 기준({}) 이상 문서 없음", question, MIN_SIMILARITY);
        } else {
            log.info("질문 '{}' — {}건 검색 (최고 {})",
                    question, hits.size(), String.format("%.3f", hits.get(0).score()));
        }
        return hits;
    }

    public int size() {
        return indexed.get().size();
    }

    /*
    ============================================================
    수학 부분 — 딱 두 개뿐이다
    ============================================================
    normalize : 벡터의 길이를 1로 맞춘다(정규화).
                이러면 코사인 유사도가 그냥 곱해서 더하기가 된다.
    cosine    : 두 벡터가 같은 방향을 볼수록 1에 가깝다.
    ============================================================
    */
    private double[] normalize(double[] v) {
        double sum = 0;
        for (double x : v) sum += x * x;
        double n = Math.sqrt(sum);
        if (n == 0) return v;
        double[] out = new double[v.length];
        for (int i = 0; i < v.length; i++) out[i] = v[i] / n;
        return out;
    }

    private double cosine(double[] a, double[] b) {
        int len = Math.min(a.length, b.length);
        double dot = 0;
        for (int i = 0; i < len; i++) dot += a[i] * b[i];
        return dot;
    }

    /** 문서 + 그 문서의 임베딩 */
    private record Indexed(MedicalDocument document, double[] vector) {}

    /** 검색 결과 한 건 (문서 + 유사도) */
    public record Hit(MedicalDocument document, double score) {}
}
