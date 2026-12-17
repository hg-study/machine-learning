# Linear Regression

- [회귀](#회귀)
- [선형 회귀](#선형-회귀)
- [평가 지표](#평가-지표)
- [규제](#규제)

<br>

---

### 회귀

> 회귀는 집값, 기온 같은 연속된 숫자를 예측하는 문제다.

---

### 선형 회귀

> 선형 회귀는 `y = w1*x1 + ... + b`의 직선으로 근사한다.

오차 제곱합이 가장 작은 `coef_`와 `intercept_`를 학습한다.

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

> 규제는 가중치가 커지는 것에 벌칙을 줘 과적합을 막는다.

| 모델 | 방식 |
| --- | --- |
| Ridge | L2 |
| Lasso | L1, 일부 가중치를 0으로 |
| ElasticNet | 혼합 |

`alpha`가 클수록 강하다.

<br>

- 예제 코드: [Examples 01Basic](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Examples/01Basic.ipynb), [Examples 01RERE](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Examples/01RERE.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Level3.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C03LinearRegression/Sample.ipynb)
