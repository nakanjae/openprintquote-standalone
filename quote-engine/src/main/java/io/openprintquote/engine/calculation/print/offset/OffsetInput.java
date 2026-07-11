package io.openprintquote.engine.calculation.print.offset;

import io.openprintquote.engine.calculation.print.PrintInput;
import io.openprintquote.engine.calculation.print.PrintMethod;
import io.openprintquote.engine.domain.PrintColor;
import io.openprintquote.engine.domain.PrintPart;
import io.openprintquote.engine.domain.SheetForm;

/**
 * 옵셋 인쇄 입력 — 옵셋 계산에 필요한 것만.
 *
 * <p>인쇄비 = 도수(color.plates) × R(연수) × 통당단가(realSize, R).
 * R = ⌈busu / (500 × realSize.julSu)⌉. realSize(판형)는 부위별 판걸이 규칙으로 결정:
 * 낱장(pam)은 규격 절수(A4=GUK_8), 표지는 {@code CoverImposition.resolve(...)}.
 *
 * @param part     인쇄 부위(표지/면지/본문) — 표기·추적용
 * @param realSize 판형(절수 포함) — R 분모 + 통당단가 키
 * @param color    인쇄 도수/색 — 도수(통) 산출
 * @param busu     부수 — R(연수) 계산용
 */
public record OffsetInput(
        PrintPart part,
        SheetForm realSize,
        PrintColor color,
        int busu
) implements PrintInput {

    @Override
    public PrintMethod method() {
        return PrintMethod.OFFSET;
    }
}
