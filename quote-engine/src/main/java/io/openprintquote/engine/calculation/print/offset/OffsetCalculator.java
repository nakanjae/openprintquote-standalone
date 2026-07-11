package io.openprintquote.engine.calculation.print.offset;

import io.openprintquote.engine.calculation.print.PrintCalculator;
import io.openprintquote.engine.calculation.print.PrintInput;
import io.openprintquote.engine.calculation.print.PrintMethod;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 옵셋 인쇄비 계산 전략. 두 경로 지원:
 * <ul>
 *   <li>표준({@link OffsetInput}): 도수 × R × 통당(realSize collapse). R=⌈부수/(500×절수)⌉.</li>
 *   <li>합판({@link OffsetCombinedInput}): 도수 × multR × 통당[prefix_priceIdx] (이중 분모, 레거시 재현).</li>
 * </ul>
 */
public class OffsetCalculator implements PrintCalculator {

    private final OffsetPriceTable priceTable;

    public OffsetCalculator(OffsetPriceTable priceTable) {
        this.priceTable = priceTable;
    }

    @Override
    public PrintMethod supports() {
        return PrintMethod.OFFSET;
    }

    @Override
    public BigDecimal calculate(PrintInput input) {
        if (input instanceof OffsetCombinedInput c) {
            return combined(c);
        }
        if (input instanceof OffsetBodyInput b) {
            return body(b);
        }
        OffsetInput in = (OffsetInput) input;
        int plates = in.color().plates();
        int r = OffsetPricing.yeonsu(in.busu(), in.realSize().julSu());
        BigDecimal unit = priceTable.unitPrice(in.realSize(), r);
        return unit.multiply(BigDecimal.valueOf((long) plates * r));
    }

    /** 본문 = 정대수 + 2벌돈땡(½런) + 4벌돈땡(¼런). 각 성분 = 도수 × ⌈R⌉ × 통당. */
    private BigDecimal body(OffsetBodyInput b) {
        var L = b.layout();
        int js = L.realSize().julSu();
        int plates = b.color().plates();
        int busu = Math.max(b.busu(), 4); // 구형: bookAccount<4 → 4
        BigDecimal total = BigDecimal.ZERO;
        if (L.daeJung() > 0) {
            int r = Math.max(1, OffsetPricing.yeonsu(busu, js));
            total = total.add(priceTable.unitPrice(L.realSize(), r)
                    .multiply(BigDecimal.valueOf((long) L.daeJung() * plates * r)));
        }
        for (int divisor : L.donDivisors()) { // 1/2(2), 1/4(4), 1/8(8), 1/16(16) 돈땡
            int r = Math.max(1, OffsetPricing.yeonsu(busu / divisor, js));
            total = total.add(priceTable.unitPrice(L.realSize(), r)
                    .multiply(BigDecimal.valueOf((long) plates * r)));
        }
        return total;
    }

    /** 본문 인쇄 분해 결과 — 정대수 + 각 돈땡 별 행. 견적서 est 표시용. */
    public record BodyPrintPart(String label, int plates, int ryun, BigDecimal unitDanga, BigDecimal hap, int daeJung) {}

    /** 본문 인쇄비를 정대수·돈땡 별로 분해한다. */
    public List<BodyPrintPart> bodyParts(OffsetBodyInput b) {
        var L = b.layout();
        int js = L.realSize().julSu();
        int plates = b.color().plates();
        int busu = Math.max(b.busu(), 4);
        List<BodyPrintPart> parts = new ArrayList<>();
        if (L.daeJung() > 0) {
            int r = Math.max(1, OffsetPricing.yeonsu(busu, js));
            BigDecimal unit = priceTable.unitPrice(L.realSize(), r);
            BigDecimal hap = unit.multiply(BigDecimal.valueOf((long) L.daeJung() * plates * r));
            parts.add(new BodyPrintPart("인쇄", plates, r, unit, hap, L.daeJung()));
        }
        for (int divisor : L.donDivisors()) {
            int r = Math.max(1, OffsetPricing.yeonsu(busu / divisor, js));
            BigDecimal unit = priceTable.unitPrice(L.realSize(), r);
            BigDecimal hap = unit.multiply(BigDecimal.valueOf((long) plates * r));
            String label = switch (divisor) {
                case 2 -> "인쇄(1/2)";
                case 4 -> "인쇄(1/4)";
                case 8 -> "인쇄(1/8)";
                default -> "인쇄(1/16)";
            };
            parts.add(new BodyPrintPart(label, plates, r, unit, hap, 0));
        }
        return parts;
    }

    private BigDecimal combined(OffsetCombinedInput c) {
        CombinedCoverPlate p = c.plate();
        int plates = c.color().plates();
        int multR = OffsetCombinedPricing.multR(c.busu(), p.multNup());
        int idx = OffsetCombinedPricing.priceIdx(c.busu(), p.priceNup(), p.cap());
        BigDecimal unit = priceTable.unitPriceByPrefix(p.pricePrefix(), idx);
        return unit.multiply(BigDecimal.valueOf((long) plates * multR));
    }
}
