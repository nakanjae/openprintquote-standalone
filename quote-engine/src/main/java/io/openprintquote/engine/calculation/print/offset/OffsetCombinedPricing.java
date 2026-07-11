package io.openprintquote.engine.calculation.print.offset;

/** 합판 표지 가격 순수 로직(레거시 역추적, 라이브 검증). */
public final class OffsetCombinedPricing {

    private OffsetCombinedPricing() {}

    /** 곱셈 R(통수) = ⌈부수 / (500 × multNup)⌉. */
    public static int multR(int busu, int multNup) {
        return (int) Math.ceil(busu / (500.0 * multNup));
    }

    /** 단가 인덱스 = min(⌈부수 / (500 × priceNup)⌉, cap). */
    public static int priceIdx(int busu, int priceNup, int cap) {
        return Math.min((int) Math.ceil(busu / (500.0 * priceNup)), cap);
    }
}
