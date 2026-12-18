# Clustering

- [군집화](#군집화)
- [K-Means](#k-means)
- [적정 군집 수](#적정-군집-수)
- [기타 방법](#기타-방법)

<br>

---

### 군집화

> 군집화는 정답 없이 비슷한 데이터를 묶는 비지도학습이다.

고객 세분화에 쓰며 거리 기반이라 스케일링한다.

---

### K-Means

> K-Means는 아래 과정을 변화가 없을 때까지 반복한다.

1. 중심점 k개 배치
2. 가까운 중심에 배정
3. 중심을 평균으로 이동

k를 정해야 하고 둥근 군집에 알맞다.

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

> DBSCAN은 밀도로 묶고 외진 점을 노이즈로 둔다(`eps`, `min_samples`). 계층적 군집화는 덴드로그램을 만든다.

<br>

- 예제 코드: [01](../M04MachineLearning/Ch02Unsupervised/C01Clustering/01.ipynb), [Archive2025 00](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Archive2025/00.ipynb), [Archive2025 01](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Archive2025/02.ipynb), [Archive2025 03](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Archive2025/03.ipynb), [Level1](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Level1.ipynb), [Level2](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Level2.ipynb), [Level3](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Level3.ipynb), [Sample](../M04MachineLearning/Ch02Unsupervised/C01Clustering/Sample.ipynb)
