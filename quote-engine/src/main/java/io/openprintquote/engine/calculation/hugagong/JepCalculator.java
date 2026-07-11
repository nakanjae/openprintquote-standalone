package io.openprintquote.engine.calculation.hugagong;

import io.openprintquote.engine.calculation.imposition.CoverImposition;
import io.openprintquote.engine.calculation.paper.PaperPricing;
import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 접지(folding) 후가공비 — 구형 {@code takeTotalJepCost_don}. 단가는 라이브 DB(category=jepji).
 *
 * <p>검증(라이브, A4 무날개): (4p)2단 500부=20,000·5000부=60,000, (16p)8단 5000부=270,000·50000부=825,000,
 * B4 (4p)2단 3000부=60,000.
 */
public class JepCalculator {

    private final PriceCatalog catalog;
    private final CoverImposition coverImposition;

    public JepCalculator(PriceCatalog catalog, CoverImposition coverImposition) {
        this.catalog = catalog;
        this.coverImposition = coverImposition;
    }

    /** 접지비 = ⌈r⌉ × jepji.{dan}dan_{r2}R. (무날개·비합판 표지 realSize 기준) */
    public BigDecimal cost(String jepVal, PaperSize size, boolean nalGae, double seneker, int busu) {
        SheetForm realSize = coverImposition.resolve(size, nalGae, seneker);
        return costByRealSize(jepVal, realSize, busu);
    }

    /** pam 등 SheetForm 직결 경로. */
    public BigDecimal costByRealSize(String jepVal, SheetForm realSize, int busu) {
        int ceilR = (int) Math.ceil(PaperPricing.ryunPerDae(busu, realSize));
        int dan = JepPricing.dan(jepVal);
        int r2 = JepPricing.ryunIndex(dan, ceilR);
        int danga = catalog.price("jepji", JepPricing.keyName(dan, r2));
        return BigDecimal.valueOf((long) ceilR * danga);
    }
}
