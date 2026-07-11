package io.openprintquote.engine.calculation.paper;

import io.openprintquote.engine.calculation.imposition.BonImposition.BonLayout;
import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 본문 종이비 — don/nondon 두 경로. 단가는 라이브 DB(danga_paper) + 할인(danga.paper_discount).
 * 구형 {@code takeTotalBonPaperCost_don/_nondon} 재현.
 *
 * <p>경로별 분해(정대수·돈땡)는 {@link io.openprintquote.engine.calculation.imposition.BonImposition} 의
 * {@code resolveDon}/{@code resolveNondon} 레이아웃을 그대로 사용한다.
 */
public class BonPaperCalculator {

    private final PriceCatalog catalog;

    public BonPaperCalculator(PriceCatalog catalog) {
        this.catalog = catalog;
    }

    /** don 경로: 정량 = 정대수×R(부수) + Σ 돈땡 R(부수/분모); 여분 = (정대수+돈땡수)×대당여분/500. */
    public BigDecimal don(BonLayout layout, int busu, String paper, String weight) {
        SheetForm form = layout.realSize();
        double just = layout.daeJung() > 0
                ? layout.daeJung() * PaperPricing.ryunPerDae(busu, form) : 0.0;
        for (int divisor : layout.donDivisors()) {
            just += PaperPricing.ryunPerDae((double) busu / divisor, form);
        }
        double more = PaperPricing.moreRyunDon(
                layout.daeJung(), layout.donDivisors().size(), PaperPricing.morePaperPerDae(form));
        return assemble(just + more, form, paper, weight);
    }

    /** nondon 경로: 정량 = 정대수×R(부수) + Σ(½·¼) R(부수/분모); 여분 = ⌈정대수⌉×100/500. */
    public BigDecimal nondon(BonLayout layout, int ceilDae, int busu, String paper, String weight) {
        SheetForm form = layout.realSize();
        double just = layout.daeJung() > 0
                ? layout.daeJung() * PaperPricing.ryunPerDae(busu, form) : 0.0;
        for (int divisor : layout.donDivisors()) {
            just += PaperPricing.ryunPerDae((double) busu / divisor, form);
        }
        double more = PaperPricing.moreRyunNondon(ceilDae);
        return assemble(just + more, form, paper, weight);
    }

    /** 할인율 pct(%) 조회 — 견적서 bigo 표시용. */
    public int discountPct(double totalRyun, String paper) {
        String cls = PaperPricing.discountClass(paper);
        int idx = PaperPricing.discountRyunIndex(cls, totalRyun);
        return catalog.price("paper_discount", cls + "_" + idx + "R");
    }

    /** 총연수 × 종이단가 × 할인율 × (국전지 0.7). 원 단위 반올림. */
    private BigDecimal assemble(double totalRyun, SheetForm form, String paper, String weight) {
        String cls = PaperPricing.discountClass(paper);
        int idx = PaperPricing.discountRyunIndex(cls, totalRyun);
        int pct = catalog.price("paper_discount", cls + "_" + idx + "R");
        double rate = (100 - pct) / 100.0;
        int danga = catalog.paperDanga(PaperPricing.paperDangaName(paper), weight.replace("g", ""));
        // 구형은 종이비를 분수(double)로 유지하고 최종 allTotal 단계에서만 반올림한다. 여기선 원본 보존.
        double cost = totalRyun * danga * rate * PaperPricing.regularMultiplier(form);
        return BigDecimal.valueOf(cost);
    }
}
