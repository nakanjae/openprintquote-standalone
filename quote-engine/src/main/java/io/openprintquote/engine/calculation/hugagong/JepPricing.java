package io.openprintquote.engine.calculation.hugagong;

import java.util.Map;

/**
 * 접지(jep, 후가공 folding) 순수 로직 — 구형 {@code takeTotalJepCost_don}.
 *
 * <pre>
 *   접지비 = ⌈r⌉ × jepji.{dan}dan_{r2}R     r=getRyunPerDae(부수, 표지realSize)
 *   r2 = min(⌈r⌉, dan>7 ? 33 : 25)          dan = 접지방식(jepVal) → 단수(2~10)
 * </pre>
 */
public final class JepPricing {

    private JepPricing() {}

    /** jepVal(접지 종류) → 단수(dan). 구형 takeTotalJepCost_don 의 매핑 그대로. */
    private static final Map<String, Integer> DAN = Map.ofEntries(
            Map.entry("(4p)2단 접지", 2),
            Map.entry("(6p)3단 접지", 3), Map.entry("(6p)3단 N접지", 3), Map.entry("3단 접기", 3),
            Map.entry("(8p)4단 대문접지", 4), Map.entry("(8p)4단 병풍접지", 4), Map.entry("(8p)십자접지", 4),
            Map.entry("(10p)5단 감아접지", 5), Map.entry("(10p)5단 병풍접지", 5),
            Map.entry("(12p)6단 감아접지", 6), Map.entry("(12p)6단 병풍접지", 6),
            Map.entry("(14p)7단 병풍접지", 7),
            Map.entry("(16p)8단 병풍접지", 8),
            Map.entry("(24p)6단 병풍후 2단", 9), Map.entry("(28p)7단 병풍후 2단", 9), Map.entry("(32p)8단 병풍후 2단", 9),
            Map.entry("(36p)6단 병풍후 3단", 10), Map.entry("(42p)7단 병풍후 3단", 10), Map.entry("(48p)8단 병풍후 3단", 10));

    public static int dan(String jepVal) {
        Integer d = DAN.get(jepVal);
        if (d == null) throw new IllegalArgumentException("지원하지 않는 접지: " + jepVal);
        return d;
    }

    /** jepji 단가 조회용 R 인덱스 = min(⌈r⌉, dan>7 ? 33 : 25). */
    public static int ryunIndex(int dan, int ceilR) {
        int cap = (dan > 7) ? 33 : 25;
        return Math.min(ceilR, cap);
    }

    /** jepji 단가 키 name 부분: {dan}dan_{r2}R. */
    public static String keyName(int dan, int r2) {
        return dan + "dan_" + r2 + "R";
    }
}
