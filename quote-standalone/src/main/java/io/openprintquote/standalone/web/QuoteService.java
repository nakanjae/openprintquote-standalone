package io.openprintquote.standalone.web;

import io.openprintquote.engine.EstimateBreakdown;
import io.openprintquote.engine.EstimateEngine;
import io.openprintquote.engine.LineItem;
import io.openprintquote.engine.SectionBreakdown;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * private quote-api의 {@code QuoteController} 계산/응답 조립 로직을 Spring 없이 이식한 것.
 * 두 저장소의 동작이 갈라지지 않도록 로직은 의도적으로 그대로 복제했다.
 */
public final class QuoteService {

    private final EstimateEngine engine;

    public QuoteService(EstimateEngine engine) {
        this.engine = engine;
    }

    public CalcData calculate(QuoteRequest request) {
        Map<String, Object> spec = request.toEngineSpec();
        CalcData result = new CalcData();
        try {
            EstimateBreakdown bd = engine.calculate(spec);
            result.setAllTotal(bd.allTotal().doubleValue());
            result.setEst(buildEst(bd, spec));
            result.setSpec(buildSpec(spec));
            result.setSpecClass(spec);
            LocalDate today = LocalDate.now();
            result.setEstDate(today.getYear() + "년 " + today.getMonthValue() + "월 " + today.getDayOfMonth() + "일");
        } catch (UnsupportedOperationException e) {
            result.setMsg("미지원: " + e.getMessage());
        } catch (Exception e) {
            result.setMsg("오류: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        return result;
    }

    public String serverTime() {
        LocalDate today = LocalDate.now();
        return today.getYear() + "년 " + today.getMonthValue() + "월 " + today.getDayOfMonth() + "일";
    }

    private String buildSpec(Map<String, Object> s) {
        StringBuilder sb = new StringBuilder();
        String category = str(s, "category", "");

        sb.append("<div style='column-count:2;column-gap:24px;font-size:13px'>");

        String categoryLabel = switch (category) {
            case "book" -> "책자";
            case "cada" -> "책자(각권)";
            case "pam" -> "낱장";
            case "digBook" -> "디지털 책자";
            case "digPam" -> "디지털 낱장";
            default -> category;
        };
        addSpecRow(sb, "품목", categoryLabel);
        addSpecRow(sb, "규격", str(s, "size", ""));
        addSpecRow(sb, "부수", str(s, "busu", "") + "부");

        // CTP는 오프셋 전용 개념 — 디지털(POD)은 출력방식 자체가 없어(digitalSection()도
        // outPut을 안 읽는다) 스펙에 표시하지 않는다.
        boolean isDigitalCategory = "digBook".equals(category) || "digPam".equals(category);
        String outPut = str(s, "outPut", "");
        if (!isDigitalCategory && !outPut.isBlank()) addSpecRow(sb, "출력방식", outPut);

        boolean isHard = "하드커버".equals(str(s, "bindVal", ""));
        if (isHard) {
            String dupGae = str(s, "hardDupGae", "없음");
            addSpecRow(sb, "덮개표지", dupGae);
            if ("있음".equals(dupGae)) {
                addSpecRow(sb, "덮개표지 사양", str(s, "dupGaePaper", "") + " " + str(s, "dupGaeWeight", "")
                        + " / " + str(s, "dupGaePrintColor", ""));
            }
            addSpecRow(sb, "제본유형", str(s, "kindOfHard", ""));
            String savaryKind = str(s, "kindOfSavary", "");
            addSpecRow(sb, "사바리", savaryKind);
            if ("인쇄사바리".equals(savaryKind)) {
                addSpecRow(sb, "인쇄사바리표지 사양", str(s, "savaryPaper", "") + " " + str(s, "savaryWeight", "")
                        + " / " + str(s, "savaryPrintColor", ""));
            }
        } else {
            String coverPaper = str(s, "coverPaper", "");
            String coverWeight = str(s, "coverWeight", "");
            String coverColor = str(s, "coverPrintColor", "");
            if (!coverPaper.isBlank())
                addSpecRow(sb, "표지", coverPaper + " " + coverWeight + " / " + coverColor);

            String nalGae = str(s, "coverNalGae", "없음");
            if ("있음".equals(nalGae)) addSpecRow(sb, "표지날개", "있음");

            String coating = str(s, "coating", "없음");
            if (!"없음".equals(coating) && !coating.isBlank()) addSpecRow(sb, "코팅", coating);
        }

        String bookVar = str(s, "bookVar", "");
        if (bookVar.contains("면지")) {
            String myunPaper = str(s, "myunPaper", "");
            String myunWeight = str(s, "myunWeight", "");
            addSpecRow(sb, "면지", myunPaper + " " + myunWeight);
        }

        String bon1Paper = str(s, "bon1Paper", "");
        String bon1Weight = str(s, "bon1Weight", "");
        String bon1Color = str(s, "bon1PrintColor", "");
        String bon1Page = str(s, "bon1Page", "");
        if (!bon1Paper.isBlank())
            addSpecRow(sb, "본문", bon1Paper + " " + bon1Weight + " / " + bon1Color + " / " + bon1Page + "p");

        String bon2Page = str(s, "bon2Page", "0");
        if (!"0".equals(bon2Page) && !bon2Page.isBlank()) {
            String bon2Paper = str(s, "bon2Paper", "");
            String bon2Weight = str(s, "bon2Weight", "");
            addSpecRow(sb, "본문2", bon2Paper + " " + bon2Weight + " / " + bon2Page + "p");
        }

        String bindVal = str(s, "bindVal", "");
        if (!bindVal.isBlank()) addSpecRow(sb, "제본", bindVal);

        sb.append("</div>");
        return sb.toString();
    }

    /** column-count 레이아웃에서 항목 하나가 컬럼 경계에서 잘리지 않도록 break-inside:avoid. */
    private void addSpecRow(StringBuilder sb, String label, String value) {
        if (value == null || value.isBlank()) return;
        sb.append("<div style='break-inside:avoid;display:flex;padding:2px 0'>")
          .append("<span style='color:#555;white-space:nowrap;min-width:64px'>").append(label).append("</span>")
          .append("<span style='margin-left:8px'>").append(value).append("</span>")
          .append("</div>");
    }

    private List<Map<String, Object>> buildEst(EstimateBreakdown bd, Map<String, Object> spec) {
        List<Map<String, Object>> rows = new ArrayList<>();
        String category = str(spec, "category", "");

        if ("pam".equals(category) || category.startsWith("dig")) {
            addSection(rows, "인쇄", bd.cover());
        } else {
            boolean isHardDupGae = "하드커버".equals(str(spec, "bindVal", ""))
                    && "있음".equals(str(spec, "hardDupGae", "없음"));
            String coverLabel = isHardDupGae ? "덮개표지" : "표지";
            String huLabel = isHardDupGae ? "덮개 후가공" : "후가공";
            if (bd.coverTotal().compareTo(BigDecimal.ZERO) > 0)
                addSection(rows, coverLabel, bd.cover());
            if (bd.myunTotal().compareTo(BigDecimal.ZERO) > 0)
                addSection(rows, "면지", bd.myun());
            if (bd.savaryCoverTotal().compareTo(BigDecimal.ZERO) > 0)
                addSection(rows, "인쇄사바리표지", bd.savaryCover());
            if (bd.bon1Total().compareTo(BigDecimal.ZERO) > 0)
                addSection(rows, "본문", bd.bon1());
            if (bd.bon2Total().compareTo(BigDecimal.ZERO) > 0)
                addSection(rows, "본문2", bd.bon2());
            if (bd.bindTotal().compareTo(BigDecimal.ZERO) > 0)
                addSection(rows, "제본", bd.bind());
            if (bd.huTotal().compareTo(BigDecimal.ZERO) > 0)
                addSection(rows, huLabel, bd.hu());
        }
        return rows;
    }

    private void addSection(List<Map<String, Object>> rows, String label, SectionBreakdown section) {
        addHeader(rows, label, section.total());
        for (LineItem item : section.items())
            rows.add(toRow(item));
    }

    private void addHeader(List<Map<String, Object>> rows, String label, BigDecimal total) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("content", label);
        row.put("size", "");
        row.put("unit", "");
        row.put("danga", 0);
        row.put("hap", total.doubleValue());
        row.put("bigo", "");
        rows.add(row);
    }

    private Map<String, Object> toRow(LineItem item) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("content", item.content());
        row.put("size",    item.size());
        row.put("unit",    item.unit());
        row.put("danga",   item.danga().doubleValue());
        row.put("hap",     item.hap().doubleValue());
        row.put("bigo",    item.bigo());
        return row;
    }

    private String str(Map<String, Object> s, String key, String def) {
        Object v = s.get(key);
        return v == null ? def : String.valueOf(v);
    }
}
