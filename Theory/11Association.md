# Association

- [연관 규칙](#연관-규칙)
- [지표](#지표)
- [Apriori](#apriori)

<br>

---

### 연관 규칙

> 장바구니 분석처럼 "A를 산 사람이 B도 산다"는 규칙을 찾는 방법이다. 거래 데이터를 상품별 구매 여부(True, False) 표로 만든 뒤 자주 함께 나오는 항목 조합을 찾는다.

---

### 지표

| 지표 | 의미 |
| --- | --- |
| 지지도(support) | 전체 거래 중 A와 B가 함께 있는 비율 |
| 신뢰도(confidence) | A를 산 거래 중 B도 산 비율 (P(B given A)) |
| 향상도(lift) | 신뢰도 / B의 전체 구매 비율. 1보다 크면 A가 B 구매를 높임, 1이면 무관 |

---

### Apriori

> 최소 지지도 이상인 항목 조합(빈발 항목 집합)만 키워 가며 찾는 알고리즘이다. `mlxtend`의 `apriori`로 빈발 항목 집합을 구하고 `association_rules`로 규칙과 지표를 계산해 향상도 순으로 정렬해 본다.

<br>

- 예제 코드: [01LEVEL](../M04MachineLearning/Ch02Unsupervised/C03Association/01LEVEL.ipynb), [01Sample](../M04MachineLearning/Ch02Unsupervised/C03Association/01Sample.ipynb), [02LEVEL](../M04MachineLearning/Ch02Unsupervised/C03Association/02LEVEL.ipynb), [03LEVEL](../M04MachineLearning/Ch02Unsupervised/C03Association/03LEVEL.ipynb), [04EX](../M04MachineLearning/Ch02Unsupervised/C03Association/04EX.ipynb), [Archive2025 00](../M04MachineLearning/Ch02Unsupervised/C03Association/Archive2025/00.ipynb), [Archive2025 01](../M04MachineLearning/Ch02Unsupervised/C03Association/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch02Unsupervised/C03Association/Archive2025/02.ipynb), [Level1](../M04MachineLearning/Ch02Unsupervised/C03Association/Level1.ipynb), [Level2](../M04MachineLearning/Ch02Unsupervised/C03Association/Level2.ipynb), [Level3](../M04MachineLearning/Ch02Unsupervised/C03Association/Level3.ipynb), [Sample](../M04MachineLearning/Ch02Unsupervised/C03Association/Sample.ipynb)
