package io.openprintquote.engine.calculation.hugagong;

import io.openprintquote.engine.domain.SheetForm;

/**
 * 표지 코팅비 순수 로직 — 구형 {@code takeTotalCoatingCost_don}.
 *
 * <pre>
 *   코팅비 = 코팅매수(jang) × 코팅단가 × 양면배수      (기본비×양면배수 floor)
 *   jang   = (int)(r × julSu × 500)   r=getRyunPerDae(부수, 표지realSize)
 * </pre>
 * 단가 키: {@code hu_sin.{유/무/UV}coating_{판형}} (예 yucoating_sa_4), 기본비 {@code …_{guk|sa}_base},
 * 양면배수 {@code hu_sin.coating_yang_bonus}. 판형·julSu 는 realSize+r 로 결정(코팅 전용 매핑).
 */
public final class CoatingPricing {

    private CoatingPricing() {}

    /** 코팅 종류 파싱 결과. val=yu/mu/uv, yang=양면 여부. */
    public record Kind(String val, boolean yang) {}

    /** 코팅 판형 결과. sizeKey=단가키 접미(guk_4 등), julSu, baseKey=기본비 접미(guk|sa). */
    public record Size(String sizeKey, int julSu, String baseKey) {}

    public static Kind parseKind(String coating) {
        return switch (coating) {
            case "단면유광", "유광코팅" -> new Kind("yu", false);
            case "양면유광" -> new Kind("yu", true);
            case "단면무광", "무광코팅" -> new Kind("mu", false);
            case "양면무광" -> new Kind("mu", true);
            case "단면UV" -> new Kind("uv", false);
            case "양면UV" -> new Kind("uv", true);
            default -> throw new IllegalArgumentException("지원하지 않는 코팅: " + coating);
        };
    }

    /** realSize + r → 코팅 판형/julSu/base. (구형 코팅 size 분기) */
    public static Size size(SheetForm realSize, double r) {
        boolean le2 = r <= 2;
        return switch (realSize) {
            case GUK_4, GUK_8, GUK_16 -> le2 ? new Size("guk_4", 4, "guk") : new Size("guk_1", 1, "guk");
            case GUK_3 -> new Size("guk_3", 3, "guk");
            case GUK_2 -> le2 ? new Size("guk_2", 2, "guk") : new Size("guk_1", 1, "guk");
            case GUK_1, GUK_JANG2 -> new Size("guk_1", 1, "guk");
            case SA_4, SA_8, SA_16, SA_32 -> le2 ? new Size("sa_4", 4, "sa") : new Size("sa_2", 2, "sa");
            case SA_3 -> new Size("sa_3", 3, "sa");
            case SA_2, SA_JANG4 -> new Size("sa_2", 2, "sa");
            case SA_JANG6 -> le2 ? new Size("guk_2", 2, "guk") : new Size("guk_1", 1, "guk"); // 국 장6절
        };
    }

    /** 코팅 매수 = (int)(r × julSu × 500). */
    public static int jang(double r, int julSu) {
        return (int) (r * julSu * 500);
    }

    /** 코팅비 = max(jang×danga×yang, base×yang). */
    public static long cost(int jang, int coatingDanga, int baseDanga, int yangBunus) {
        long c = (long) jang * coatingDanga * yangBunus;
        long base = (long) baseDanga * yangBunus;
        return Math.max(c, base);
    }
}
