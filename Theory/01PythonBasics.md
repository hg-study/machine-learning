# Python Basics

- [파이썬 기초](#파이썬-기초)
- [자료형](#자료형)
- [제어문과 함수](#제어문과-함수)
- [주피터 노트북](#주피터-노트북)

<br>

---

### 파이썬 기초

> 파이썬은 문법이 간결하고 데이터 분석, 머신러닝 라이브러리가 풍부한 언어이다. 변수에 타입을 적지 않고(동적 타이핑) 들여쓰기로 블록을 구분한다. 데이터 분석에서는 주로 노트북에서 한 셀씩 실행하며 결과를 확인한다.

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

> `if`, `elif`, `else`로 분기하고 `for`, `while`로 반복한다. `range(n)`은 0부터 n-1까지의 수열이다. 함수는 `def 이름(매개변수):`로 정의하며 `return`으로 값을 돌려준다. 리스트 컴프리헨션 `[x*2 for x in data if x > 0]`은 반복과 조건을 한 줄로 쓴다.

---

### 주피터 노트북

> 노트북은 코드 셀과 마크다운 셀로 이루어진 문서이다. 셀을 실행하면 결과가 바로 아래에 나오고 변수는 노트북이 실행되는 동안 유지된다. 이 저장소의 `docker-compose.yml`과 `requirements.txt`로 주피터 환경을 컨테이너로 띄울 수 있다. 각 노트북의 첫 셀은 주제와 종류를 알려 주는 제목이다.

<br>

- 예제 코드: [01Example](../M01PythonBasics/01Example.ipynb), [02Example](../M01PythonBasics/02Example.ipynb), [Problems 01Answer](../M01PythonBasics/Problems/01Answer.ipynb), [Problems 01Problem](../M01PythonBasics/Problems/01Problem.ipynb), [Problems 02Answer](../M01PythonBasics/Problems/02Answer.ipynb), [Problems 02Problem](../M01PythonBasics/Problems/02Problem.ipynb)
