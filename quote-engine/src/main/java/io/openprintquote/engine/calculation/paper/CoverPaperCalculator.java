package io.openprintquote.engine.calculation.paper;

import io.openprintquote.engine.calculation.imposition.CoverImposition;
import io.openprintquote.engine.calculation.print.offset.CombinedCoverPlate;
import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.domain.PrintColor;
import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 표지 종이비 — 구형 {@code takeTotalCoverPaperCost_don}.
 *
 * <pre>
 *   표지 종이비 = (정매수 + 여분) × 종이단가 × 할인율          (★본문과 달리 ×0.7 없음★, 최종 floor)
 *   정매수(just) = getRyunPerDae(부수, 표지realSize)           (단일 대, 분수)
 *   여분(more)   = coverMore(realSize, 단면류?, just)/500       (ryun≤2 면 4절 인쇄로 분모↑)
 * </pre>
 *
 * <p>realSize 는 {@link CoverImposition#resolve}(인쇄와 동일). <b>검증 범위(라이브)</b>: 무날개·비합판
 * (A4/B4/B5/A5 얇은책) + <b>합판(A5무 두꺼움·A5/B5 날개) → {@link #combined} 통수경로</b>. A3 무날개는
 * resolve(GUK_1)와 종이(GUK_2)가 어긋남 → 미지원(별도 확인 필요).
 */
public class CoverPaperCalculator {

    private final PriceCatalog catalog;
    private final CoverImposition coverImposition;

    public CoverPaperCalculator(PriceCatalog catalog, CoverImposition coverImposition) {
        this.catalog = catalog;
        this.coverImposition = coverImposition;
    }

    /**
     * 표지 종이비(무날개·날개·합판 모두). realSize=resolve(=getRealSizeForCover, 운영 jar 와 일치).
     * 합판(A5무 두꺼움·A5/B5 날개)이면 통수경로({@link #combined})로 분기. A3 은 미지원.
     * 검증: A4 날개 SA_3 3.46R, B4 날개 SA_2 5.2R, 합판 6케이스(아래 {@link #combined}).
     * @param seneker 책등 두께(cm). {@link CoverImposition#seneker}로 계산.
     */
    public BigDecimal simple(PaperSize size, boolean nalGae, double seneker, int busu,
                             PrintColor color, String paper, String weight) {
        CombinedCoverPlate plate = coverImposition.resolveCombined(size, nalGae, seneker);
        if (plate != null) {
            return combined(plate, coverImposition.resolve(size, nalGae, seneker), busu, color, paper, weight);
        }
        if (size == PaperSize.A3) {
            throw new UnsupportedOperationException("A3 표지 종이 realSize 미확정(세네커 무관 GUK_2 관측)");
        }
        return byRealSize(coverImposition.resolve(size, nalGae, seneker), busu, color, paper, weight);
    }

    /**
     * 합판 표지 종이비 — 통수경로 역추적(라이브 실측 검증, 2026-06-24 이어서).
     *
     * <p>인쇄(통수경로)와 달리 <b>정매수는 합판 통수(multNup)를 분모</b>로, <b>여분은 resolve realSize 의
     * {@code coverMore} 규칙</b>(그 realSize 의 절수로 ryun 산정)을 그대로 쓴다 — print 와 동일한 "이중 분모" quirk.
     * <pre>
     *   정매수 just = 부수 / 500 / multNup
     *   여분  more = coverMore(resolveRealSize, 단면류?, ryun=부수/500/resolve절수)
     *   종이비 = (just + more) × 종이단가 × 할인율   (×0.7 없음, floor)
     * </pre>
     *
     * <p><b>검증(아트 250g, 라이브 floor 일치):</b>
     * <ul>
     *   <li>A5 무날개(통수8, resolve=GUK_4): 500부=32,512(0.22R) / 5000부=238,425(1.65R)</li>
     *   <li>A5 날개(통수4, resolve=SA_JANG6→more 0): 500부=36,125 / 5000부=361,250</li>
     *   <li>B5 날개(통수2, resolve=SA_3→more 0.1333): 500부=91,516 / 5000부=741,766</li>
     * </ul>
     *
     * <p>⚠️ <b>미해결</b>: A5 무날개는 세네커 약 7cm 초과 시 통수가 8→4(표준 GUK_4)로 전환됨(인쇄 포함).
     * 경계가 세네커 단순값이 아니라(평량/페이지 복합) 미확정 → 이 메서드는 기존 합판 print 가 지원하는
     * 합판 band(통수8) 기준이며, large-seneker A5무는 print·종이 공통 후속 과제.
     */
    public BigDecimal combined(CombinedCoverPlate plate, SheetForm resolveForm, int busu,
                               PrintColor color, String paper, String weight) {
        double just = busu / 500.0 / plate.multNup();
        double ryunForMore = PaperPricing.ryunPerDae(busu, resolveForm);
        double more = PaperPricing.coverMore(resolveForm, PaperPricing.isCoverMoreDanType(color), ryunForMore);
        return assemble(resolveForm, just + more, busu, paper, weight);
    }

    /**
     * realSize 직접 지정(낱장 pam 용 — 규격=realSize, 세네커 무관). 종이비 공식은 표지와 동일(×0.7 없음).
     * pam 은 인쇄·종이·CTP 가 모두 이 realSize 를 쓴다(구형 검증: 국8절 0.225R → 12,785).
     */
    public BigDecimal byRealSize(SheetForm form, int busu, PrintColor color, String paper, String weight) {
        double just = PaperPricing.ryunPerDae(busu, form);
        double more = PaperPricing.coverMore(form, PaperPricing.isCoverMoreDanType(color), just);
        return assemble(form, just + more, busu, paper, weight);
    }

    /**
     * 면지(인쇄없음) 종이비 — 구형 takeTotalMyunPaperCost_don(book). realSize=myunRealSize, 여분=50기준, ×0.7 없음.
     * 검증(라이브): A4 500부 백상지70=23,085(0.55R), A5 500부=11,542, A4 5000부=214,062.
     */
    public BigDecimal myunNoPrint(PaperSize size, int busu, String paper, String weight) {
        SheetForm form = PaperPricing.myunRealSize(size);
        double just = PaperPricing.ryunPerDae(busu, form);
        double more = PaperPricing.myunMoreNoPrint(form, just);
        return assemble(form, just + more, busu, paper, weight);
    }

    /** 할인율 pct(%) 조회 — 견적서 bigo 표시용. */
    public int discountPct(double totalRyun, String paper) {
        String cls = PaperPricing.discountClass(paper);
        int idx = PaperPricing.discountRyunIndex(cls, totalRyun);
        return catalog.price("paper_discount", cls + "_" + idx + "R");
    }

    private BigDecimal assemble(SheetForm form, double total, int busu, String paper, String weight) {
        String cls = PaperPricing.discountClass(paper);
        int idx = PaperPricing.discountRyunIndex(cls, total);
        int pct = catalog.price("paper_discount", cls + "_" + idx + "R");
        double rate = (100 - pct) / 100.0;
        int danga = catalog.paperDanga(PaperPricing.paperDangaName(paper), weight.replace("g", ""));
        double cost = total * danga * rate;
        return BigDecimal.valueOf(Math.floor(cost)); // 구형: Math.floor
    }
}
