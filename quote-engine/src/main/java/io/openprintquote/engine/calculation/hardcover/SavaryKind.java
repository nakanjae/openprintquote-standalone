package io.openprintquote.engine.calculation.hardcover;

/**
 * 하드커버 사바리(표지 재질)유형 — 구형 kindOfSavary 문자열 매핑.
 *
 * <p>가죽사바리(가죽크로스)는 원본 시스템에서도 단가가 미완성으로 남아있던 항목이라
 * 여기서는 지원하지 않는다 — {@link #from}이 예외를 던진다.
 */
public enum SavaryKind {
    /** 지사바리(지크로스) — 규격별 단가표 조회만으로 계산. */
    JI,
    /** 천사바리(천크로스) — 규격별 단가표 조회만으로 계산. */
    CHON,
    /** 인쇄사바리 — 규격별 공임 + 별도 표지(종이·인쇄·CTP) + 후가공까지 포함하는 가장 복잡한 경로. */
    PRINT;

    public static SavaryKind from(String kindOfSavary) {
        return switch (kindOfSavary) {
            case "지사바리" -> JI;
            case "천사바리" -> CHON;
            case "인쇄사바리" -> PRINT;
            default -> throw new UnsupportedOperationException("지원하지 않는 사바리유형: " + kindOfSavary);
        };
    }
}
