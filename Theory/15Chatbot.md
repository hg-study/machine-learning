# Chatbot

- [챗봇 구성](#챗봇-구성)
- [Swagger 문서화](#swagger-문서화)
- [Ollama 서버](#ollama-서버)
- [Spring AI 연동](#spring-ai-연동)
- [문서 기반 답변](#문서-기반-답변)
- [임베딩과 벡터 검색](#임베딩과-벡터-검색)
- [의료 챗봇](#의료-챗봇)

<br>

---

### 챗봇 구성

> Spring Boot가 질문을 로컬 LLM(Ollama)에 보내고 답을 화면에 돌려주는 챗봇이다.

<br>

```
브라우저(index.html, JS) -> Spring Boot(ChatController) -> Ollama(gemma2:2b) -> 응답
```

<br>

| 단계 | 프로젝트 | 내용 |
| --- | --- | --- |
| 1 | B01SwaggerInit | Swagger UI가 붙은 데모 REST API |
| 2 | B02SwaggerDoc | API 문서를 읽어 질문과 연결하는 화면 |
| 3 | B03ChatbotBasic | Ollama에 질문을 보내는 단순 채팅 API |
| 3 | B03OllamaServer | Ollama를 Docker로 띄우는 구성 |
| 4 | B04TunedChatbot | 문서 검색과 프롬프트를 조정한 챗봇 |
| 5 | B05MedicalChatbot | 의료 지식 문서를 임베딩 검색해 답하는 챗봇 |

---

### Swagger 문서화

> Swagger는 REST API를 문서화하고 화면에서 호출하는 도구다.

`springdoc-openapi-starter-webmvc-ui`를 추가하면 `/swagger-ui/index.html`, `/v3/api-docs`가 열리며 `@Tag`, `@Operation`으로 설명을 붙인다.

<br>

- 예제 코드: [Swagger 데모 컨트롤러](../B01SwaggerInit/src/main/java/com/example/demo/controller/SwaggerDemoController.java), [문서 연동 화면 스크립트](../B02SwaggerDoc/src/main/resources/static/js/doc-chat.js)

---

### Ollama 서버

> Ollama는 LLM을 로컬에서 실행해 HTTP API(포트 11434)로 제공한다.

- `ollama pull 모델명`, `ollama serve`
- `start.sh`가 서버를 띄우고 `gemma2:2b`를 받음
- 모델 파일은 볼륨에 보관

<br>

| 설정 | 의미 |
| --- | --- |
| `OLLAMA_ORIGINS=*` | 다른 출처의 호출 허용 |
| `OLLAMA_KEEP_ALIVE=20m` | 모델을 메모리에 유지하는 시간 |
| `OLLAMA_NUM_PARALLEL=1` | 동시에 처리할 요청 수 |
| `ollama-models` 볼륨 | 내려받은 모델 보관 |

<br>

- 예제 코드: [Dockerfile](../B03OllamaServer/Dockerfile), [compose 파일](../B03OllamaServer/docker-compose.yml), [start.sh](../B03OllamaServer/start.sh)

---

### Spring AI 연동

> Spring AI는 LLM 호출을 스프링 방식으로 감싼 라이브러리다.

`spring-ai-ollama-spring-boot-starter`와 설정을 넣으면 `ChatModel`이 주입되고 `call()`로 응답을 받는다.

<br>

| 옵션 | 의미 |
| --- | --- |
| `temperature` | 낮을수록 같은 질문에 같은 답을 내는 결정적 응답 |
| `top-p`, `top-k` | 다음 단어 후보를 확률 누적 또는 개수로 제한 |
| `repeat-penalty` | 같은 표현 반복을 억제 |
| `num-predict` | 생성할 최대 토큰 수 |
| `num-ctx` | 한 번에 볼 수 있는 문맥 길이 |

<br>

- 예제 코드: [단순 채팅 컨트롤러](../B03ChatbotBasic/src/main/java/com/example/demo/controller/SimpleChatController.java), [설정 파일](../B05MedicalChatbot/src/main/resources/application.properties)

---

### 문서 기반 답변

> RAG는 필요한 문서를 먼저 찾아 프롬프트에 함께 넣는 방식이다.

- 서버의 `/v3/api-docs`를 색인해 관련 API만 넣음
- 답의 경로를 확인하고 중복 줄 제거, Swagger 링크 추가
- 대화 기록은 주기적으로 정리

<br>

- 예제 코드: [채팅 컨트롤러](../B04TunedChatbot/src/main/java/com/example/demo/chat/ChatController.java), [OpenAPI 문서 로더](../B05MedicalChatbot/src/main/java/com/example/demo/chat/support/OpenApiDocumentLoader.java), [세션 서비스](../B05MedicalChatbot/src/main/java/com/example/demo/chat/ChatSessionService.java)

---

### 임베딩과 벡터 검색

> 임베딩은 문장을 벡터로 바꾼 것이며 뜻이 비슷하면 방향이 가깝다.

코사인 유사도가 높은 문서를 찾고, 문서 임베딩은 `medical-embeddings.json`에 캐시한다.

<br>

```
유사도(a, b) = (a . b) / (|a| * |b|)
```

<br>

- 예제 코드: [벡터 검색 서비스](../B05MedicalChatbot/src/main/java/com/example/demo/chat/support/VectorSearchService.java), [임베딩 클라이언트](../B05MedicalChatbot/src/main/java/com/example/demo/medical/EmbeddingClient.java)

---

### 의료 챗봇

> 의료 챗봇은 `medical-data`에서 가장 가까운 문서를 근거로 답한다.

진단과 처방 질문은 막고 상담을 안내하며, 근거가 없으면 모른다고 답한다.

<br>

| 구성 | 역할 |
| --- | --- |
| MedicalKnowledgeLoader | 지식 문서 읽기와 분할 |
| EmbeddingClient | 임베딩 서버 호출 |
| MedicalSearchService | 유사도 검색과 순위 결정 |
| MedicalSafetyGuard | 위험한 질문 차단과 안내 문구 |
| MedicalChatController | 검색 결과를 프롬프트로 구성해 답변 |

<br>

- 예제 코드: [안전 장치](../B05MedicalChatbot/src/main/java/com/example/demo/medical/MedicalSafetyGuard.java), [검색 서비스](../B05MedicalChatbot/src/main/java/com/example/demo/medical/MedicalSearchService.java), [컨트롤러](../B05MedicalChatbot/src/main/java/com/example/demo/medical/MedicalChatController.java)
