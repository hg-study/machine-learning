# Tuning

- [성능 개선 방법](#성능-개선-방법)
- [교차 검증](#교차-검증)
- [하이퍼파라미터 탐색](#하이퍼파라미터-탐색)
- [앙상블](#앙상블)
- [클래스 불균형](#클래스-불균형)

<br>

---

### 성능 개선 방법

> 성능 문제는 데이터와 모델 원인을 나눠 본다. 보통 데이터와 특성 개선의 효과가 크다.

---

### 교차 검증

> 교차 검증은 데이터를 k개로 나눠 k번 평가해 평균을 낸다.

`cross_val_score`, 분류는 `StratifiedKFold`를 쓴다.

---

### 하이퍼파라미터 탐색

> 하이퍼파라미터는 사람이 정하는 설정(트리 깊이, 학습률)이다.

| 방법 | 탐색 |
| --- | --- |
| `GridSearchCV` | 모든 조합 |
| `RandomizedSearchCV` | 무작위 일부 |

가장 좋은 조합은 `best_params_`다.

<br>

```python
from sklearn.model_selection import GridSearchCV
grid = GridSearchCV(RandomForestClassifier(), {"n_estimators": [100, 300], "max_depth": [5, 10]}, cv=5, scoring="f1")
grid.fit(X_train, y_train)
print(grid.best_params_, grid.best_score_)
```

---

### 앙상블

| 방식 | 설명 | 예 |
| --- | --- | --- |
| 배깅 | 데이터를 무작위로 뽑아 여러 모델을 독립적으로 학습해 투표, 평균 | 랜덤 포레스트 |
| 부스팅 | 앞 모델의 오차를 다음 모델이 보완하며 순서대로 학습 | XGBoost, LightGBM |
| 스태킹 | 여러 모델의 예측을 다시 모델의 입력으로 사용 | StackingClassifier |

---

### 클래스 불균형

> 클래스 불균형은 소수 클래스를 놓치게 만든다.

`class_weight="balanced"`, 오버샘플링(SMOTE), 언더샘플링을 쓰고 재현율, F1, PR-AUC로 평가한다.

<br>

- 예제 코드: [Examples 01](../M04MachineLearning/Ch01Supervised/C05Tuning/Examples/01.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C05Tuning/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C05Tuning/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C05Tuning/Level3.ipynb), [Problems Answer](../M04MachineLearning/Ch01Supervised/C05Tuning/Problems/Answer.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C05Tuning/Sample.ipynb)
