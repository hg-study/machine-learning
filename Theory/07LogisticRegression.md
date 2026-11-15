# Logistic Regression

- [로지스틱 회귀](#로지스틱-회귀)
- [시그모이드](#시그모이드)
- [계수 해석](#계수-해석)
- [스케일링과 모델 저장](#스케일링과-모델-저장)

<br>

---

### 로지스틱 회귀

> 이름은 회귀이지만 분류 모델이다. 선형 회귀의 결과값을 시그모이드 함수에 통과시켜 0과 1 사이의 확률로 바꾸고, 기준값을 넘으면 양성으로 분류한다. 빠르고 결과를 해석하기 쉬워 기본 모델(baseline)로 많이 쓴다.

---

### 시그모이드

> `σ(z) = 1 / (1 + e^(-z))`. z가 크면 1에, 작으면 0에 가까워지고 0이면 0.5이다. 학습은 로그 손실(log loss)을 줄이는 방향으로 이루어진다.

---

### 계수 해석

> 계수의 부호는 변수가 클 때 양성 확률이 커지는지 작아지는지를, `exp(계수)`는 변수가 1 늘 때 오즈(odds, 성공 확률 대 실패 확률의 비)가 몇 배가 되는지를 뜻한다. 변수의 단위가 다르면 계수를 비교할 수 없으므로 스케일링한 뒤 비교한다.

---

### 스케일링과 모델 저장

> 규제(`C` 값)와 최적화가 변수의 크기에 영향을 받으므로 `StandardScaler`로 맞춘다. 서비스에서 예측하려면 모델과 스케일러를 함께 저장해(`model_disease.pkl`, `scaler_disease.pkl`) 같은 순서로 적용한다.

<br>

- 예제 코드: [Examples 01](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Examples/01.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Level3.ipynb), [Problems Code](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Problems/Code.ipynb), [Problems Problem](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Problems/Problem.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C04LogisticRegression/Sample.ipynb)
