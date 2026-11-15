# =======================================
# Streamlit 화면 요소
# 텍스트, 입력 위젯, 버튼, 표와 차트, 레이아웃, 세션 상태를 한 파일에서 확인
# =======================================

import streamlit as st

# ----------------------------------
# 기본
# ----------------------------------
# Streamlit : 파이썬 코드만으로 웹 화면을 만드는 라이브러리. 위에서 아래로 실행되고, 입력이 바뀔 때마다 파일 전체가 다시 실행됨(리런)
st.title("첫번째 페이지 입니다")
st.title("큰 제목")
st.header("중간 제목")
st.subheader("작은 제목")
st.write("일반 텍스트")
st.markdown("**굵게** *기울임* `코드`")   # 마크다운 문법 사용
st.caption("작은 회색 설명")
st.code("print('hi')", language="python")  # 코드 블록

# ----------------------------------
# 입력 위젯
# ----------------------------------
name = st.text_input("이름", placeholder="홍길동")
age  = st.number_input("나이", min_value=0, max_value=100, value=50)
job  = st.selectbox("직업", ["학생", "회사원", "기타"])
lvl  = st.slider("만족도", 0, 100, 50)
agree = st.checkbox("동의합니다")
dark  = st.toggle("다크 모드")

st.write(name, age, job, lvl, agree, dark)     # 값이 그대로 변수에 담겨 있다

# ----------------------------------
# 버튼과 이벤트 처리
# ----------------------------------
if st.button("인사하기", type="primary"):
    st.success("버튼이 클릭되었습니다!")   # 눌렀을 때만 실행

from pathlib import Path
CSV_PATH = Path("data.csv")         # /app/data.csv (working_dir 기준)
csv_bytes = CSV_PATH.read_bytes()
st.download_button("CSV 다운로드", data=csv_bytes, file_name="data.csv")

# ----------------------------------
# 표와 차트
# ----------------------------------

import pandas as pd, numpy as np
df = pd.DataFrame(np.random.randn(20, 3), columns=["A", "B", "C"])

st.dataframe(df, hide_index=True, use_container_width=True)   # 정렬·스크롤 되는 표
st.data_editor(df, num_rows="dynamic", width=600) # 직접 수정 가능한 표

st.line_chart(df)                    # 선 차트
st.bar_chart(df)                     # 막대 차트
st.area_chart(df)                    # 영역 차트

# ----------------------------------
# 레이아웃 — 화면 나누기
# ----------------------------------

col1, col2 = st.columns(2)      # 화면을 2칸으로
with col1:
    st.metric("온도", "25°C", "+2°C")
with col2:
    st.metric("습도", "60%", "-5%")

tab1, tab2 = st.tabs(["데이터", "차트"])   # 탭으로 전환

with tab1:
    st.line_chart(df)                    # 선 차트

with tab2:
    st.bar_chart(df)                     # 막대 차트

with st.sidebar:                        # 왼쪽 사이드바에 배치
    menu = st.selectbox("메뉴", ["홈", "설정"])

with st.expander("자세히 보기"):     # 접었다 펴는 영역
    st.write("숨겨둔 내용")

# ----------------------------------
# 값 기억하기 — 세션 상태와 폼
# ----------------------------------
# 세션 상태: 리런돼도 유지되는 저장소
if "count" not in st.session_state:
    st.session_state.count = 0

if st.button("증가"):
    st.session_state.count += 1
st.write("현재 값:", st.session_state.count)



with st.form("my_form"):
    email = st.text_input("이메일")
    submitted = st.form_submit_button("제출")  # 이걸 눌러야 처리
    if submitted:
        st.success("제출 완료!")