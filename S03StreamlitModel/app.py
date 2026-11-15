# =======================================
# 소득 예측 앱
# 저장한 모델을 불러와 입력 값으로 소득 구간을 예측
# =======================================


# -----------------------------
# model.py — 로드와 예측을 함수로
# -----------------------------
import streamlit as st
import pandas as pd
import joblib

# cache_resource : 무거운 객체(모델)를 한 번만 불러와 리런 때마다 다시 읽지 않게 캐시함
@st.cache_resource
def load_bundle():
    return joblib.load("model.pkl")

# 저장한 모델 묶음(model, features, targets)을 dictionary 로 불러옴
b = load_bundle()
model, features, targets = b["model"], b["features"], b["targets"]

st.title("소득예측")
# 폼 : 제출 버튼을 눌러야 값이 한꺼번에 처리됨(입력할 때마다 리런되는 것을 막음)
with st.form("f"):
    age  = st.number_input("나이", min_value=0, max_value=100, value=20)
    educationNum  = st.number_input("교육수준", min_value=1, max_value=16, value=1)
    hoursPerWeek  = st.number_input("주당근로시간", min_value=1, max_value=100, value=20)
    submitted = st.form_submit_button("예측하기")

if submitted:
    # 입력 값을 학습할 때와 같은 열 이름과 순서의 DataFrame 으로 만들어 예측함
    X = pd.DataFrame([[age, educationNum, hoursPerWeek]], columns=features)
    pred  = model.predict(X)[0]
    proba = model.predict_proba(X)[0]
    st.success(f"예상 소득: {targets[pred]}")
    st.subheader("예상 소득 예측 확률")
    st.bar_chart(pd.Series(proba, index=targets))

# -----------------------------
# 
# -----------------------------




# -----------------------------
# 
# -----------------------------




# -----------------------------
# 
# -----------------------------
