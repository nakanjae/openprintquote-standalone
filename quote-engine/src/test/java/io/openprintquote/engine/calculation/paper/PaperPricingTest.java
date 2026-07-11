package io.openprintquote.engine.calculation.paper;

import io.openprintquote.engine.domain.SheetForm;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 종이비 순수 로직(연수·여분·할인 인덱스·별칭). DB 불필요. */
class PaperPricingTest {

    @Test
    void 연수는_부수를_500과_절수로_나눈_분수() {
        assertEquals(6.0, PaperPricing.ryunPerDae(3000, SheetForm.GUK_1));   // A 본문
        assertEquals(3.0, PaperPricing.ryunPerDae(3000, SheetForm.SA_2));    // B 본문(절수2)
        assertEquals(0.375, PaperPricing.ryunPerDae(187.5, SheetForm.GUK_1)); // busu/16 분수
    }

    @Test
    void 여분연수_don은_정대수더하기돈땡개수_곱_대당여분_나누기500() {
        // A5 146p: (정대수4 + 돈땡2)×200/500 = 2.40
        assertEquals(2.40, PaperPricing.moreRyunDon(4, 2, 200));
        // A4 100p: (6+1)×200/500 = 2.80
        assertEquals(2.80, PaperPricing.moreRyunDon(6, 1, 200));
        // B5(SA_2) 대당 100매: (8+0)×100/500 = 1.60
        assertEquals(1.60, PaperPricing.moreRyunDon(8, 0, 100));
    }

    @Test
    void 여분연수_nondon은_정대수올림_곱100_나누기500() {
        assertEquals(1.0, PaperPricing.moreRyunNondon(5));   // A5 154p ⌈4.8⌉=5
        assertEquals(1.4, PaperPricing.moreRyunNondon(7));   // A4 100p ⌈6.25⌉=7
    }

    @Test
    void 국전지는_07배_사육은_1배() {
        assertEquals(0.7, PaperPricing.regularMultiplier(SheetForm.GUK_1));
        assertEquals(1.0, PaperPricing.regularMultiplier(SheetForm.SA_2));
    }

    @Test
    void 할인_R인덱스_등급별_캡과_최소() {
        assertEquals(26, PaperPricing.discountRyunIndex("general", 29.77)); // >26 캡
        assertEquals(9,  PaperPricing.discountRyunIndex("general", 8.4));   // ⌈8.4⌉
        assertEquals(5,  PaperPricing.discountRyunIndex("general", 3.0));   // <5 → 5
        assertEquals(16, PaperPricing.discountRyunIndex("premium", 20.0));  // >16 캡
        assertEquals(1,  PaperPricing.discountRyunIndex("special", 30.0));  // 항상 1
    }

    @Test
    void 표지_여분_realSize와_ryun으로_분모결정() {
        // SA_4 양면(else): ryun≤2 → 200/4=50/500=0.1 ; ryun>2 → 200/2=100/500=0.2
        assertEquals(0.1, PaperPricing.coverMore(SheetForm.SA_4, false, 0.25));
        assertEquals(0.2, PaperPricing.coverMore(SheetForm.SA_4, false, 2.5));
        // SA_2 양면: 항상 200/2=0.2
        assertEquals(0.2, PaperPricing.coverMore(SheetForm.SA_2, false, 3.0));
        // SA_8 양면 ryun≤2 → 0.1 (A5 얇은책)
        assertEquals(0.1, PaperPricing.coverMore(SheetForm.SA_8, false, 0.75));
    }

    @Test
    void 종이_등급_분류와_단가별칭() {
        assertEquals("general", PaperPricing.discountClass("백상지"));
        assertEquals("premium", PaperPricing.discountClass("랑데뷰"));
        assertEquals("special", PaperPricing.discountClass("레자크A"));
        assertEquals("백상지", PaperPricing.paperDangaName("모조지"));
        assertEquals("아트",   PaperPricing.paperDangaName("아트지"));
    }
}
