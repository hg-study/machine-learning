# Linear Regression

- [회귀](#회귀)
- [선형 회귀](#선형-회귀)
- [평가 지표](#평가-지표)
- [규제](#규제)

<br>

---

### 회귀

> 연속된 숫자(집값, 매출, 기온)를 예측하는 문제이다. 분류가 범주를 맞히는 것과 달리 회귀는 값의 크기를 맞힌다.

---

### 선형 회귀

> 입력과 출력 사이를 직선(여러 변수면 평면)으로 근사한다. `y = w1*x1 + w2*x2 + ... + b`에서 오차 제곱의 합이 가장 작은 가중치(`coef_`)와 절편(`intercept_`)을 학습한다. 가중치는 해당 변수가 1 늘 때 예측값이 변하는 정도라 해석하기 쉽다.

<br>

```python
from sklearn.linear_model import LinearRegression
model = LinearRegression().fit(X_train, y_train)
print(model.coef_, model.intercept_)
```

---

### 평가 지표

| 지표 | 설명 |
| --- | --- |
| MAE | 오차 절댓값의 평균. 단위가 같아 해석하기 쉬움 |
| MSE, RMSE | 오차 제곱의 평균(RMSE는 제곱근). 큰 오차에 민감 |
| R² | 모델이 변동을 얼마나 설명하는지 (1에 가까울수록 좋음) |

---

### 규제

> 변수가 많거나 서로 비슷하면 가중치가 지나치게 커져 과적합된다. 가중치 크기에 벌칙을 주는 Ridge(L2), Lasso(L1, 불필요한 변수의 가중치를 0으로), ElasticNet(둘 혼합)으로 막는다. `alpha`가 클수록 규제가 강하다.

<br>

- 예제 코드: [Examples 01Basic](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Examples/01Basic.ipynb), [Examples 01RERE](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Examples/01RERE.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Level3.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Sample.ipynb)
