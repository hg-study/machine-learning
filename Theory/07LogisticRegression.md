# Logistic Regression

- [로지스틱 회귀](#로지스틱-회귀)
- [시그모이드](#시그모이드)
- [계수 해석](#계수-해석)
- [스케일링과 모델 저장](#스케일링과-모델-저장)

<br>

---

### 로지스틱 회귀

> 로지스틱 회귀는 결과를 확률로 바꿔 분류하는 모델이다.

선형식을 시그모이드에 통과시킨다. 빠르고 해석이 쉬워 기본 모델로 쓴다.

---

### 시그모이드

> `σ(z) = 1 / (1 + e^(-z))`이며 z가 0이면 0.5다. 로그 손실이 줄도록 학습한다.

---

### 계수 해석

> 계수의 부호는 확률의 방향, `exp(계수)`는 오즈가 몇 배인지를 뜻한다. 비교하려면 스케일링한다.

---

### 스케일링과 모델 저장

> `StandardScaler`로 크기를 맞추고, 모델과 스케일러(`model_disease.pkl`, `scaler_disease.pkl`)를 함께 저장한다.

<br>

- 예제 코드: [Examples 01](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Examples/01.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Level3.ipynb), [Problems Code](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Problems/Code.ipynb), [Problems Problem](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Problems/Problem.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Sample.ipynb)
