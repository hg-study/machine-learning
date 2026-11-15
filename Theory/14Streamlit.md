# Streamlit

- [Streamlit이란](#streamlit이란)
- [실행 환경](#실행-환경)
- [화면 요소](#화면-요소)
- [상태와 폼](#상태와-폼)
- [모델 연결](#모델-연결)

<br>

---

### Streamlit이란

> Streamlit은 파이썬 코드만으로 데이터 앱 화면을 만드는 라이브러리이다. HTML, JavaScript 없이 `st.title`, `st.slider` 같은 함수를 호출하면 화면 요소가 위에서 아래로 만들어진다. 위젯의 값이 바뀌면 파일 전체가 처음부터 다시 실행되며(리런), 위젯 함수가 현재 값을 돌려준다.

---

### 실행 환경

> `streamlit run app.py`로 실행한다(기본 포트 8501). 이 저장소는 파이썬 이미지에 폴더를 연결하고 `requirements.txt`로 라이브러리를 설치한 뒤 Streamlit을 실행하는 Docker Compose 파일을 함께 두었다. 저장하면 자동으로 새로고침되도록 파일 변경 감지를 `poll` 방식으로 지정한다. `pages` 폴더에 파일을 두면 다중 페이지 앱이 된다.

<br>

- 예제 코드: [시작 앱](../S01StreamlitInit/app.py), [compose 파일](../S01StreamlitInit/docker-compose.yml), [requirements](../S01StreamlitInit/requirements.txt)

---

### 화면 요소

| 분류 | 함수 |
| --- | --- |
| 텍스트 | `title`, `header`, `subheader`, `write`, `markdown`, `caption`, `code` |
| 입력 | `text_input`, `number_input`, `selectbox`, `slider`, `checkbox`, `toggle`, `button` |
| 데이터 | `dataframe`, `data_editor`, `line_chart`, `bar_chart`, `area_chart`, `metric` |
| 배치 | `columns`, `tabs`, `sidebar`, `expander` |
| 파일 | `download_button`, `file_uploader` |

<br>

- 예제 코드: [화면 요소 앱](../S02StreamlitUi/app.py), [CSV 데이터](../S02StreamlitUi/data.csv)

---

### 상태와 폼

> 리런마다 일반 변수는 초기화되므로 값을 기억하려면 `st.session_state`를 쓴다. 입력할 때마다 리런되는 것을 막고 제출 버튼을 눌러야 한 번에 처리하려면 `st.form`으로 감싼다.

---

### 모델 연결

> 학습한 모델을 `joblib`로 저장해 두고 앱에서 불러와 예측한다. 모델 로딩은 `@st.cache_resource`로 한 번만 하게 해 리런마다 파일을 다시 읽지 않는다. 입력 값은 학습할 때와 같은 열 이름과 순서의 DataFrame으로 만들어 `predict`, `predict_proba`에 넘기고 확률을 막대 차트로 보여 준다.

<br>

- 예제 코드: [소득 예측 앱](../S03StreamlitModel/app.py), [저장한 모델](../S03StreamlitModel/model.pkl)
