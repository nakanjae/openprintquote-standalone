package io.openprintquote.engine.calculation.output;

import io.openprintquote.engine.calculation.imposition.BonImposition.BonLayout;
import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 본문 CTP 출력비 — don/nondon 두 경로. 단가는 라이브 DB(category=ctp)에서 조회.
 * 구형 {@code takeTotalBonCtpCost_don/_nondon} 재현. 검증: A5 146p(don)·154p(nondon) = 40통×7000=280,000.
 */
public class BonCtpCalculator {

    private final PriceCatalog catalog;

    public BonCtpCalculator(PriceCatalog catalog) {
        this.catalog = catalog;
    }

    private BigDecimal danga(SheetForm realSize, boolean uv) {
        return BigDecimal.valueOf(catalog.price("ctp", CtpPricing.ctpKeyName(realSize, uv)));
    }

    /** 돈땡 경로 CTP비. ctpYes=false(필름/소부 등)면 0. */
    public BigDecimal don(SheetForm realSize, int plates, BonLayout layout, boolean ctpYes, boolean uv) {
        if (!ctpYes) return BigDecimal.ZERO;
        int pan = CtpPricing.panDon(plates, layout.daeJung(), layout.donDivisors().size());
        return BigDecimal.valueOf(pan).multiply(danga(realSize, uv));
    }

    /** nondon 경로 CTP비(출력대수 = 반단계 반올림). */
    public BigDecimal nondon(SheetForm realSize, int plates, double daeOutput, boolean ctpYes, boolean uv) {
        if (!ctpYes) return BigDecimal.ZERO;
        double pan = CtpPricing.panNondon(plates, daeOutput);
        return BigDecimal.valueOf(pan).multiply(danga(realSize, uv));
    }
}
