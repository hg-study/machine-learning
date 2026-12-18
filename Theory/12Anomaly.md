# Anomaly

- [이상치 탐지](#이상치-탐지)
- [사분위수 방법](#사분위수-방법)
- [Isolation Forest](#isolation-forest)

<br>

---

### 이상치 탐지

> 이상치 탐지는 크게 다른 값을 찾는 문제다.

사기 거래, 설비 이상 감지에 쓰며 오류인지 의미 있는 값인지는 따로 판단한다.

---

### 사분위수 방법

> IQR = Q3 - Q1일 때 `Q1 - 1.5*IQR` 미만, `Q3 + 1.5*IQR` 초과를 이상치로 본다. 상자 그림이 이 기준이다.

---

### Isolation Forest

> Isolation Forest는 적은 분할로 고립되는 값을 이상치로 본다.

`contamination`으로 비율을 정하고, `fit_predict`는 정상 1, 이상치 -1이다.

<br>

- 예제 코드: [Archive2025 00](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Archive2025/00.ipynb), [Archive2025 01](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Archive2025/02.ipynb), [Archive2025 03](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Archive2025/03.ipynb), [Level1](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Level1.ipynb), [Level2](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Level2.ipynb), [Level3](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Level3.ipynb), [Sample1ForestIsolation](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Sample1ForestIsolation.ipynb), [Sample2Quartile](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Sample2Quartile.ipynb)
