package io.openprintquote.engine.domain;

/**
 * 인쇄 도수/색. 구형 BkCon.PRINT_YANG8_NEW / PRINT_DAN4 / PRINT_DAN1 / PRINT_YANG2_NEW 대체.
 *
 * <p>구형의 특이 규칙: 단면1도·양면2도는 일반 단가표가 아니라 고정 기본단가를 쓴다
 * (Cada_PrintDanga 의 OS_DAN1YANG2_BASE 분기). → {@link #usesFlatBasePrice()} 로 표현.
 */
public enum PrintColor {
    YANG_8(8, false),   // 양면 8도(4/4 풀컬러) → 8판(통)
    DAN_4(4, false),    // 단면 4도 → 4판
    DAN_1(1, true),     // 단면 1도 → 1판, 고정 기본단가 대상
    YANG_2(2, true);    // 양면 2도 → 2판, 고정 기본단가 대상

    private final int plates;
    private final boolean flatBase;
    PrintColor(int plates, boolean flatBase) { this.plates = plates; this.flatBase = flatBase; }

    /** 구형 인쇄색 문자열 → enum. "인쇄없음" 은 {@code null}(인쇄 없음). 미지원 도수는 예외. */
    public static PrintColor from(String s) {
        return switch (s) {
            case "양면8도(4/4)" -> YANG_8;
            case "단면4도" -> DAN_4;
            case "단면1도" -> DAN_1;
            case "양면2도(1/1)" -> YANG_2;
            case "인쇄없음", "" -> null;
            default -> throw new IllegalArgumentException("지원하지 않는 인쇄색: " + s);
        };
    }

    /** 도수(통수) = CTP 판 수. 인쇄비 = 도수 × R × 통당단가 에서의 도수. */
    public int plates() { return plates; }

    /** true 면 수량 단가표 대신 고정 기본단가(OS_DAN1YANG2_BASE 류)를 적용. */
    public boolean usesFlatBasePrice() { return flatBase; }
}
