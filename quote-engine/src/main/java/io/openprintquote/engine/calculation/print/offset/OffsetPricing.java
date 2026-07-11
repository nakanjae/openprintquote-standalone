package io.openprintquote.engine.calculation.print.offset;

import io.openprintquote.engine.domain.SheetForm;

/**
 * 옵셋 인쇄 가격 산정 순수 로직 — 도메인 확인 + 골든마스터 검증된 공식.
 *
 * <pre>
 *   인쇄비 = 도수(통) × R(연수) × 통당단가[onesheetprint.{접두}_{R}R]
 *   R(연수) = ⌈ 부수 / (500 × 절수) ⌉
 * </pre>
 *
 * <p>접두(printSize)는 판형 + R 에 따라 collapse 된다(구형 TakePropVal.takePrintDanga 그대로):
 * <ul>
 *   <li>SA_2 / SA_JANG4 / SA_JANG6 → sa2</li>
 *   <li>SA_3 → sa3</li>
 *   <li>SA_4 / SA_8 / SA_16 → R≤2 면 sa4, 아니면 sa2</li>
 *   <li>GUK_1 / GUK_JANG2 → gukjun</li>
 *   <li>GUK_2 → R≤2 면 guk2, 아니면 gukjun</li>
 *   <li>GUK_3 → guk3</li>
 *   <li>GUK_4 / GUK_8 / GUK_16 → R≤2 면 guk4, 아니면 gukjun</li>
 * </ul>
 * 검증: pam(낱장)·표지 단순 케이스 16/12 + 규격/부수/도수 다수 골든 일치.
 */
public final class OffsetPricing {

    private OffsetPricing() {}

    /** R(연수) = ⌈부수 / (500 × 절수)⌉. (정상지 기준. 고급지 GUK_4/8/16 예외는 미반영 — 추후) */
    public static int yeonsu(int busu, int julSu) {
        if (julSu <= 0) throw new IllegalArgumentException("절수는 양수: " + julSu);
        return (int) Math.ceil(busu / (500.0 * julSu));
    }

    /** 통당단가 조회 키(onesheetprint 의 name): {접두}_{R}R. R 은 접두별 상한으로 캡. */
    public static String priceKeyName(SheetForm form, int r) {
        String prefix = prefix(form, r);
        int cap = (prefix.equals("sa3") || prefix.equals("guk3")) ? 10 : 25;
        int idx = Math.min(r, cap);
        return prefix + "_" + idx + "R";
    }

    /** 판형 + R → 통당단가 접두(collapse 규칙). */
    static String prefix(SheetForm form, int r) {
        boolean lowR = (r <= 2);
        return switch (form) {
            case SA_2, SA_JANG4, SA_JANG6 -> "sa2";
            case SA_3 -> "sa3";
            case SA_4, SA_8, SA_16, SA_32 -> lowR ? "sa4" : "sa2";
            case GUK_1, GUK_JANG2 -> "gukjun";
            case GUK_2 -> lowR ? "guk2" : "gukjun";
            case GUK_3 -> "guk3";
            case GUK_4, GUK_8, GUK_16 -> lowR ? "guk4" : "gukjun";
        };
    }
}
