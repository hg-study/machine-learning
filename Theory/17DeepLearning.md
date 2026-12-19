# Deep Learning

- [실습 환경](#실습-환경)
- [CNN](#cnn)
- [전이학습](#전이학습)
- [RNN과 LSTM](#rnn과-lstm)
- [Transformer](#transformer)
- [LLM 기초](#llm-기초)
- [프롬프트와 파인튜닝](#프롬프트와-파인튜닝)
- [임베딩과 벡터 DB](#임베딩과-벡터-db)
- [RAG](#rag)
- [LangChain과 LangGraph](#langchain과-langgraph)

<br>

---

### 실습 환경

> 머신러닝은 Docker Jupyter(호스트 9999 포트), 딥러닝은 GPU가 있는 Kaggle 노트북에서 실습한다.

Kaggle은 인터넷을 켜야 데이터셋과 모델을 받는다.

<br>

```bash
docker compose up     # Jupyter 실행, localhost:9999 접속
docker compose down   # 종료
```

<br>

| 조작 | 키 |
| --- | --- |
| 셀 실행 | Shift + Enter |

<br>

- 예제 코드: [compose 파일](../docker-compose.yml), [requirements](../requirements.txt)

---

### CNN

> CNN은 이미지를 처리하는 신경망이다.

합성곱 필터로 특징을 뽑고 풀링으로 줄인 뒤 완전연결층으로 분류한다. 필터를 재사용해 매개변수가 적다.

<br>

| 구성 | 역할 |
| --- | --- |
| Conv2D | 필터로 특징 맵 생성 |
| 활성화(ReLU) | 음수를 0으로 만들어 비선형성 부여 |
| MaxPooling | 영역 안 최댓값만 남겨 크기 축소 |
| Flatten, Dense | 특징을 펼쳐 클래스 확률 계산 |

---

### 전이학습

> 전이학습은 사전학습 모델의 가중치를 가져와 다시 쓰는 방법이다.

앞 층은 고정하고 분류층만 바꿔 학습한다. 데이터셋을 강아지에서 잎사귀로 바꿔 실행했다.

<br>

| 단계 | 내용 |
| --- | --- |
| 모델 불러오기 | 사전학습 가중치로 기반 모델 생성, 분류층 제외 |
| 동결 | 기반 모델의 가중치를 학습하지 않게 고정 |
| 새 분류층 | 내 클래스 수에 맞는 출력층 추가 |
| 미세 조정 | 필요하면 뒤쪽 층 일부를 풀어 작은 학습률로 추가 학습 |

---

### RNN과 LSTM

> RNN은 이전 상태를 다음으로 넘겨 순서 데이터를 처리한다.

긴 문장의 앞을 잊는 문제는 게이트가 있는 LSTM으로 보완한다.

<br>

| 단계 | 주제 | 내용 |
| --- | --- | --- |
| Level 1 | 사인파 예측 | SimpleRNN으로 앞 30개 값을 보고 다음 값 예측 |
| Level 2 | IMDB 감성 분류 | 숫자 번호로 된 영화 리뷰를 LSTM으로 긍정, 부정 분류 |
| Level 3 | 주가 예측 | Kaggle NYSE 데이터에서 애플 종가 1,762일치를 뽑아 과거 60일로 다음 날 종가 예측 |

<br>

- IMDB는 단어가 번호(예약 번호 때문에 +3)라서 단어로 되돌려 확인한다. 직접 쓴 리뷰도 번호로 바꿔 판정한다.
- 주가는 시간 순서로 나누고 스케일링한 뒤 60일 창을 입력으로 쓴다.

---

### Transformer

> Transformer는 셀프 어텐션으로 모든 단어가 서로를 참조하는 구조다.

병렬 계산이 되며 Hugging Face `transformers`로 쓴다.

<br>

| 단계 | 주제 | 내용 |
| --- | --- | --- |
| Level 1 | 감성 분석 | `pipeline` 한 줄로 distilbert 모델 사용 |
| Level 2 | 빈칸 맞히기 | 마스크된 단어를 예측하며 어텐션이 보는 문맥 확인 |
| Level 3 | 한국어 뉴스 요약 | KoBART로 긴 기사를 요약 생성 |

<br>

```python
from transformers import pipeline
clf = pipeline("sentiment-analysis")
clf("정말 재미있는 영화였다")
```

---

### LLM 기초

> LLM은 다음 토큰을 예측하도록 학습한 큰 Transformer다.

토큰 수가 비용과 길이 제한의 기준이다. 작은 모델로 문장을 만들고 토큰 분해를 확인했다.

<br>

| 개념 | 의미 |
| --- | --- |
| 토큰 | 모델이 읽는 최소 단위(단어 조각) |
| 문맥 길이 | 한 번에 볼 수 있는 최대 토큰 수 |
| 생성 | 확률이 높은 다음 토큰을 반복 선택 |

---

### 프롬프트와 파인튜닝

> 답을 바꾸는 방법은 프롬프트, 퓨샷, 파인튜닝 순으로 무거워진다.

`temperature`가 낮으면 일정한 답, 높으면 다양한 답이 나온다.

<br>

> LoRA는 가중치 옆의 작은 행렬 두 개만 학습한다. 메모리가 적게 들고 어댑터만 저장해 바꿀 수 있다.

<br>

| 방법 | 비용 | 특징 |
| --- | --- | --- |
| 프롬프트 | 거의 없음 | 지시문과 역할 지정 |
| 퓨샷 | 낮음 | 예시로 형식을 학습시키는 효과 |
| LoRA 파인튜닝 | 중간 | 작은 어댑터만 학습 |
| 전체 파인튜닝 | 큼 | 모든 가중치 갱신 |

---

### 임베딩과 벡터 DB

> 임베딩은 문장의 의미를 담은 벡터다.

단어가 달라도 뜻이 비슷한 문장을 찾으며, FAISS 같은 벡터 DB로 빠르게 검색한다.

<br>

```
코사인 유사도(a, b) = (a . b) / (|a| * |b|)
```

<br>

| 단계 | 내용 |
| --- | --- |
| Level 1 | 문장 임베딩과 의미 유사도 계산 |
| Level 2 | FAISS 인덱스에 문서 벡터를 넣고 질문과 가까운 문서 검색 |

<br>

- 예제 코드: [Spring에서 임베딩 검색](../B05MedicalChatbot/src/main/java/com/example/demo/chat/support/VectorSearchService.java)

---

### RAG

> RAG는 관련 문서를 검색해 프롬프트에 근거로 넣는 방식이다.

분할, 임베딩, 저장, 검색, 결합, 생성 순이다. 환각을 줄이고 출처를 밝힐 수 있다.

<br>

| 확장 | 내용 |
| --- | --- |
| 웹 검색 RAG | 검색 부품만 문서 DB에서 웹 검색으로 교체 |
| PDF RAG | 외부 PDF를 쪽 단위로 쪼개 저장하고 답변에 쪽 번호를 출처로 표시 |

<br>

- 예제 코드: [Spring 챗봇의 RAG 흐름](../B04TunedChatbot/src/main/java/com/example/demo/chat/ChatController.java)

---

### LangChain과 LangGraph

> LangChain은 RAG 부품을 연결하는 프레임워크이고, LangGraph는 상태와 분기를 더한다.

예를 들어 검색 결과가 관련 없으면 모른다고 답하는 흐름을 만든다.

<br>

| 구분 | 역할 |
| --- | --- |
| LangChain | 부품 연결, 체인 구성 |
| LangGraph | 상태 기반 분기 흐름(그래프) |

<br>

- `gemma2:2b`를 Ollama로 실행하는 구성은 [챗봇 이론](15Chatbot.md)에서 다룬다.
