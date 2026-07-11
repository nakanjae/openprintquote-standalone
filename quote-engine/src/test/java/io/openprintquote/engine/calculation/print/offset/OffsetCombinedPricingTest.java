package io.openprintquote.engine.calculation.print.offset;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 합판 표지 순수 로직(이중 분모 + 캡) 검증. */
class OffsetCombinedPricingTest {

    @Test
    void 곱셈R은_multNup_분모() {
        // A5 무날개 multNup=8 → ⌈부수/4000⌉
        assertEquals(1, OffsetCombinedPricing.multR(4000, 8));
        assertEquals(2, OffsetCombinedPricing.multR(5000, 8));
        assertEquals(5, OffsetCombinedPricing.multR(20000, 8));
        // B5 날개 multNup=2 → ⌈부수/1000⌉
        assertEquals(5, OffsetCombinedPricing.multR(5000, 2));
        assertEquals(20, OffsetCombinedPricing.multR(20000, 2));
    }

    @Test
    void 단가인덱스는_priceNup_분모_캡적용() {
        // priceNup=4 → ⌈부수/2000⌉
        assertEquals(3, OffsetCombinedPricing.priceIdx(5000, 4, 25));
        assertEquals(10, OffsetCombinedPricing.priceIdx(20000, 4, 25));
        // 캡 8 (B5 날개)
        assertEquals(8, OffsetCombinedPricing.priceIdx(20000, 4, 8));
        assertEquals(7, OffsetCombinedPricing.priceIdx(14000, 4, 8));
    }
}
