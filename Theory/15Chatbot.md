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

> 이 챗봇은 스프링 부트 서버가 사용자의 질문을 받아 로컬에서 실행 중인 LLM(Ollama)에 전달하고, 응답을 화면에 돌려주는 구조이다. 외부 유료 API 없이 내 컴퓨터(또는 컨테이너)에서 모델을 돌린다는 점이 특징이다.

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

> Swagger(OpenAPI)는 REST API를 자동으로 문서화하고 브라우저에서 호출해 볼 수 있게 해 주는 도구이다. `springdoc-openapi-starter-webmvc-ui` 의존성을 추가하면 `/swagger-ui/index.html`에서 화면을, `/v3/api-docs`에서 JSON 명세를 얻는다. 컨트롤러에 `@Tag`, `@Operation`, `@ApiResponse`, `@Parameter`, `@Schema` 같은 애너테이션으로 설명을 붙인다.

<br>

- 예제 코드: [Swagger 데모 컨트롤러](../B01SwaggerInit/src/main/java/com/example/demo/controller/SwaggerDemoController.java), [문서 연동 화면 스크립트](../B02SwaggerDoc/src/main/resources/static/js/doc-chat.js)

---

### Ollama 서버

> Ollama는 오픈소스 LLM을 로컬에서 내려받아 실행하고 HTTP API(기본 포트 11434)로 제공하는 도구이다. `ollama pull 모델명`으로 모델을 받고 `ollama serve`로 서버를 띄운다. 이 저장소는 `ollama/ollama` 이미지를 기반으로 `start.sh`가 서버를 백그라운드로 띄운 뒤 환경변수에 지정한 모델(`gemma2:2b`)을 자동으로 내려받게 했다. 모델 파일은 볼륨에 보관해 컨테이너를 다시 만들어도 재다운로드하지 않는다.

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

> Spring AI는 LLM 호출을 스프링 방식으로 추상화한 라이브러리이다. `spring-ai-ollama-spring-boot-starter`를 추가하고 `application.properties`에 서버 주소와 모델, 생성 옵션을 적으면 `ChatModel`이 빈으로 주입된다. 컨트롤러는 프롬프트를 만들어 `chatModel.call(...)`로 응답을 받는다.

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

> 작은 모델은 모르는 내용을 지어내기 쉬워서, 답변에 필요한 문서를 먼저 찾아 프롬프트에 함께 넣어 주는 방식(검색 증강 생성, RAG)을 쓴다. 이 챗봇은 서버 자신의 OpenAPI 명세(`/v3/api-docs`)를 주기적으로 읽어 색인하고, 질문과 관련된 API 요약만 컨텍스트로 넣는다. 응답에 언급된 경로가 실제 문서에 있는지 검증하고, 중복 줄을 제거하고, 관련 Swagger 링크를 붙인다. 세션별 대화 기록은 일정 주기로 정리한다.

<br>

- 예제 코드: [채팅 컨트롤러](../B04TunedChatbot/src/main/java/com/example/demo/chat/ChatController.java), [OpenAPI 문서 로더](../B05MedicalChatbot/src/main/java/com/example/demo/chat/support/OpenApiDocumentLoader.java), [세션 서비스](../B05MedicalChatbot/src/main/java/com/example/demo/chat/ChatSessionService.java)

---

### 임베딩과 벡터 검색

> 임베딩은 문장을 숫자 벡터로 바꾼 것이다. 뜻이 비슷한 문장은 벡터 방향이 가깝다. 질문과 문서를 같은 모델로 임베딩한 뒤 코사인 유사도가 높은 문서를 찾으면 단어가 달라도 의미가 비슷한 문서를 찾을 수 있다. 문서 임베딩은 매번 계산하면 느리므로 파일(`medical-embeddings.json`)에 캐시한다.

<br>

```
유사도(a, b) = (a . b) / (|a| * |b|)
```

<br>

- 예제 코드: [벡터 검색 서비스](../B05MedicalChatbot/src/main/java/com/example/demo/chat/support/VectorSearchService.java), [임베딩 클라이언트](../B05MedicalChatbot/src/main/java/com/example/demo/medical/EmbeddingClient.java)

---

### 의료 챗봇

> 의료 지식 문서(`medical-data`)를 읽어 문서 단위로 임베딩하고, 질문과 가장 가까운 문서를 찾아 근거로 답하는 챗봇이다. 의료 분야는 틀린 답의 위험이 크므로 안전 장치를 둔다. 진단이나 처방을 요구하는 질문은 막고 의료진 상담을 안내하며, 근거 문서가 없으면 모른다고 답하게 한다.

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
