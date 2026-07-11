package io.openprintquote.engine.calculation.output;

import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 표지 CTP 출력비 — 구형 {@code takeTotalCoverCtpCost_don}.
 *
 * <pre>
 *   표지 CTP비 = 도수 × ctp단가[getOutPutSize(표지realSize)]      (단일 대, 출력옵션=CTP일 때만)
 * </pre>
 *
 * <p>표지 CTP 의 판형은 종이(getRealSizeForCover)와 <b>다른</b> {@code getOutPutSize} 매핑을 쓴다
 * ({@link CtpPricing#coverOutputSize}). 검증(라이브): A4 두꺼움(SA_4)→사육2=7000→8×7000=56,000,
 * A4 얇음(GUK_4)→국2=6000→48,000, 단면4도→4×6000=24,000.
 */
public class CoverCtpCalculator {

    private final PriceCatalog catalog;

    public CoverCtpCalculator(PriceCatalog catalog) {
        this.catalog = catalog;
    }

    /**
     * @param realSize 표지 인쇄 realSize. @param plates 도수.
     * @param r getOutPutSize 용 연수 — book/cada 는 0(getRyunPerDae=0), pam 은 getRyunPerDae(부수, realSize).
     */
    public BigDecimal cost(SheetForm realSize, int plates, boolean ctpYes, boolean uv, double r) {
        if (!ctpYes) return BigDecimal.ZERO;
        SheetForm out = CtpPricing.coverOutputSize(realSize, r);
        int danga = catalog.price("ctp", CtpPricing.ctpKeyName(out, uv));
        return BigDecimal.valueOf((long) plates * danga);
    }
}
