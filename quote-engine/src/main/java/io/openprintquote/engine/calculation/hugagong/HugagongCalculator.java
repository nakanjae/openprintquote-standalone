package io.openprintquote.engine.calculation.hugagong;

import io.openprintquote.engine.calculation.imposition.CoverImposition;
import io.openprintquote.engine.calculation.paper.PaperPricing;
import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 표지 후가공(코팅 외) — 구형 takeTotal{Bubun/Epoxy/Osi/Missing/Park/Hyung}Cost_don.
 *
 * <ul>
 *   <li>부분코팅/에폭시/오시/미싱: <b>단가 × ⌈r⌉</b> (r=getRyunPerDae(부수, 표지realSize)).
 *       bubun=130,000·epoxy=150,000(고정), osi=hu_sin.osi_gukjun|guketc, missing=hu_sin.mising.</li>
 *   <li>박/형압: <b>max(면적×(perC/10)×부수, 기본비) + 동판비</b>. 면적=max(가로×세로, 50)㎠.</li>
 * </ul>
 * 검증(라이브, A4 무날개): 부분코팅 500부=130,000/5000부=390,000, 에폭시=150,000, 오시=15,000, 미싱=15,000,
 * 박 10×10=125,000, 박 5×5(면적<50)=87,500, 형압 10×10=135,000.
 */
public class HugagongCalculator {

    private final PriceCatalog catalog;
    private final CoverImposition coverImposition;

    public HugagongCalculator(PriceCatalog catalog, CoverImposition coverImposition) {
        this.catalog = catalog;
        this.coverImposition = coverImposition;
    }

    private int ceilR(PaperSize size, double seneker, int busu) {
        SheetForm rs = coverImposition.resolve(size, false, seneker);
        return ceilRByForm(rs, busu);
    }

    private int ceilRByForm(SheetForm rs, int busu) {
        return Math.max(1, (int) Math.ceil(PaperPricing.ryunPerDae(busu, rs)));
    }

    /** 부분코팅 = 130,000 × ⌈r⌉. */
    public BigDecimal bubun(PaperSize size, double seneker, int busu) {
        return BigDecimal.valueOf(130000L * ceilR(size, seneker, busu));
    }
    public BigDecimal bubun(SheetForm realSize, int busu) {
        return BigDecimal.valueOf(130000L * ceilRByForm(realSize, busu));
    }

    /** 에폭시 = 150,000 × ⌈r⌉. */
    public BigDecimal epoxy(PaperSize size, double seneker, int busu) {
        return BigDecimal.valueOf(150000L * ceilR(size, seneker, busu));
    }
    public BigDecimal epoxy(SheetForm realSize, int busu) {
        return BigDecimal.valueOf(150000L * ceilRByForm(realSize, busu));
    }

    /** 오시 = hu_sin.osi_{gukjun|guketc} × ⌈r⌉. (국전지만 gukjun) */
    public BigDecimal osi(PaperSize size, double seneker, int busu) {
        SheetForm rs = coverImposition.resolve(size, false, seneker);
        return osiByForm(rs, busu);
    }
    public BigDecimal osi(SheetForm realSize, int busu) {
        return osiByForm(realSize, busu);
    }
    private BigDecimal osiByForm(SheetForm rs, int busu) {
        int danga = catalog.price("hu_sin", rs == SheetForm.GUK_1 ? "osi_gukjun" : "osi_guketc");
        return BigDecimal.valueOf((long) danga * ceilRByForm(rs, busu));
    }

    /** 미싱 = hu_sin.mising × ⌈r⌉. */
    public BigDecimal missing(PaperSize size, double seneker, int busu) {
        return BigDecimal.valueOf((long) catalog.price("hu_sin", "mising") * ceilR(size, seneker, busu));
    }
    public BigDecimal missing(SheetForm realSize, int busu) {
        return BigDecimal.valueOf((long) catalog.price("hu_sin", "mising") * ceilRByForm(realSize, busu));
    }

    /** 박 = max(면적×(park_perC/10)×부수, base_park) + park_dongpan. 면적=max(가로×세로,50). */
    public BigDecimal park(double garo, double sero, int busu) {
        return areaCost(garo, sero, busu, "park_perC", "base_park", "park_dongpan");
    }

    /** 형압 = max(면적×(ap_perC/10)×부수, base_ap) + ap_dongpan. */
    public BigDecimal hyungAp(double garo, double sero, int busu) {
        return areaCost(garo, sero, busu, "ap_perC", "base_ap", "ap_dongpan");
    }

    private BigDecimal areaCost(double garo, double sero, int busu,
                                String perCKey, String baseKey, String dongpanKey) {
        double area = Math.max(garo * sero, 50);
        double danga = catalog.price("hu_sin", perCKey) / 10.0;
        double a = area * danga * busu;
        double base = catalog.price("hu_sin", baseKey);
        if (a < base) a = base;
        return BigDecimal.valueOf((long) a + catalog.price("hu_sin", dongpanKey));
    }
}
