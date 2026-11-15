package com.example.demo.medical;

/*
============================================================
MedicalDocument.java 파일 전체 용도
============================================================
- 검색 대상이 되는 "지식 한 조각"을 담는 그릇.
- 04단원의 Document 와 같은 역할이지만, 담는 내용이 API 설명이 아니라 의학 지식이다.
============================================================
각 항목 설명
============================================================
- id       : 문서 고유 번호 (SRC-xxx = 문헌, QA-xxx = 질의응답)
- kind     : 문헌인가 질의응답인가
- domain   : 진료과 (내과, 산부인과 …)
- title    : 목록에 보여 줄 짧은 제목
- text     : 검색과 답변 근거로 쓰는 본문 전체
- source   : 원본 파일 이름 (출처 표시용)
============================================================
*/
public record MedicalDocument(
        String id,
        Kind kind,
        String domain,
        String title,
        String text,
        String source
) {

    public enum Kind {
        /** 의학 문헌·증례 요약문 */
        LITERATURE("의학문헌"),
        /** 질문-답변 쌍 */
        QA("질의응답");

        private final String label;

        Kind(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    /** 사용자에게 보여 줄 출처 한 줄 */
    public String citation() {
        return "[%s · %s] %s".formatted(kind.label(), domain, title);
    }
}
