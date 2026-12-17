# Python Basics

- [파이썬 기초](#파이썬-기초)
- [자료형](#자료형)
- [제어문과 함수](#제어문과-함수)
- [주피터 노트북](#주피터-노트북)

<br>

---

### 파이썬 기초

> 파이썬은 문법이 간결하고 데이터 분석 라이브러리가 많은 언어다.

타입을 적지 않고 들여쓰기로 블록을 구분하며, 분석은 노트북에서 셀 단위로 실행한다.

---

### 자료형

| 자료형 | 예 | 특징 |
| --- | --- | --- |
| 숫자 | `3`, `3.14` | `int`, `float`. 나눗셈 `/`는 실수, `//`는 몫 |
| 문자열 | `"abc"` | 인덱싱, 슬라이싱 `s[0:2]`, f-string `f"{x}"` |
| 리스트 | `[1, 2, 3]` | 순서가 있고 수정 가능 |
| 튜플 | `(1, 2)` | 수정 불가 |
| 딕셔너리 | `{"a": 1}` | 키로 값을 찾음 |
| 집합 | `{1, 2}` | 중복 없음 |

---

### 제어문과 함수

> `if`, `for`, `while`로 흐름을 만들고 `def`로 함수를 정의한다.

`range(n)`은 0부터 n-1까지다. `[x*2 for x in data if x > 0]`은 리스트 컴프리헨션이다.

---

### 주피터 노트북

> 노트북은 코드 셀과 마크다운 셀로 된 문서다.

실행 결과가 아래에 나오고 변수는 유지된다. `docker-compose.yml`로 주피터를 띄운다.

<br>

- 예제 코드: [01Example](../M01PythonBasics/01Example.ipynb), [02Example](../M01PythonBasics/02Example.ipynb), [Problems 01Answer](../M01PythonBasics/Problems/01Answer.ipynb), [Problems 01Problem](../M01PythonBasics/Problems/01Problem.ipynb), [Problems 02Answer](../M01PythonBasics/Problems/02Answer.ipynb), [Problems 02Problem](../M01PythonBasics/Problems/02Problem.ipynb)
