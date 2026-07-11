package io.openprintquote.engine.calculation.print.offset;

import io.openprintquote.engine.domain.SheetForm;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** R(연수) 공식 + 통당단가 키 collapse 순수 로직 검증. */
class OffsetPricingTest {

    @Test
    void 연수는_부수를_500과_절수곱으로_나눈_올림() {
        assertEquals(1, OffsetPricing.yeonsu(500, 8));    // A4(국8절)
        assertEquals(2, OffsetPricing.yeonsu(5000, 8));
        assertEquals(3, OffsetPricing.yeonsu(10000, 8));
        assertEquals(2, OffsetPricing.yeonsu(2000, 2));   // 국2절
        assertEquals(5, OffsetPricing.yeonsu(5000, 2));
    }

    @Test
    void 통당키_collapse_규칙() {
        // GUK_8: R≤2 → guk4, R≥3 → gukjun  (pam A4 검증 케이스)
        assertEquals("guk4_1R",   OffsetPricing.priceKeyName(SheetForm.GUK_8, 1));
        assertEquals("guk4_2R",   OffsetPricing.priceKeyName(SheetForm.GUK_8, 2));
        assertEquals("gukjun_3R", OffsetPricing.priceKeyName(SheetForm.GUK_8, 3));
        // GUK_2: R≤2 → guk2, else gukjun
        assertEquals("guk2_2R",   OffsetPricing.priceKeyName(SheetForm.GUK_2, 2));
        assertEquals("gukjun_5R", OffsetPricing.priceKeyName(SheetForm.GUK_2, 5));
        // SA_4: R≤2 → sa4, else sa2
        assertEquals("sa4_2R",    OffsetPricing.priceKeyName(SheetForm.SA_4, 2));
        assertEquals("sa2_3R",    OffsetPricing.priceKeyName(SheetForm.SA_4, 3));
        // SA_3 / GUK_3 캡 10
        assertEquals("sa3_10R",   OffsetPricing.priceKeyName(SheetForm.SA_3, 15));
        // gukjun 캡 25
        assertEquals("gukjun_25R", OffsetPricing.priceKeyName(SheetForm.GUK_1, 30));
    }
}
