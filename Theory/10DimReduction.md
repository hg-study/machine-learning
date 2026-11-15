# Dim Reduction

- [차원 축소](#차원-축소)
- [PCA](#pca)
- [t-SNE](#t-sne)

<br>

---

### 차원 축소

> 변수(차원)가 많은 데이터를 정보 손실을 줄이며 적은 변수로 바꾸는 방법이다. 계산 속도 향상, 과적합 감소, 2~3차원으로 줄여 시각화하는 데 쓴다.

---

### PCA

> 주성분 분석(PCA)은 데이터의 분산이 가장 큰 방향을 새 축(주성분)으로 삼아 변수를 선형 결합으로 바꾼다. 첫 주성분이 분산을 가장 많이 설명하고 이어서 줄어든다. `explained_variance_ratio_`로 각 주성분의 설명 비율을 확인하고 누적 비율이 90% 정도 되는 개수를 고른다. 변수 단위의 영향을 받으므로 스케일링 후 적용한다.

<br>

```python
from sklearn.decomposition import PCA
pca = PCA(n_components=2).fit(X_scaled)
X2 = pca.transform(X_scaled)
print(pca.explained_variance_ratio_)
```

---

### t-SNE

> 고차원에서 가까운 점이 저차원에서도 가깝도록 배치하는 비선형 방법으로, 군집 구조를 시각화하는 데 좋다. 축의 값 자체에는 의미가 없고, 실행마다 결과가 조금 다르며 새 데이터를 변환하기 어려워 시각화 용도로만 쓴다.

<br>

- 예제 코드: [01](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/01.ipynb), [Archive2025 00](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Archive2025/00.ipynb), [Archive2025 01](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Archive2025/02.ipynb), [Archive2025 03](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Archive2025/03.ipynb), [Level1](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Level1.ipynb), [Level2](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Level2.ipynb), [Level3](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Level3.ipynb), [Sample](../M04MachineLearning/Ch02Unsupervised/C02DimReduction/Sample.ipynb)
