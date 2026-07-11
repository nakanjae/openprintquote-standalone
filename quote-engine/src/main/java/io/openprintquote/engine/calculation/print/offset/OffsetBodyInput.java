package io.openprintquote.engine.calculation.print.offset;

import io.openprintquote.engine.calculation.imposition.BonImposition;
import io.openprintquote.engine.calculation.print.PrintInput;
import io.openprintquote.engine.calculation.print.PrintMethod;
import io.openprintquote.engine.domain.PrintColor;

/**
 * 본문 옵셋 입력. 인쇄비 = 정대수 + 2벌돈땡 + 4벌돈땡 (각 = 도수×⌈R⌉×통당, R은 부수/½/¼ 기준).
 * 분해(daeJung/돈땡)는 {@link BonImposition} 가 결정해 {@link BonImposition.BonLayout} 으로 넘긴다.
 */
public record OffsetBodyInput(
        BonImposition.BonLayout layout,
        PrintColor color,
        int busu
) implements PrintInput {

    @Override
    public PrintMethod method() {
        return PrintMethod.OFFSET;
    }
}
