# Clustering

- [군집화](#군집화)
- [K-Means](#k-means)
- [적정 군집 수](#적정-군집-수)
- [기타 방법](#기타-방법)

<br>

---

### 군집화

> 정답 없이 비슷한 데이터끼리 묶는 비지도학습이다. 고객 세분화, 상품 그룹핑에 쓴다. 거리를 기준으로 하므로 변수의 단위가 다르면 스케일링이 필수이다.

---

### K-Means

> 군집 수 k를 정하고 ① 중심점 k개를 임의로 놓고 ② 각 데이터를 가장 가까운 중심에 배정하고 ③ 중심을 소속 데이터의 평균으로 옮기는 과정을 변화가 없을 때까지 반복한다. 빠르지만 k를 미리 정해야 하고 동그란 모양의 군집에 알맞다.

<br>

```python
from sklearn.cluster import KMeans
km = KMeans(n_clusters=3, n_init=10, random_state=42).fit(X_scaled)
labels = km.labels_
```

---

### 적정 군집 수

| 방법 | 설명 |
| --- | --- |
| 엘보우 | k를 늘려 가며 군집 내 거리 합(`inertia_`)이 꺾이는 지점을 고름 |
| 실루엣 점수 | 군집 내 응집도와 군집 간 분리도를 -1~1로 나타냄. 클수록 좋음 |

---

### 기타 방법

> DBSCAN은 밀도가 높은 영역을 군집으로 묶고 외진 점을 노이즈로 분류해 군집 수를 정하지 않아도 되고 모양이 불규칙해도 된다(`eps`, `min_samples`). 계층적 군집화는 가까운 것부터 합쳐 나무(덴드로그램)를 만든다.

<br>

- 예제 코드: [01](../M04MachineLearning/Ch02Unsupervised/C01Clustering/01.ipynb), [Archive2025 00](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Archive2025/00.ipynb), [Archive2025 01](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Archive2025/02.ipynb), [Archive2025 03](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Archive2025/03.ipynb), [Level1](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Level1.ipynb), [Level2](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Level2.ipynb), [Level3](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Level3.ipynb), [Sample](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Sample.ipynb)
