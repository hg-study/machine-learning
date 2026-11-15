# Anomaly

- [이상치 탐지](#이상치-탐지)
- [사분위수 방법](#사분위수-방법)
- [Isolation Forest](#isolation-forest)

<br>

---

### 이상치 탐지

> 다른 데이터와 크게 다른 값을 찾는 문제이다. 오류 데이터 제거, 사기 거래 탐지, 설비 이상 감지에 쓴다. 이상치가 정말 오류인지 의미 있는 값인지는 도메인 지식으로 판단한다.

---

### 사분위수 방법

> 데이터를 정렬해 25%(Q1)와 75%(Q3) 지점을 구하고 IQR = Q3 - Q1일 때, `Q1 - 1.5*IQR`보다 작거나 `Q3 + 1.5*IQR`보다 큰 값을 이상치로 본다. 상자 그림(boxplot)이 이 기준을 그린다. 변수 하나씩 볼 때 간단하고 이상치에 덜 민감하다.

---

### Isolation Forest

> 무작위로 변수와 분할 값을 골라 트리로 데이터를 나눌 때, 이상치는 적은 분할로 빨리 고립된다는 점을 이용한다. 고립되기까지의 평균 깊이가 짧을수록 이상치 점수가 높다. `contamination`으로 이상치 비율을 가정하고 `fit_predict`가 정상은 1, 이상치는 -1을 돌려준다.

<br>

- 예제 코드: [Archive2025 00](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Archive2025/00.ipynb), [Archive2025 01](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Archive2025/02.ipynb), [Archive2025 03](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Archive2025/03.ipynb), [Level1](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Level1.ipynb), [Level2](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Level2.ipynb), [Level3](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Level3.ipynb), [Sample1ForestIsolation](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Sample1ForestIsolation.ipynb), [Sample2Quartile](../M04MachineLearning/Ch02Unsupervised/C04Anomaly/Sample2Quartile.ipynb)
