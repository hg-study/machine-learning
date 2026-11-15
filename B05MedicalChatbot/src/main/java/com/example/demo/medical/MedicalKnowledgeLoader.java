package com.example.demo.medical;

/*
============================================================
MedicalKnowledgeLoader.java 파일 전체 용도
============================================================
- AI Hub "필수의료 의학지식 데이터" 샘플(JSON)을 읽어 검색용 지식 문서로 만드는 로더.
- 두 종류를 모두 읽는다.
    1) 01.원천데이터  : 의학 문헌·증례 요약문 (content 필드)
    2) 02.라벨링데이터 : 질문-답변 쌍 (question / answer 필드)
- 앱이 켜질 때 1회 실행되며, 결과를 MedicalSearchService 에 넘겨 인덱싱시킨다.
============================================================
주의 — 이 데이터의 인코딩
============================================================
- AI Hub 파일은 UTF-8 BOM(맨 앞에 보이지 않는 3바이트)이 붙어 있다.
- 그냥 읽으면 첫 글자가 깨져 JSON 파싱이 실패한다.
- 그래서 읽은 뒤 BOM 문자(﻿)를 직접 제거한다.
============================================================
*/

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class MedicalKnowledgeLoader implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger log = LoggerFactory.getLogger(MedicalKnowledgeLoader.class);

    /** AI Hub 파일 맨 앞에 붙어 있는 보이지 않는 문자(BOM) */
    private static final char BOM = '﻿';

    /** 너무 짧은 글은 지식으로서 쓸모가 없으므로 버린다 */
    private static final int MIN_CONTENT_LENGTH = 30;

    private final ObjectMapper mapper = new ObjectMapper();
    private final MedicalSearchService searchService;
    private final String dataRoot;

    public MedicalKnowledgeLoader(MedicalSearchService searchService,
                                  @Value("${medical.data-root:src/main/resources/medical-data/Sample}") String dataRoot) {
        this.searchService = searchService;
        this.dataRoot = dataRoot;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        load();
    }

    /*
    ============================================================
    load() 용도
    ============================================================
    - 데이터 폴더를 훑어 JSON 을 전부 읽고, 지식 문서 목록으로 바꿔 검색 서비스에 넘긴다.
    - 폴더가 없으면 경고만 남기고 조용히 넘어간다(교재 실습 중 데이터 없이도 서버는 떠야 하므로).
    ============================================================
    */
    public void load() {
        Path root = Path.of(dataRoot);
        if (!Files.isDirectory(root)) {
            log.warn("의료 데이터 폴더를 찾을 수 없습니다: {} — 지식 없이 기동합니다.", root.toAbsolutePath());
            searchService.index(List.of());
            return;
        }

        List<MedicalDocument> docs = new ArrayList<>();
        long started = System.currentTimeMillis();

        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(p -> p.toString().toLowerCase().endsWith(".json"))
                 .forEach(p -> parseOne(p, docs));
        } catch (IOException ex) {
            log.error("의료 데이터 폴더를 읽는 중 오류", ex);
        }

        log.info("의료 지식 {}건을 읽었습니다. ({}ms)", docs.size(), System.currentTimeMillis() - started);
        searchService.index(docs);
    }

    /*
    ============================================================
    parseOne() 용도
    ============================================================
    - 파일 하나를 읽어 형태에 맞는 MedicalDocument 로 바꾼다.
    - 원천데이터(content) 와 라벨링데이터(question/answer) 두 형태를 모두 처리한다.
    - 한 파일이 깨져도 전체가 멈추지 않도록 파일 단위로 예외를 삼킨다.
    ============================================================
    */
    private void parseOne(Path path, List<MedicalDocument> out) {
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            if (!raw.isEmpty() && raw.charAt(0) == BOM) {
                raw = raw.substring(1);              //  BOM 제거 — 없으면 파싱 실패
            }
            JsonNode node = mapper.readTree(raw);

            String question = text(node, "question");
            String answer   = text(node, "answer");
            String content  = text(node, "content");

            if (!question.isBlank()) {
                // 라벨링데이터 — 질문과 답변이 한 쌍
                String body = answer.isBlank() ? question : question + "\n" + answer;
                out.add(new MedicalDocument(
                        "QA-" + text(node, "qa_id"),
                        MedicalDocument.Kind.QA,
                        domainName(node.path("domain").asInt(-1)),
                        shorten(question),
                        body,
                        path.getFileName().toString()));
            } else if (content.length() >= MIN_CONTENT_LENGTH) {
                // 원천데이터 — 의학 문헌 요약문
                out.add(new MedicalDocument(
                        "SRC-" + text(node, "c_id"),
                        MedicalDocument.Kind.LITERATURE,
                        domainName(node.path("domain").asInt(-1)),
                        shorten(content),
                        content,
                        path.getFileName().toString()));
            }
        } catch (Exception ex) {
            log.debug("건너뜀 {} : {}", path.getFileName(), ex.getMessage());
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode v = node.path(field);
        return v.isMissingNode() || v.isNull() ? "" : v.asText("").trim();
    }

    /** 목록에 보여 줄 짧은 제목 */
    private String shorten(String s) {
        String one = s.replaceAll("\\s+", " ").trim();
        return one.length() <= 60 ? one : one.substring(0, 60) + "…";
    }

    /*
    ============================================================
    domainName() 용도
    ============================================================
    - AI Hub 는 진료과를 숫자로 저장한다. 사람이 읽을 이름으로 바꿔 준다.
    - 데이터 설명서의 domain 코드표를 그대로 옮긴 것.
    ============================================================
    */
    private String domainName(int code) {
        return switch (code) {
            case 1 -> "외과";            case 2 -> "예방의학";
            case 3 -> "정신건강의학과";   case 4 -> "신경과/신경외과";
            case 5 -> "피부과";          case 6 -> "안과";
            case 7 -> "이비인후과";       case 8 -> "비뇨의학과";
            case 9 -> "방사선종양학과";   case 10 -> "병리과";
            case 11 -> "마취통증의학과";  case 12 -> "의료법규";
            case 13 -> "기타";           case 14 -> "산부인과";
            case 15 -> "소아청소년과";    case 16 -> "응급의학과";
            case 17 -> "내과";
            default -> "미분류";
        };
    }
}
