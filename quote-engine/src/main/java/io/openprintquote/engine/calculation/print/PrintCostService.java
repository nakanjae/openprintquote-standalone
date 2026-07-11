package io.openprintquote.engine.calculation.print;


import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 인쇄비 계산 진입점 + 레지스트리.
 *
 * <p>Spring 이 {@link PrintCalculator} 구현체를 전부 주입하면, 각자의 {@code supports()}로
 * "방식 → 계산기" 표를 자동 구성한다. 분기문(if/switch) 없이 입력의 method() 로 라우팅.
 * 새 인쇄방식 슬라이스를 추가해도 이 클래스는 수정할 필요가 없다(개방-폐쇄).
 */
public class PrintCostService {

    private final Map<PrintMethod, PrintCalculator> registry;

    public PrintCostService(List<PrintCalculator> calculators) {
        this.registry = calculators.stream()
                .collect(Collectors.toMap(PrintCalculator::supports, Function.identity()));
        // 같은 method 를 두 계산기가 신고하면 toMap 이 즉시 예외 → 설정 실수를 시작 시점에 차단.
    }

    public BigDecimal calculate(PrintInput input) {
        PrintCalculator calc = registry.get(input.method());
        if (calc == null) {
            throw new IllegalArgumentException("지원하지 않는 인쇄방식: " + input.method());
        }
        return calc.calculate(input);
    }
}
