package io.openprintquote.engine.calculation.hardcover;

/**
 * 하드커버 제본유형 — 구형 kindOfHard 문자열 매핑.
 *
 * <p>UI에는 "둥근양장+아지노제본"/"각양장+아지노제본"/"둥근양장+사철제본"/"긱양장+사철제본" 4종이
 * 있지만, 단가는 <b>아지노 vs 사철</b>로만 갈린다(둥근/각양장은 표시용 구분, 단가 무관).
 */
public enum HardBindKind {
    AJINO("아지노"), SACHEOL("사철");

    /** 단가표 조회용 라벨(danga_bind.tsv의 way 컬럼). */
    public final String priceWay;

    HardBindKind(String priceWay) { this.priceWay = priceWay; }

    public static HardBindKind from(String kindOfHard) {
        return switch (kindOfHard) {
            case "둥근양장+아지노제본", "각양장+아지노제본" -> AJINO;
            case "둥근양장+사철제본", "긱양장+사철제본" -> SACHEOL;
            default -> throw new IllegalArgumentException("지원하지 않는 하드커버 제본유형: " + kindOfHard);
        };
    }
}
