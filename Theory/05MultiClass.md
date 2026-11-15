# Multi Class

- [다중 분류](#다중-분류)
- [평가](#평가)

<br>

---

### 다중 분류

> 결과가 셋 이상의 범주(붓꽃 품종, 등급)인 문제이다. 의사결정나무, 랜덤 포레스트, KNN 같은 모델은 바로 다중 분류를 지원하고, 이진 분류 모델은 one-vs-rest(클래스 하나 대 나머지) 방식으로 확장한다. 타깃이 문자열이면 `LabelEncoder`로 숫자로 바꿔 학습한다.

---

### 평가

> 정확도 외에 클래스별 정밀도, 재현율, F1을 `classification_report`로 본다. 평균 방식은 `macro`(클래스별 평균, 작은 클래스도 같은 비중), `weighted`(클래스 크기 가중 평균), `micro`(전체 합산)가 있다. 혼동행렬로 어떤 클래스끼리 헷갈리는지 확인한다.

<br>

- 예제 코드: [Examples 01](../M04MachineLearning/Ch01Supervised/C02MultiClass/Examples/01.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C02MultiClass/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C02MultiClass/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C02MultiClass/Level3.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C02MultiClass/Sample.ipynb)
