package com.example.demo.medical;

/*
============================================================
EmbeddingClient.java 파일 전체 용도
============================================================
- Ollama 의 임베딩 창구(/api/embed)에 글을 보내 "숫자 목록(벡터)"을 받아 오는 담당.
- 임베딩 = 글의 뜻을 숫자 여러 개로 바꾼 것.
  뜻이 비슷한 글은 숫자도 비슷해진다. 그래서 뺄셈으로 "가깝다"를 잴 수 있다.
============================================================
왜 Spring AI 를 안 쓰고 직접 호출하나
============================================================
- 교재가 쓰는 Spring AI 1.0.0-M4(시험판)는 임베딩 API 가 아직 불안정하다.
- 요청 형태가 { "model": ..., "input": [...] } 로 아주 단순해서
  직접 부르는 편이 오히려 이해하기 쉽다. 04단원에서 배운 REST 호출 그대로다.
============================================================
*/

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class EmbeddingClient {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingClient.class);

    private final RestTemplate restTemplate;
    private final String endpoint;
    private final String model;

    public EmbeddingClient(RestTemplateBuilder builder,
                           @Value("${medical.embedding.base-url:http://localhost:11434}") String baseUrl,
                           @Value("${medical.embedding.model:bge-m3}") String model) {
        // 1300건을 배치로 보내면 한 번에 수십 초가 걸릴 수 있어 넉넉히 잡는다
        this.restTemplate = builder
                .connectTimeout(Duration.ofSeconds(10))
                .readTimeout(Duration.ofMinutes(5))
                .build();
        this.endpoint = baseUrl.replaceAll("/+$", "") + "/api/embed";
        this.model = model;
    }

    /*
    ============================================================
    embed() 용도
    ============================================================
    - 글 여러 개를 한 번에 보내 벡터 여러 개를 받는다(배치).
    - 하나씩 보내는 것보다 훨씬 빠르다.
    ============================================================
    */
    @SuppressWarnings("unchecked")
    public List<double[]> embed(List<String> texts) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of("model", model, "input", texts);
        Map<String, Object> response =
                restTemplate.postForObject(endpoint, new HttpEntity<>(body, headers), Map.class);

        if (response == null || !(response.get("embeddings") instanceof List<?> raw)) {
            throw new IllegalStateException("임베딩 응답 형식이 예상과 다릅니다: " + response);
        }

        List<double[]> out = new ArrayList<>(raw.size());
        for (Object row : raw) {
            if (row instanceof List<?> nums) {
                double[] v = new double[nums.size()];
                for (int i = 0; i < nums.size(); i++) {
                    v[i] = ((Number) nums.get(i)).doubleValue();
                }
                out.add(v);
            }
        }
        return out;
    }

    /** 기동 시 임베딩 서버가 살아 있는지 확인용 */
    public boolean isAvailable() {
        try {
            embed(List.of("테스트"));
            return true;
        } catch (Exception ex) {
            log.warn("임베딩 서버에 연결할 수 없습니다: {}", ex.getMessage());
            return false;
        }
    }
}
