package io.openprintquote.engine.calculation.print;

/**
 * 모든 인쇄방식 입력의 공통 상위 타입(개방형).
 *
 * <p>방식마다 필요한 파라미터가 다르므로, 구체 입력(OffsetInput, DigitalInput ...)이
 * 각자 자기 필드를 가진다. 공통으로 보장하는 것은 "나는 어떤 방식인가"({@link #method()}) 뿐이다.
 * 이 값으로 레지스트리가 담당 {@link PrintCalculator}를 찾는다.
 */
public interface PrintInput {
    PrintMethod method();
}
