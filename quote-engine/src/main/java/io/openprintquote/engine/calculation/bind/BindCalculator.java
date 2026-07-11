package io.openprintquote.engine.calculation.bind;

import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 제본비(무선/중철) — 구형 {@code takeTotalBindCost_don} 의 book/cada soft 경로.
 *
 * <pre>
 *   제본공임 = 제본대수 × 단가[cada.a4_{버킷}.{way}] × 부수(최소500)   (기본비 floor)
 *   날개공임 = 단가[날개공임.{규격}.no] × 원부수                       (기본비 100,000 floor, 날개有일 때)
 *   버킷 = ⌈부수/1000⌉×1000, 최대 10000.  단가 name 은 규격 무관 항상 "a4_".
 * </pre>
 *
 * <p>검증(라이브): A5 146p 3000부 무선좌철 = 11대×19×3000 = 627,000. (날개무)
 */
public class BindCalculator {

    private final PriceCatalog catalog;
    private final BindImposition imposition;

    public BindCalculator(PriceCatalog catalog, BindImposition imposition) {
        this.catalog = catalog;
        this.imposition = imposition;
    }

    /** 제본비 상세 — 견적서 est 표시용. daeSu/unitDanga 별도 노출. */
    public record BindResult(BigDecimal total, int daeSu, int unitDanga) {}

    /** 부수→단가 버킷: ⌈부수/1000⌉×1000, 최대 10000. (부수<500 은 호출 전 500 으로 보정) */
    public static int dangaBucket(int busu) {
        int b = (int) (Math.ceil(busu / 1000.0) * 1000);
        return Math.min(b, 10000);
    }

    /**
     * 무선/중철 제본비.
     * @param nalGae 날개 유무(표지 날개 → 날개공임 추가)
     */
    public BigDecimal softBind(BindKind kind, PaperSize size, int page, int page2, int busu,
                               boolean coverCheck, int weight1, int weight2,
                               boolean hasHugagong, boolean hasMyunji, boolean nalGae) {
        int orginBusu = busu;
        int effBusu = Math.max(busu, 500);
        int bucket = dangaBucket(effBusu);

        int daeSu = imposition.bindDae(size, page, page2, coverCheck, weight1, weight2, hasHugagong, hasMyunji);
        int danga = catalog.bindDanga("cada", "a4_" + bucket, kind.way);
        long bindGongIm = (long) daeSu * danga * effBusu;
        int base = catalog.bindDanga("cada", kind.baseName, kind.baseWay);
        if (bindGongIm < base) bindGongIm = base;

        long total = bindGongIm;
        if (nalGae) {
            total += nalGae(size, orginBusu);
        }
        return BigDecimal.valueOf(total);
    }

    /** softBind + 상세(daeSu, unitDanga) 반환. 견적서 est 표시용. */
    public BindResult softBindResult(BindKind kind, PaperSize size, int page, int page2, int busu,
                                      boolean coverCheck, int weight1, int weight2,
                                      boolean hasHugagong, boolean hasMyunji, boolean nalGae) {
        int orginBusu = busu;
        int effBusu = Math.max(busu, 500);
        int bucket = dangaBucket(effBusu);
        int daeSu = imposition.bindDae(size, page, page2, coverCheck, weight1, weight2, hasHugagong, hasMyunji);
        int danga = catalog.bindDanga("cada", "a4_" + bucket, kind.way);
        long bindGongIm = (long) daeSu * danga * effBusu;
        int base = catalog.bindDanga("cada", kind.baseName, kind.baseWay);
        if (bindGongIm < base) bindGongIm = base;
        long total = bindGongIm;
        if (nalGae) total += nalGae(size, orginBusu);
        return new BindResult(BigDecimal.valueOf(total), daeSu, danga);
    }

    /** 날개공임 = 단가[날개공임.{규격}.no] × 부수, 기본비 100,000 floor. */
    public long nalGae(PaperSize size, int busu) {
        int danga = catalog.bindDanga("날개공임", size.priceLabel(), "no");
        long nal = (long) danga * busu;
        int base = catalog.bindDanga("날개공임기본비", "기본비", "기본비");
        return Math.max(nal, base);
    }

    /** 날개공임 원단가(견적서 표시용) — 하드커버 덥개(재킷) 공임이 이 단가를 그대로 재사용한다. */
    public int nalGaeUnitDanga(PaperSize size) {
        return catalog.bindDanga("날개공임", size.priceLabel(), "no");
    }
}
