package io.openprintquote.engine;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 신규 견적 엔진의 최상위 계약(병행 운영 대조용).
 *
 * <p>골든마스터 테스트는 <b>구형이 받았던 그대로의 레거시 입력(flat Spec JSON)</b>을 그대로 넘기고,
 * 구형이 낸 총액과 같은 값이 나오는지 검증한다.
 */
public interface EstimateEngine {

    /** 블록별 금액 분해를 반환한다. 구현체가 반드시 제공해야 한다. */
    EstimateBreakdown calculate(Map<String, Object> legacySpec);

    /** 하위 호환: 골든마스터 테스트 등 총액만 필요한 호출자용. */
    default BigDecimal calculateTotal(Map<String, Object> legacySpec) {
        return calculate(legacySpec).allTotal();
    }
}
