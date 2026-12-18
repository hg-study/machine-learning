# Association

- [연관 규칙](#연관-규칙)
- [지표](#지표)
- [Apriori](#apriori)

<br>

---

### 연관 규칙

> 연관 규칙은 "A를 산 사람이 B도 산다" 같은 규칙을 찾는 방법이다.

거래를 상품별 True, False 표로 만든다.

---

### 지표

| 지표 | 의미 |
| --- | --- |
| 지지도(support) | 전체 거래 중 A와 B가 함께 있는 비율 |
| 신뢰도(confidence) | A를 산 거래 중 B도 산 비율 (P(B given A)) |
| 향상도(lift) | 신뢰도 / B의 전체 구매 비율. 1보다 크면 A가 B 구매를 높임, 1이면 무관 |

---

### Apriori

> Apriori는 최소 지지도 이상인 조합만 늘려 가며 찾는다. `mlxtend`의 `apriori`, `association_rules`로 구해 향상도 순으로 본다.

<br>

- 예제 코드: [01LEVEL](../M04MachineLearning/Ch02Unsupervised/C03Association/01LEVEL.ipynb), [01Sample](../M04MachineLearning/Ch02Unsupervised/C03Association/01Sample.ipynb), [02LEVEL](../M04MachineLearning/Ch02Unsupervised/C03Association/02LEVEL.ipynb), [03LEVEL](../M04MachineLearning/Ch02Unsupervised/C03Association/03LEVEL.ipynb), [04EX](../M04MachineLearning/Ch02Unsupervised/C03Association/04EX.ipynb), [Archive2025 00](../M04MachineLearning/Ch02Unsupervised/C03Association/Archive2025/00.ipynb), [Archive2025 01](../M04MachineLearning/Ch02Unsupervised/C03Association/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch02Unsupervised/C03Association/Archive2025/02.ipynb), [Level1](../M04MachineLearning/Ch02Unsupervised/C03Association/Level1.ipynb), [Level2](../M04MachineLearning/Ch02Unsupervised/C03Association/Level2.ipynb), [Level3](../M04MachineLearning/Ch02Unsupervised/C03Association/Level3.ipynb), [Sample](../M04MachineLearning/Ch02Unsupervised/C03Association/Sample.ipynb)
