package io.openprintquote.engine.calculation.print;

import io.openprintquote.engine.calculation.print.offset.OffsetCalculator;
import io.openprintquote.engine.calculation.print.offset.OffsetInput;
import io.openprintquote.engine.calculation.print.offset.OffsetPriceTable;
import io.openprintquote.engine.domain.PrintColor;
import io.openprintquote.engine.domain.PrintPart;
import io.openprintquote.engine.domain.SheetForm;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** 레지스트리 라우팅을 DB 없이 검증(순수 단위테스트). 가짜 단가표 주입. */
class PrintCostServiceWiringTest {

    /** 통당 100 고정 가짜 단가표. */
    static class FakePriceTable implements OffsetPriceTable {
        public BigDecimal unitPrice(SheetForm form, int r) { return BigDecimal.valueOf(100); }
        public BigDecimal unitPriceByPrefix(String prefix, int r) { return BigDecimal.valueOf(100); }
        public BigDecimal flatBasePrice() { return BigDecimal.valueOf(50); }
    }

    private final PrintCostService service =
            new PrintCostService(List.of(new OffsetCalculator(new FakePriceTable())));

    @Test
    void OFFSET_입력은_도수x연수x통당으로_계산된다() {
        // GUK_8(절수8), 양면8도(도수8), 500부 → R=⌈500/4000⌉=1 → 8 × 1 × 100 = 800
        var input = new OffsetInput(PrintPart.COVER, SheetForm.GUK_8, PrintColor.YANG_8, 500);
        assertEquals(0, service.calculate(input).compareTo(BigDecimal.valueOf(800)));
    }

    @Test
    void 미지원_인쇄방식은_명확한_예외() {
        PrintInput unknown = () -> PrintMethod.ROTARY;
        var ex = assertThrows(IllegalArgumentException.class, () -> service.calculate(unknown));
        assertTrue(ex.getMessage().contains("지원하지 않는 인쇄방식"));
    }
}
