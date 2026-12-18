# Dim Reduction

- [차원 축소](#차원-축소)
- [PCA](#pca)
- [t-SNE](#t-sne)

<br>

---

### 차원 축소

> 차원 축소는 정보 손실을 줄이며 변수 수를 줄이는 방법이다. 속도, 과적합 감소, 시각화에 쓴다.

---

### PCA

> PCA는 분산이 가장 큰 방향을 새 축으로 삼는다.

`explained_variance_ratio_` 누적이 90% 정도인 개수를 고르며, 스케일링한 뒤 적용한다.

<br>

```python
from sklearn.decomposition import PCA
pca = PCA(n_components=2).fit(X_scaled)
X2 = pca.transform(X_scaled)
print(pca.explained_variance_ratio_)
```

---

### t-SNE

> t-SNE는 가까운 점을 가깝게 배치하는 비선형 방법이며 시각화에만 쓴다. 축 값은 의미가 없고 실행마다 조금 다르다.

<br>

- 예제 코드: [01](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/01.ipynb), [Archive2025 00](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Archive2025/00.ipynb), [Archive2025 01](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Archive2025/02.ipynb), [Archive2025 03](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Archive2025/03.ipynb), [Level1](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Level1.ipynb), [Level2](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Level2.ipynb), [Level3](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Level3.ipynb), [Sample](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Sample.ipynb)
