package io.openprintquote.engine.calculation.output;

import io.openprintquote.engine.domain.SheetForm;

/**
 * CTP(판) 출력비 순수 로직 — 구형 {@code takeTotalBonCtpCost_don/_nondon} + {@code takeCtpDanga}.
 *
 * <pre>
 *   판수(통) don   = 도수 × 정대수 + (도수/2) × 돈땡개수   (돈땡 1개당 도수/2, 분모 무관)
 *   판수(통) nondon= 도수 × 출력대수(반단계 반올림)
 *   CTP비 = 판수 × ctp단가[realSize]   (출력옵션이 CTP일 때만; 아니면 0)
 * </pre>
 *
 * <p>ctp 단가 키(라이브 DB category=ctp): 국전=7000(국전지), 사육2=7000, 국2=6000, gukjun_uv=8000.
 * realSize→키 매핑은 구형 takeCtpDanga 그대로(국4/국3/국2/사육장6→국2, 국전/국장2→국전, 사육4/3/2/장4→사육2).
 */
public final class CtpPricing {

    private CtpPricing() {}

    /** 돈땡 경로 판수: 도수×정대수 + (도수/2)×돈땡개수. */
    public static int panDon(int plates, int daeJung, int donCount) {
        return plates * daeJung + (plates / 2) * donCount;
    }

    /** nondon 경로 판수(도수×출력대수). 출력대수가 x.5 가능 → 판수도 비정수 가능. */
    public static double panNondon(int plates, double daeOutput) {
        return plates * daeOutput;
    }

    /**
     * 표지 CTP 출력판형 — 구형 {@code getOutPutSize}. realSize + r → 출력판형.
     * <p>book/cada 는 r=0(bookSize="A4" 가 realSize 상수가 아니라 getRyunPerDae=0) → 항상 ≤2 분기.
     * pam 은 size 가 곧 realSize 상수("국8절(A4)"=GUK_8)라 r=getRyunPerDae(부수,realSize) 실값 → r&gt;2 분기 가능.
     */
    public static SheetForm coverOutputSize(SheetForm realSize, double r) {
        boolean le2 = r <= 2;
        return switch (realSize) {
            case GUK_8, GUK_4 -> le2 ? SheetForm.GUK_4 : SheetForm.GUK_1;
            case GUK_3 -> SheetForm.GUK_3;
            case GUK_2 -> le2 ? SheetForm.GUK_2 : SheetForm.GUK_1;
            case GUK_1, GUK_JANG2 -> SheetForm.GUK_1;
            case SA_2, SA_JANG4, SA_3, SA_4 -> SheetForm.SA_2;
            case SA_JANG6 -> SheetForm.GUK_2;
            default -> SheetForm.SA_2; // SA_8/16/32, GUK_16 → 최종 else
        };
    }

    /** ctp 단가 조회용 name 부분(category=ctp). UV 인쇄는 gukjun_uv. */
    public static String ctpKeyName(SheetForm form, boolean uv) {
        if (uv) return "gukjun_uv";
        return switch (form) {
            case GUK_4, GUK_3, GUK_2, SA_JANG6 -> "국2";
            case GUK_1, GUK_JANG2 -> "국전";
            case SA_4, SA_3, SA_2, SA_JANG4 -> "사육2";
            // 구형 매핑에 없는 판형(GUK_8/16, SA_8/16/32)은 계열 기준 보수적 매핑
            case GUK_8, GUK_16 -> "국전";
            case SA_8, SA_16, SA_32 -> "사육2";
        };
    }
}
