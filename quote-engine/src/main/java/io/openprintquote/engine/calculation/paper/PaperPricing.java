package io.openprintquote.engine.calculation.paper;

import io.openprintquote.engine.domain.SheetForm;

/**
 * 본문 종이비 순수 로직 — 구형 {@code takeTotalBonPaperCost_don/_nondon} + {@code Cada_PaperMoreAmount}
 * + {@code getRyunPerDae} + {@code takeRate} 재현.
 *
 * <pre>
 *   종이비 = 총연수 × 종이단가 × 할인율 × (국전지면 0.7)
 *   총연수 = 정량연수(just) + 여분연수(more)
 *   정량연수 = 정대수 × R(부수) + Σ 돈땡 R(부수/분모)        R(n) = n/500/절수  (★올림 안 함★)
 *   여분연수 = (정대수 + 돈땡개수) × 대당여분매수 / 500        (don)
 *            = ⌈정대수⌉ × 100 / 500                          (nondon, 대당 100매 고정)
 *   할인율 = (100 − paper_discount[{등급}_{R}R]) / 100
 * </pre>
 *
 * <p>검증(라이브, 본문 백상지 70g): A5 146p 3000부 = 29.775R × 49380 × 0.75 × 0.7 = 771,901.
 */
public final class PaperPricing {

    private PaperPricing() {}

    /** R(연수) per 대 = 부수/500/절수. (★print 와 달리 올림하지 않는 분수 연수; 부수도 분수 가능 busu/16★) */
    public static double ryunPerDae(double amount, SheetForm form) {
        return amount / 500.0 / form.julSu();
    }

    /** 대당 여분 전지매수 — 본문 realSize 기준. GUK_1=200, SA_2=100. (구형 morePaper, 본문은 도수 무관) */
    public static int morePaperPerDae(SheetForm form) {
        return switch (form) {
            case GUK_1 -> 200;
            case SA_2 -> 100;
            // 본문은 GUK_1/SA_2 만. 그 외는 표지 경로(추후) — 보수적 기본값.
            default -> 200;
        };
    }

    /** don 여분연수 = (정대수 + 돈땡개수) × 대당여분 / 500, 소수 2자리 반올림. */
    public static double moreRyunDon(int daeJung, int donCount, int morePaperPerDae) {
        double sheets = (double) (daeJung + donCount) * morePaperPerDae;
        return Math.round(sheets / 500.0 * 100) / 100.0;
    }

    /** nondon 여분연수 = ⌈정대수⌉ × 100 / 500, 소수 2자리 반올림. (구형은 대당 100매 고정) */
    public static double moreRyunNondon(int ceilDae) {
        double sheets = (double) ceilDae * 100;
        return Math.round(sheets / 500.0 * 100) / 100.0;
    }

    /**
     * 표지 여분연수(단일 대) — 구형 {@code getCoverPaperMoreAmount}. 본문과 달리 ryun≤2면 4절(분모↑) 인쇄.
     * @param danType 단면1/양면2/단면2/단면4 류면 150 기준(아니면 200 기준)
     * @param ryun    표지 정매수(getRyunPerDae). ≤2 / &gt;2 로 분모가 갈림.
     */
    public static double coverMore(SheetForm form, boolean danType, double ryun) {
        boolean le2 = ryun <= 2;
        double mp = switch (form) {
            case GUK_8, GUK_16, GUK_4 -> danType ? (le2 ? 150.0 / 4 : 150.0) : (le2 ? 200.0 / 4 : 200.0);
            case GUK_3 -> danType ? 150.0 / 3 : 200.0 / 3;
            case GUK_2 -> danType ? (le2 ? 150.0 / 2 : 150.0) : (le2 ? 200.0 / 2 : 200.0);
            case GUK_1, GUK_JANG2 -> danType ? 150.0 : 200.0;
            case SA_4, SA_8, SA_16, SA_32 -> danType ? (le2 ? 150.0 / 4 : 150.0 / 2) : (le2 ? 200.0 / 4 : 200.0 / 2);
            case SA_3 -> danType ? 150.0 / 3 : 200.0 / 3;
            case SA_2, SA_JANG4 -> danType ? (le2 ? 150.0 / 4 : 150.0) : 200.0 / 2;
            case SA_JANG6 -> 0.0; // 구형 표지 more 스위치에 없음 → 0 (A5 날개=합판 경로라 별도)
        };
        return mp / 500.0;
    }

