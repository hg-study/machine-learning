# Numpy Pandas

- [Numpy](#numpy)
- [Pandas](#pandas)
- [자주 쓰는 DataFrame 작업](#자주-쓰는-dataframe-작업)

<br>

---

### Numpy

> Numpy는 숫자 배열(`ndarray`)을 계산하는 라이브러리다.

| 기능 | 사용 |
| --- | --- |
| 벡터화 | 반복문 없이 배열 전체 연산 |
| 모양 | `shape`, `reshape` |
| 선택 | 슬라이싱, `a[a > 3]` |
| 집계 | `np.mean`, `np.sum`, `axis`(0 열, 1 행) |

---

### Pandas

> Pandas는 표 데이터를 다루며 1차원은 `Series`, 2차원은 `DataFrame`이다.

`pd.read_csv("train.csv")`로 읽고 `head()`, `info()`, `describe()`로 확인한다.

---

### 자주 쓰는 DataFrame 작업

| 작업 | 코드 |
| --- | --- |
| 열 선택 | `df["age"]`, `df[["age", "fare"]]` |
| 행 선택 | `df.loc[행이름]`, `df.iloc[번호]` |
| 조건 필터 | `df[df["age"] > 30]` |
| 결측치 | `df.isnull().sum()`, `df.fillna(값)`, `df.dropna()` |
| 정렬 | `df.sort_values("age")` |
| 그룹 집계 | `df.groupby("sex")["fare"].mean()` |
| 열 추가, 삭제 | `df["new"] = ...`, `df.drop(columns=[...])` |

<br>

- 예제 코드: [01](../M02NumpyBasics/01.ipynb), [01Numpy](../M02NumpyPandas/01Numpy.ipynb), [01](../M03PandasBasics/01.ipynb), [02](../M03PandasBasics/02.ipynb), [Problems 01](../M03PandasBasics/Problems/01.ipynb)
