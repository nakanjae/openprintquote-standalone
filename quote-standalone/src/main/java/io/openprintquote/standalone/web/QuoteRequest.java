package io.openprintquote.standalone.web;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 견적 요청 스펙 — private quote-api의 {@code QuoteRequest}와 필드 계약이 동일하다
 * (문서용 {@code @Schema} 주석만 제외해 이 모듈이 swagger 의존성 없이 순정 Jackson으로 동작).
 * 필드 설명은 SaaS 저장소의 {@code docs/API.md}를 참고.
 */
public record QuoteRequest(
        String category,
        String size,
        Integer busu,
        String coverNalGae,
        String bookVar,
        String outPut,
        String coverPaper,
        String coverWeight,
        String coverPrintColor,
        Boolean coverCheck,
        String coating,
        Integer bon1Page,
        String bon1Paper,
        String bon1Weight,
        String bon1PrintColor,
        Integer bon2Page,
        String bon2Paper,
        String bon2Weight,
        String bon2PrintColor,
        String bindVal,
        String myunPaper,
        String myunWeight,
        String myunPrintColor,
        String osi,
        String missing,
        String epoxy,
        String bubun,
        String hyungAp,
        Double hyungApGaRo,
        Double hyungApSeRo,
        String park,
        Double parkGaRo,
        Double parkSeRo,
        String jepCheck,
        String jepVal,
        // 하드커버(양장) 전용 — bindVal="하드커버"일 때만 사용
        String hardDupGae,
        String kindOfHard,
        String kindOfSavary,
        String savaryPaper,
        String savaryWeight,
        String savaryPrintColor,
        String saCoating,
        String savaryBubun,
        String savaryEpoxy,
        String savaryPark,
        Double savaryParkGaRo,
        Double savaryParkSeRo,
        String savaryHyung,
        Double savaryHyungGaRo,
        Double savaryHyungSeRo,
        String dupGaePaper,
        String dupGaeWeight,
        String dupGaePrintColor,
        String dupGaeCoating,
        String dupGaeBubun,
        String dupGaeEpoxy,
        String dupGaePark,
        Double dupGaeParkGaRo,
        Double dupGaeParkSeRo,
        String dupGaeHyung,
        Double dupGaeHyungGaRo,
        Double dupGaeHyungSeRo,
        // 견적서 표시용 메타데이터 — 계산에 영향 없음
        String title,
        String estCompany,
        String estAddress,
        String estReceiver,
        String estDate,
        String estType
) {
    private static final ObjectMapper JSON = new ObjectMapper();

    /** 엔진의 레거시 Map 계약으로 변환. null 필드는 키 자체가 빠진다. */
    @SuppressWarnings("unchecked")
    public Map<String, Object> toEngineSpec() {
        Map<String, Object> map = JSON.convertValue(this, LinkedHashMap.class);
        map.values().removeIf(v -> v == null);
        return map;
    }
}
