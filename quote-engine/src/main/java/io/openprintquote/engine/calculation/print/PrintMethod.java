package io.openprintquote.engine.calculation.print;

/**
 * 인쇄방식 식별자. (구형 BkCon 문자열 "GENERAL_PRINT" 등을 대체)
 *
 * <p>이 enum 은 "종류 이름표"일 뿐이다. 방식마다 입력/계산식이 다르므로
 * 실제 입력은 {@link PrintInput} 구현체로, 계산식은 {@link PrintCalculator} 구현체로 나뉜다.
 *
 * <p>새 인쇄방식 추가 = 여기에 상수 1개 + 슬라이스 폴더(Input/Calculator) 1개. 기존 코드 수정 없음.
 */
public enum PrintMethod {
    OFFSET,   // 옵셋 (구형: GENERAL_PRINT, PrintDanga_OS)
    UV,       // UV/특수잉크 (구형: PrintDanga_UV)
    DIGITAL,  // 디지털
    MASTER,   // 마스터
    SILK,     // 실크/비닐
    ROTARY    // 윤전(고속)
    // ... 확장
}
