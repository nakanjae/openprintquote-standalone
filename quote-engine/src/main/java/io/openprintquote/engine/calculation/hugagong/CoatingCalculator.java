package io.openprintquote.engine.calculation.hugagong;

import io.openprintquote.engine.calculation.imposition.CoverImposition;
import io.openprintquote.engine.calculation.paper.PaperPricing;
import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 표지 코팅비 — 구형 {@code takeTotalCoatingCost_don}. 단가는 라이브 DB(category=hu_sin).
 *
 * <p>검증(라이브, A4 무날개): 단면유광 500부=35,000(기본비), 양면유광=70,000, 양면무광=120,000,
 * 단면UV=30,000, 단면유광 5000부=175,000(r&gt;2 sa_2), B4 양면무광 3000부=420,000.
 */
public class CoatingCalculator {

    private final PriceCatalog catalog;
    private final CoverImposition coverImposition;

    public CoatingCalculator(PriceCatalog catalog, CoverImposition coverImposition) {
        this.catalog = catalog;
        this.coverImposition = coverImposition;
    }

    /** "없음" 이면 0. 무날개·비합판 표지 기준(realSize=resolve). */
    public BigDecimal cost(String coating, PaperSize size, boolean nalGae, double seneker, int busu) {
        if (coating == null || "없음".equals(coating) || coating.isEmpty()) {
            return BigDecimal.ZERO;
        }
        SheetForm realSize = coverImposition.resolve(size, nalGae, seneker);
        return costByRealSize(coating, realSize, busu);
    }

    /** pam 등 SheetForm 직결 경로. */
    public BigDecimal costByRealSize(String coating, SheetForm realSize, int busu) {
        if (coating == null || "없음".equals(coating) || coating.isEmpty()) {
            return BigDecimal.ZERO;
        }
        CoatingPricing.Kind kind = CoatingPricing.parseKind(coating);
        double r = PaperPricing.ryunPerDae(busu, realSize);
        CoatingPricing.Size sz = CoatingPricing.size(realSize, r);

        int jang = CoatingPricing.jang(r, sz.julSu());
        int danga = catalog.price("hu_sin", kind.val() + "coating_" + sz.sizeKey());
        int base = catalog.price("hu_sin", kind.val() + "coating_" + sz.baseKey() + "_base");
        int yangBunus = kind.yang() ? catalog.price("hu_sin", "coating_yang_bonus") : 1;

        return BigDecimal.valueOf(CoatingPricing.cost(jang, danga, base, yangBunus));
    }
}
