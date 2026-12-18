# Streamlit

- [Streamlit이란](#streamlit이란)
- [실행 환경](#실행-환경)
- [화면 요소](#화면-요소)
- [상태와 폼](#상태와-폼)
- [모델 연결](#모델-연결)

<br>

---

### Streamlit이란

> Streamlit은 파이썬만으로 데이터 앱 화면을 만드는 라이브러리다.

`st.title`, `st.slider`가 위에서부터 화면이 되며, 값이 바뀌면 파일 전체가 다시 실행된다(리런).

---

### 실행 환경

> `streamlit run app.py`로 실행한다(포트 8501).

- Docker Compose 파일 포함
- 파일 변경 감지는 `poll`
- `pages` 폴더로 다중 페이지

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

> 리런해도 남길 값은 `st.session_state`에, 제출할 때만 처리하려면 `st.form`을 쓴다.

---

### 모델 연결

> `joblib` 모델을 `@st.cache_resource`로 한 번만 읽는다.

입력은 학습 때와 같은 열의 DataFrame으로 만들고 확률은 막대 차트로 보여 준다.

<br>

- 예제 코드: [소득 예측 앱](../S03StreamlitModel/app.py), [저장한 모델](../S03StreamlitModel/model.pkl)
