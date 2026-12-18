# Visualization

- [시각화 목적](#시각화-목적)
- [Matplotlib](#matplotlib)
- [Seaborn](#seaborn)
- [그래프 선택](#그래프-선택)

<br>

---

### 시각화 목적

> 시각화는 분포, 관계, 추세를 그래프로 확인하는 것이다.

---

### Matplotlib

> Matplotlib은 파이썬 기본 그래프 라이브러리다.

- `plot`, `bar`, `hist`, `scatter`와 `title`, `xlabel`, `legend`
- 한글은 글꼴 지정, `axes.unicode_minus = False`
- 여러 그래프는 `plt.subplots(행, 열)`

---

### Seaborn

> Seaborn은 DataFrame과 열 이름으로 통계 그래프를 그린다.

`histplot(data=df, x="age", hue="sex")`, 상관계수는 `heatmap`, 변수 쌍은 `pairplot`이다.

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
