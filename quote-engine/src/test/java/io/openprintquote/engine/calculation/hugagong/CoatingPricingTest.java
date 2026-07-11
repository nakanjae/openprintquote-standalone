package io.openprintquote.engine.calculation.hugagong;

import io.openprintquote.engine.domain.SheetForm;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 코팅 순수 로직(종류 파싱·판형·매수·기본비 floor). */
class CoatingPricingTest {

    @Test
    void 코팅종류_파싱() {
        assertEquals(new CoatingPricing.Kind("yu", false), CoatingPricing.parseKind("단면유광"));
        assertEquals(new CoatingPricing.Kind("yu", true), CoatingPricing.parseKind("양면유광"));
        assertEquals(new CoatingPricing.Kind("mu", true), CoatingPricing.parseKind("양면무광"));
        assertEquals(new CoatingPricing.Kind("uv", false), CoatingPricing.parseKind("단면UV"));
    }

    @Test
    void 판형_julSu_r로결정() {
        assertEquals(new CoatingPricing.Size("sa_4", 4, "sa"), CoatingPricing.size(SheetForm.SA_4, 0.25));
        assertEquals(new CoatingPricing.Size("sa_2", 2, "sa"), CoatingPricing.size(SheetForm.SA_4, 2.5)); // r>2
        assertEquals(new CoatingPricing.Size("sa_2", 2, "sa"), CoatingPricing.size(SheetForm.SA_2, 3.0));
        assertEquals(new CoatingPricing.Size("guk_4", 4, "guk"), CoatingPricing.size(SheetForm.GUK_4, 1.0));
    }

    @Test
    void 매수_jang() {
        assertEquals(500, CoatingPricing.jang(0.25, 4));   // 부수 500
        assertEquals(2500, CoatingPricing.jang(2.5, 2));   // 부수 5000 r>2
    }

    @Test
    void 코팅비_기본비_floor() {
        // 단면유광 500부 SA_4: 500×35×1=17,500 < 기본비 35,000 → 35,000
        assertEquals(35000, CoatingPricing.cost(500, 35, 35000, 1));
        // 양면유광 500부: 500×35×2=35,000 < 35,000×2 → 70,000
        assertEquals(70000, CoatingPricing.cost(500, 35, 35000, 2));
        // 단면유광 5000부: 2500×70×1=175,000 > 35,000 → 175,000
        assertEquals(175000, CoatingPricing.cost(2500, 70, 35000, 1));
    }
}
