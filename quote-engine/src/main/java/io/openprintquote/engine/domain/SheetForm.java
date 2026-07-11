package io.openprintquote.engine.domain;

/**
 * 판형(인쇄 realSize). 구형 BkCon.PAPER_GUK_* / PAPER_SA_* 대체.
 *
 * <p>각 판형은 <b>절수(julSu)</b> = 한 전지에 앉히는 판수(N-up)를 가진다.
 * R(연수) = ⌈부수 / (500 × 절수)⌉, 통당단가 키는 판형+R 로 결정(OffsetPricing).
 * GUK = 국전지 계열, SA = 사육전지 계열, JANG = 장(長)절.
 */
public enum SheetForm {
    GUK_1(1), GUK_2(2), GUK_3(3), GUK_4(4), GUK_8(8), GUK_16(16), GUK_JANG2(2),
    SA_2(2), SA_3(3), SA_4(4), SA_8(8), SA_16(16), SA_32(32), SA_JANG4(4), SA_JANG6(6);

    private final int julSu;
    SheetForm(int julSu) { this.julSu = julSu; }

    /** 절수 = N-up = R 계산의 분모. */
    public int julSu() { return julSu; }

    /** 견적서 표시용 한국어 판형 이름. */
    public String label() {
        return switch (this) {
            case GUK_1    -> "국전지";
            case GUK_2    -> "국2절";
            case GUK_3    -> "국3절";
            case GUK_4    -> "국4절";
            case GUK_8    -> "국8절";
            case GUK_16   -> "국16절";
            case GUK_JANG2 -> "장국2절";
            case SA_2     -> "사육2절";
            case SA_3     -> "사육3절";
            case SA_4     -> "사육4절";
            case SA_8     -> "사육8절";
            case SA_16    -> "사육16절";
            case SA_32    -> "사육32절";
            case SA_JANG4 -> "사육장4절";
            case SA_JANG6 -> "사육장6절";
        };
    }

    /**
     * pam(낱장) size 문자열 → 판형. pam 은 규격=realSize 직결(구형 BkCon.PAPER_GUK_8="국8절(A4)" 등).
     * 미모델 판형(GUK_32/SA_32/SA_1 등)은 예외.
     */
    public static SheetForm fromPamSize(String size) {
        return switch (size) {
            case "국전지(A1)" -> GUK_1;
            case "국2절(A2)" -> GUK_2;
            case "국3절" -> GUK_3;
            case "국4절(A3)" -> GUK_4;
            case "국8절(A4)" -> GUK_8;
            case "국16절(A5)" -> GUK_16;
            case "장국2절" -> GUK_JANG2;
            case "4*6 2절(B2)" -> SA_2;
            case "4*6 3절" -> SA_3;
            case "4*6 4절(B3)" -> SA_4;
            case "4*6 8절(B4)" -> SA_8;
            case "4*6 16절(B5)" -> SA_16;
            case "4*6 장4절" -> SA_JANG4;
            case "4*6 장6절" -> SA_JANG6;
            default -> throw new IllegalArgumentException("지원하지 않는 pam 규격: " + size);
        };
    }
}
