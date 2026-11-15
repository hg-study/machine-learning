# Visualization

- [시각화 목적](#시각화-목적)
- [Matplotlib](#matplotlib)
- [Seaborn](#seaborn)
- [그래프 선택](#그래프-선택)

<br>

---

### 시각화 목적

> 숫자 표만으로는 보기 어려운 분포, 관계, 추세를 그래프로 확인한다. 분석 초기에는 데이터의 상태를 파악하고(탐색), 마지막에는 결과를 전달하는 데 쓴다.

---

### Matplotlib

> 파이썬의 기본 그래프 라이브러리이다. `plt.plot`, `plt.bar`, `plt.hist`, `plt.scatter`로 그리고 `plt.title`, `plt.xlabel`, `plt.legend`로 설명을 붙인다. 한글을 쓰려면 한글 글꼴을 지정하고 `axes.unicode_minus`를 `False`로 해야 글자와 음수 부호가 깨지지 않는다. 여러 그래프는 `fig, axes = plt.subplots(행, 열)`로 배치한다.

---

### Seaborn

> Matplotlib 위에서 통계 그래프를 쉽게 그리는 라이브러리이다. DataFrame과 열 이름을 바로 넘긴다(`sns.histplot(data=df, x="age", hue="sex")`). `heatmap`으로 상관계수 행렬을, `pairplot`으로 변수 쌍의 관계를 한눈에 본다.

---

### 그래프 선택

| 보고 싶은 것 | 그래프 |
| --- | --- |
| 값의 분포 | 히스토그램, 상자 그림, 바이올린 |
| 두 변수의 관계 | 산점도 |
| 범주별 비교 | 막대 그래프 |
| 시간에 따른 변화 | 선 그래프 |
| 변수 간 상관 | 히트맵 |
| 구성 비율 | 파이 차트(항목이 적을 때) |

<br>

- 예제 코드: [Archive2025 01](../M04MachineLearning/Ch03Visualization/Archive2025/01.ipynb), [Archive2025 02](../M04MachineLearning/Ch03Visualization/Archive2025/02.ipynb), [Archive2025 03](../M04MachineLearning/Ch03Visualization/Archive2025/03.ipynb), [Level1](../M04MachineLearning/Ch03Visualization/Level1.ipynb), [Level2](../M04MachineLearning/Ch03Visualization/Level2.ipynb), [Level3](../M04MachineLearning/Ch03Visualization/Level3.ipynb), [Sample](../M04MachineLearning/Ch03Visualization/Sample.ipynb)
