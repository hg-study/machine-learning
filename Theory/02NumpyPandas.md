# Numpy Pandas

- [Numpy](#numpy)
- [Pandas](#pandas)
- [자주 쓰는 DataFrame 작업](#자주-쓰는-dataframe-작업)

<br>

---

### Numpy

> Numpy는 숫자 배열(`ndarray`)을 빠르게 계산하는 라이브러리이다. 리스트와 달리 모든 요소의 타입이 같고, 반복문 없이 배열 전체에 연산을 적용한다(벡터화). `shape`는 모양, `reshape`로 모양을 바꾸고, 슬라이싱과 불리언 인덱싱 `a[a > 3]`으로 요소를 고른다. `np.mean`, `np.sum` 같은 집계 함수는 `axis`로 방향(0 열, 1 행)을 정한다.

---

### Pandas

> Pandas는 표 형태 데이터를 다루는 라이브러리이다. 1차원은 `Series`, 2차원 표는 `DataFrame`이다. `pd.read_csv("train.csv")`로 파일을 읽고 `head()`, `info()`, `describe()`로 구조와 통계를 확인한다.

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
