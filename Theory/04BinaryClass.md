# Binary Class

- [이진 분류](#이진-분류)
- [모델 학습 코드](#모델-학습-코드)
- [평가 지표](#평가-지표)
- [모델 저장](#모델-저장)

<br>

---

### 이진 분류

> 결과가 둘 중 하나(생존/사망, 합격/불합격, 스팸/정상)인 문제이다. 모델은 각 클래스일 확률을 계산하고 기준값(보통 0.5)을 넘으면 1로 분류한다. 로지스틱 회귀, 의사결정나무, 랜덤 포레스트, 그래디언트 부스팅(XGBoost, LightGBM) 등을 쓴다.

---

### 모델 학습 코드

```python
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestClassifier

X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, stratify=y, random_state=42)
model = RandomForestClassifier(random_state=42)
model.fit(X_train, y_train)          # 학습
pred = model.predict(X_test)         # 예측
proba = model.predict_proba(X_test)  # 클래스별 확률
```

---

### 평가 지표

> 정확도(accuracy)만 보면 클래스 비율이 치우친 데이터에서 속기 쉽다(99%가 정상이면 모두 정상이라고 해도 정확도 99%). 혼동행렬(confusion matrix)의 네 값(TP, FP, FN, TN)으로 지표를 계산한다.

| 지표 | 설명 |
| --- | --- |
| 정밀도(precision) | 양성이라고 한 것 중 실제 양성 비율 (TP / (TP + FP)) |
| 재현율(recall) | 실제 양성 중 찾아낸 비율 (TP / (TP + FN)) |
| F1 | 정밀도와 재현율의 조화 평균 |
| ROC-AUC | 기준값을 바꿔 가며 본 전체적인 구분 능력 (1에 가까울수록 좋음) |

---

### 모델 저장

> 학습한 모델은 `joblib.dump(model, "model.pkl")`로 파일에 저장하고 `joblib.load`로 불러와 다시 학습하지 않고 예측에 쓴다. 전처리에 쓴 스케일러, 인코더도 같이 저장해야 같은 방식으로 새 데이터를 변환할 수 있다.

<br>

- 예제 코드: [Examples 01](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Examples/01.ipynb), [Examples 01Model](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Examples/01Model.ipynb), [Level1](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Level1.ipynb), [Level2](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Level2.ipynb), [Level3](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Level3.ipynb), [Problems 01](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Problems/01.ipynb), [Problems 02Answer](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Problems/02Answer.ipynb), [Problems 02Explanation](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Problems/02Explanation.ipynb), [Problems 02Problem](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Problems/02Problem.ipynb), [Sample](../M04MachineLearning/Ch01Supervised/C01BinaryClass/Sample.ipynb)
