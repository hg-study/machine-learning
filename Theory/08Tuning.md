# Tuning

- [성능 개선 방법](#성능-개선-방법)
- [교차 검증](#교차-검증)
- [하이퍼파라미터 탐색](#하이퍼파라미터-탐색)
- [앙상블](#앙상블)
- [클래스 불균형](#클래스-불균형)

<br>

---

### 성능 개선 방법

> 데이터가 원인인 경우(결측, 이상치, 특성 부족)와 모델이 원인인 경우(모델 선택, 하이퍼파라미터)를 구분해 접근한다. 보통 데이터와 특성 개선이 모델 변경보다 효과가 크다.

---

### 교차 검증

> 데이터를 k개로 나눠 한 조각씩 검증용으로 돌려 가며 k번 평가하고 평균을 낸다(`cross_val_score`, K-Fold). 한 번의 분리 결과에 우연히 좌우되는 일을 줄인다. 분류는 클래스 비율을 유지하는 `StratifiedKFold`를 쓴다.

---

### 하이퍼파라미터 탐색

> 하이퍼파라미터는 학습으로 정해지지 않고 사람이 정하는 설정(트리 깊이, 트리 개수, 학습률)이다. `GridSearchCV`는 지정한 조합을 모두 시도하고, `RandomizedSearchCV`는 무작위로 일부만 시도해 시간을 아낀다. 교차 검증 점수가 가장 좋은 조합이 `best_params_`이다.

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

> 한 클래스가 매우 적으면 모델이 다수 클래스만 맞히려 한다. `class_weight="balanced"`로 소수 클래스에 가중치를 주거나, 소수 클래스를 늘리고(오버샘플링, SMOTE) 다수 클래스를 줄이며(언더샘플링), 정확도 대신 재현율, F1, PR-AUC로 평가한다.

<br>

- 예제 코드: [Examples 01](../M04MachineLearning/Ch01Supervised/C05Tuning/Examples/01.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C05Tuning/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C05Tuning/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C05Tuning/Level3.ipynb), [Problems Answer](../M04MachineLearning/Ch01Supervised/C05Tuning/Problems/Answer.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C05Tuning/Sample.ipynb)
