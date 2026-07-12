package io.openprintquote.engine.domain;

/**
 * 인쇄 도수/색. 구형 BkCon.PRINT_YANG8_NEW / PRINT_DAN4 / PRINT_DAN1 / PRINT_YANG2_NEW 대체.
 *
 * <p>구형의 특이 규칙: 단면1도·양면2도는 일반 단가표가 아니라 고정 기본단가를 쓴다
 * (Cada_PrintDanga 의 OS_DAN1YANG2_BASE 분기). → {@link #usesFlatBasePrice()} 로 표현.
 */
public enum PrintColor {
    YANG_8(8, false, false),      // 양면 8도(4/4 풀컬러) → 8판(통)
    DAN_4(4, false, false),       // 단면 4도 → 4판
    DAN_1(1, true, false),        // 단면 1도 → 1판, 고정 기본단가 대상
    YANG_2(2, true, false),       // 양면 2도 → 2판, 고정 기본단가 대상
    DAN_GRACE(1, true, true),     // 단면 흑백 → 오프셋은 DAN_1과 판수·기본단가 동일, 디지털만 흑백 전용 단가(g_*)
    YANG_GRACE(2, true, true);    // 양면 흑백 → 오프셋은 YANG_2와 동일, 디지털만 흑백 전용 단가

    private final int plates;
    private final boolean flatBase;
    private final boolean grayscale;
    PrintColor(int plates, boolean flatBase, boolean grayscale) {
        this.plates = plates; this.flatBase = flatBase; this.grayscale = grayscale;
    }

    /** 구형 인쇄색 문자열 → enum. "인쇄없음" 은 {@code null}(인쇄 없음). 미지원 도수는 예외. */
    public static PrintColor from(String s) {
        return switch (s) {
            case "양면8도(4/4)" -> YANG_8;
            case "단면4도" -> DAN_4;
            case "단면1도" -> DAN_1;
            case "양면2도(1/1)" -> YANG_2;
            case "단면흑백" -> DAN_GRACE;
            case "양면흑백" -> YANG_GRACE;
            case "인쇄없음", "" -> null;
            default -> throw new IllegalArgumentException("지원하지 않는 인쇄색: " + s);
        };
    }

    /** 도수(통수) = CTP 판 수. 인쇄비 = 도수 × R × 통당단가 에서의 도수. 흑백도 판수 기준은 색도와 동일. */
    public int plates() { return plates; }

    /** true 면 수량 단가표 대신 고정 기본단가(OS_DAN1YANG2_BASE 류)를 적용. */
    public boolean usesFlatBasePrice() { return flatBase; }

    /** true 면 흑백 인쇄 — 디지털(POD) 단가표에서만 컬러와 별도 단가(digital.g_* vs c_*)를 쓴다.
     *  오프셋은 판수가 비용을 결정해 흑백/컬러 구분 없이 동일 단가표를 쓴다. */
    public boolean isGrayscale() { return grayscale; }
}
