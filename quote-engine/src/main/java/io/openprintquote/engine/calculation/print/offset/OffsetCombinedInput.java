package io.openprintquote.engine.calculation.print.offset;

import io.openprintquote.engine.calculation.print.PrintInput;
import io.openprintquote.engine.calculation.print.PrintMethod;
import io.openprintquote.engine.domain.PrintColor;
import io.openprintquote.engine.domain.PrintPart;

/**
 * 합판 표지 옵셋 입력(A5/B5 등). 표준 {@link OffsetInput} 과 달리 {@link CombinedCoverPlate}
 * 명세로 가격을 산정한다. {@link OffsetCalculator} 가 타입 분기로 처리.
 */
public record OffsetCombinedInput(
        PrintPart part,
        CombinedCoverPlate plate,
        PrintColor color,
        int busu
) implements PrintInput {

    @Override
    public PrintMethod method() {
        return PrintMethod.OFFSET;
    }
}
