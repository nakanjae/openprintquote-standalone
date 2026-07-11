package io.openprintquote.engine.calculation.print;

import java.math.BigDecimal;

/**
 * 인쇄방식별 인쇄비 계산 전략(개방형).
 *
 * <p>각 구현체는 {@link #supports()}로 "내 담당 방식"을 신고한다.
 * 레지스트리({@link PrintCostService})가 이 신고값으로 자동 라우팅한다.
 */
public interface PrintCalculator {

    /** 이 계산기가 담당하는 인쇄방식. 레지스트리의 키가 된다. */
    PrintMethod supports();

    /**
     * 인쇄비 계산.
     * @param input 자기 방식의 입력 (구현체에서 자기 타입으로 캐스팅해 사용)
     * @return 인쇄비 (돈 계산이므로 BigDecimal — 구형의 double 오차 제거)
     */
    BigDecimal calculate(PrintInput input);
}
