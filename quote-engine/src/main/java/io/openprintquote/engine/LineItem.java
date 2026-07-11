package io.openprintquote.engine;

import java.math.BigDecimal;

/** 견적 테이블 한 행(규격·수량·단가·합계). */
public record LineItem(
        String content,
        String size,
        String unit,
        BigDecimal danga,
        BigDecimal hap,
        String bigo
) {}