    /** 면지 realSize — 구형 getRealSizeForMyun. A5→GUK_4, A4→GUK_2, A3→GUK_1, B5→SA_4, B4→SA_2. */
    public static SheetForm myunRealSize(io.openprintquote.engine.domain.PaperSize size) {
        return switch (size) {
            case A5 -> SheetForm.GUK_4;
            case A4 -> SheetForm.GUK_2;
            case A3 -> SheetForm.GUK_1;
            case B5, CROWN -> SheetForm.SA_4;
            case B4 -> SheetForm.SA_2;
        };
    }

    /** 면지 여분(인쇄없음, PRINT_NO) — 구형 getMyunPaperMoreAmount 의 50기준 분기. /500 연수. */
    public static double myunMoreNoPrint(SheetForm form, double ryun) {
        boolean le2 = ryun <= 2;
        double mp = switch (form) {
            case GUK_8, GUK_16, GUK_4 -> le2 ? 50.0 / 4 : 50.0;
            case GUK_3 -> 50.0 / 3;
            case GUK_2 -> le2 ? 50.0 / 2 : 50.0;
            case GUK_1, GUK_JANG2 -> 50.0;
            case SA_4, SA_8, SA_16, SA_32 -> le2 ? 50.0 / 4 : 50.0 / 2;
            case SA_3 -> 50.0 / 3;
            case SA_2, SA_JANG4 -> 50.0 / 2;
            case SA_JANG6 -> 0.0;
        };
        return mp / 500.0;
    }

    /** 표지 more 의 "단면류" 판정(구형 PRINT_DAN1/YANG2_NEW/DAN2/DAN4) — 흑백도 판수가 같은 색상과 동일하게 묶인다. */
    public static boolean isCoverMoreDanType(io.openprintquote.engine.domain.PrintColor color) {
        return switch (color) {
            case DAN_1, YANG_2, DAN_4, DAN_GRACE, YANG_GRACE -> true;
            case YANG_8 -> false;
        };
    }

    /** 국전지 계열(GUK_*)이면 0.7, 사육 계열(SA_*)이면 1.0. (구형 regular==0 → ×0.7) */
    public static double regularMultiplier(SheetForm form) {
        return switch (form) {
            case GUK_1, GUK_2, GUK_3, GUK_4, GUK_8, GUK_16, GUK_JANG2 -> 0.7;
            case SA_2, SA_3, SA_4, SA_8, SA_16, SA_32, SA_JANG4, SA_JANG6 -> 1.0;
        };
    }

    /** 종이 등급 — 할인표 분류. general/premium/special. (구형 takeRate) */
    public static String discountClass(String paper) {
        // 일반지: 아트/스노우/모조/백상지/뉴플러스(미)/매트(내추럴)/중질/코트
        return switch (paper) {
            case "아트", "아트지", "스노우", "모조", "모조지", "미색모조지", "백상지",
                 "뉴플러스", "뉴플러스미색", "매트", "매트지내추럴", "중질지", "코트" -> "general";
            // 고급지(프리미엄): 하이코트/랑데뷰/몽블랑/앙상블/이매진/아르떼
            case "하이코트", "랑데뷰", "몽블랑", "앙상블", "이매진", "아르떼" -> "premium";
            default -> "special";
        };
    }

    /**
     * 할인표 조회용 R 인덱스 — 등급별 캡/최소. (구형 takeRate)
     * general: [5,26], premium: [5,16], special: 1. (ryun&lt;5 → 5; general &amp; ryun&lt;6 → 5)
     */
    public static int discountRyunIndex(String discountClass, double ryun) {
        if (ryun < 5) ryun = 5;
        switch (discountClass) {
            case "general" -> { if (ryun > 26) ryun = 26; if (ryun < 6) ryun = 5; }
            case "premium" -> { if (ryun > 16) ryun = 16; }
            default -> ryun = 1; // special
        }
        return (int) Math.ceil(ryun);
    }

    /** 종이 단가 조회용 이름 별칭 — 입력 paper → danga_paper.name. (구형 takePaperDanga_don 의 표준지 분기) */
    public static String paperDangaName(String paper) {
        return switch (paper) {
            case "모조지" -> "백상지";
            case "미색모조지" -> "모조";
            case "아트지" -> "아트";
            default -> paper; // 백상지/아트/스노우/매트/... 그대로
        };
    }
}
