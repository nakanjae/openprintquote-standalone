package io.openprintquote.engine.calculation.output;

import io.openprintquote.engine.domain.SheetForm;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** CTP 판수/키 순수 로직. */
class CtpPricingTest {

    @Test
    void don_판수_정대수에_도수_돈땡당_도수절반() {
        assertEquals(32, CtpPricing.panDon(8, 4, 0));  // A5 md0
        assertEquals(40, CtpPricing.panDon(8, 4, 2));  // 32 + 4+4
        assertEquals(84, CtpPricing.panDon(8, 10, 1)); // 80 + 4
        assertEquals(26, CtpPricing.panDon(4, 6, 1));  // 도수4: 24 + 2
    }

    @Test
    void nondon_판수_도수곱_출력대수() {
        assertEquals(36.0, CtpPricing.panNondon(8, 4.5)); // 144p 4.5대
        assertEquals(40.0, CtpPricing.panNondon(8, 5.0)); // 154p 5대
    }

    @Test
    void 표지_출력판형_매핑() {
        // getOutPutSize: SA_4→SA_2(사육2), GUK_4→GUK_4(국2), GUK_1→GUK_1(국전), SA_8→SA_2
        assertEquals(SheetForm.SA_2, CtpPricing.coverOutputSize(SheetForm.SA_4, 0));
        assertEquals(SheetForm.GUK_4, CtpPricing.coverOutputSize(SheetForm.GUK_4, 0));
        assertEquals(SheetForm.GUK_1, CtpPricing.coverOutputSize(SheetForm.GUK_1, 0));
        assertEquals(SheetForm.SA_2, CtpPricing.coverOutputSize(SheetForm.SA_8, 0));
        // 결합: SA_4 → 사육2(7000 키), GUK_4 → 국2(6000 키)
        assertEquals("사육2", CtpPricing.ctpKeyName(CtpPricing.coverOutputSize(SheetForm.SA_4, 0), false));
        assertEquals("국2", CtpPricing.ctpKeyName(CtpPricing.coverOutputSize(SheetForm.GUK_4, 0), false));
        // pam r>2: GUK_8 → GUK_1(국전 7000) — pam_b10000 케이스
        assertEquals(SheetForm.GUK_1, CtpPricing.coverOutputSize(SheetForm.GUK_8, 2.5));
        assertEquals(SheetForm.GUK_4, CtpPricing.coverOutputSize(SheetForm.GUK_8, 0.125)); // 저부수 → 국2
    }

    @Test
    void ctp키_realSize_매핑() {
        assertEquals("국전", CtpPricing.ctpKeyName(SheetForm.GUK_1, false));
        assertEquals("사육2", CtpPricing.ctpKeyName(SheetForm.SA_2, false));
        assertEquals("국2", CtpPricing.ctpKeyName(SheetForm.GUK_2, false));
        assertEquals("gukjun_uv", CtpPricing.ctpKeyName(SheetForm.GUK_1, true));
    }
}
