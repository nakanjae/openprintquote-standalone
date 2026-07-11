package io.openprintquote.engine;

import java.math.BigDecimal;

/**
 * 엔진이 반환하는 블록별 금액 분해.
 * pam/digital처럼 단일 블록인 경우 cover에 전체를 담고 나머지는 ZERO.
 */
public record EstimateBreakdown(
        SectionBreakdown cover,
        SectionBreakdown savaryCover,
        SectionBreakdown bon1,
        SectionBreakdown bon2,
        SectionBreakdown bind,
        SectionBreakdown hu,
        SectionBreakdown myun
) {
    public BigDecimal coverTotal()       { return cover.total(); }
    public BigDecimal savaryCoverTotal() { return savaryCover.total(); }
    public BigDecimal bon1Total()  { return bon1.total(); }
    public BigDecimal bon2Total()  { return bon2.total(); }
    public BigDecimal bindTotal()  { return bind.total(); }
    public BigDecimal huTotal()    { return hu.total(); }
    public BigDecimal myunTotal()  { return myun.total(); }

    public BigDecimal allTotal() {
        return coverTotal().add(savaryCoverTotal()).add(bon1Total()).add(bon2Total())
                .add(bindTotal()).add(huTotal()).add(myunTotal());
    }

    /** pam/digital 용: cover 블록 하나로만 구성된 분해. */
    public static EstimateBreakdown ofSection(SectionBreakdown cover) {
        return new EstimateBreakdown(cover, SectionBreakdown.ZERO, SectionBreakdown.ZERO, SectionBreakdown.ZERO,
                SectionBreakdown.ZERO, SectionBreakdown.ZERO, SectionBreakdown.ZERO);
    }

    /** 총액만 있는 최소 분해 (digital 등). */
    public static EstimateBreakdown ofTotal(BigDecimal total) {
        return ofSection(SectionBreakdown.ofTotal(total));
    }
}
