package io.openprintquote.engine.calculation.print.offset;

import io.openprintquote.engine.domain.SheetForm;

import java.math.BigDecimal;

/**
 * 옵셋 단가표 조회 포트 — <b>단가(숫자)는 코드가 아니라 데이터</b>.
 * 구현체는 DB {@code danga}(category=onesheetprint)에서 읽는다.
 */
public interface OffsetPriceTable {

    /** 표준 경로: 판형+R collapse 규칙으로 통당단가. */
    BigDecimal unitPrice(SheetForm form, int r);

    /** 합판 경로: 접두+인덱스 직접 조회(collapse 미적용). 예) gukjun_3R, guk2_8R. */
    BigDecimal unitPriceByPrefix(String prefix, int r);

    /** 단면1도·양면2도용 고정 기본단가. */
    BigDecimal flatBasePrice();
}
