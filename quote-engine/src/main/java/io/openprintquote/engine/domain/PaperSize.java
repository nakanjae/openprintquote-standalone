package io.openprintquote.engine.domain;

/**
 * 완성물 규격. (구형 BkCon.PAPER_REG_A5 등 문자열 대체)
 * 구형 코드의 분기 대상: A5, A4, A3, B5, B4 (+ 신규형 A5_NEW, B5_NEW), 하드커버용 CROWN.
 */
public enum PaperSize {
    A5, A4, A3, B5, B4,
    /** 크라운판 — 하드커버 전용 규격. 표지·본문 조판(실제사이즈)은 B5와 동일하게 처리한다.
     *  단가 조회 시에는 {@link #priceLabel()}로 "크라운판" 문자열을 써야 한다(단가표가 별도 행). */
    CROWN;
    // 구형의 A5_NEW/B5_NEW 는 같은 면적이므로 별도 상수로 두지 않고
    // 입력 단계에서 A5/B5 로 정규화한다(중복 분기 제거).

    /** 구형 규격 문자열(A5_NEW/B5_NEW 포함) → enum. */
    public static PaperSize from(String s) {
        return switch (s) {
            case "A5", "A5_NEW", "신A5" -> A5;
            case "A4" -> A4;
            case "A3" -> A3;
            case "B5", "B5_NEW", "신B5" -> B5;
            case "B4" -> B4;
            case "크라운판" -> CROWN;
            default -> throw new IllegalArgumentException("지원하지 않는 규격: " + s);
        };
    }

    /** 단가표 조회용 라벨 — CROWN만 "크라운판"(단가표 행 이름), 나머지는 {@link #name()}과 동일. */
    public String priceLabel() {
        return this == CROWN ? "크라운판" : name();
    }
}
