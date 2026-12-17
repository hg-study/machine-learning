# Multi Class

- [다중 분류](#다중-분류)
- [평가](#평가)

<br>

---

### 다중 분류

> 다중 분류는 결과가 셋 이상인 문제다.

랜덤 포레스트, KNN은 바로 지원하고 이진 모델은 one-vs-rest로 확장한다. 문자 타깃은 `LabelEncoder`로 바꾼다.

---

### 평가

> `classification_report`로 클래스별 정밀도, 재현율, F1을 본다.

| 평균 | 계산 |
| --- | --- |
| `macro` | 클래스별 평균 |
| `weighted` | 클래스 크기 가중 |
| `micro` | 전체 합산 |

<br>

- 예제 코드: [Examples 01](../M04MachineLearning/Ch01Supervised/C02MultiClass/Examples/01.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C02MultiClass/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C02MultiClass/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C02MultiClass/Level3.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C02MultiClass/Sample.ipynb)
