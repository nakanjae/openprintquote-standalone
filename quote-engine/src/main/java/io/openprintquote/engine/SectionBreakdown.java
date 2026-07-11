package io.openprintquote.engine;

import java.math.BigDecimal;
import java.util.List;

/** 한 블록(표지/본문 등)의 세부 행 목록. */
public record SectionBreakdown(List<LineItem> items) {

    public BigDecimal total() {
        return items.stream().map(LineItem::hap).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static final SectionBreakdown ZERO = new SectionBreakdown(List.of());

    public static SectionBreakdown ofTotal(BigDecimal total) {
        return new SectionBreakdown(List.of(
                new LineItem("인쇄비", "", "1식", total, total, "")));
    }
}
