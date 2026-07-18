package io.openprintquote.engine.calculation.digital;

import io.openprintquote.engine.calculation.imposition.CoverImposition;
import io.openprintquote.engine.calculation.paper.PaperPricing;
import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.domain.PrintColor;
import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * 디지털(POD) 견적 — digBook/digPam. 구형 *_dig 함수들. CTP 없음, 부수×장당 단가.
 *
 * <pre>
 *   표지 인쇄 = 부수 × digDanga × (부수==1 ? 1.5 : 1)            (1부 주문할증)
 *   본문 인쇄 = 부수 × ⌈digDanga⌉ × 페이지
 *   종이      = ⌈sadanga/500/julSu × (국전지면 1, 사육이면 0.7)⌉ × 장수
 *               표지 장수=부수, 본문 장수=페이지×부수(단면)|페이지×부수/2(양면)
 *   제본      = max(digital.bind_soft_{버킷} × 부수, bind_soft_base)
 * </pre>
 * digDanga = {@code digital.{c|g}_{규격}_{busuStr}}. busuStr 은 인쇄=⌈부수/10⌉(정수나눗셈), 제본=⌈부수/10.0⌉.
 *
 * <p>검증(골든): digPam_01(A3 1부 양면8도)=종이67+인쇄390=457, digBook_01=표지159+본문9850+제본5000=15,009.
 * <p><b>지원</b>: 컬러(양면) 기준. 흑백(g)·단면 할증은 미반영(현 골든 범위 밖).
 */
public class DigitalCalculator {

    private final PriceCatalog catalog;
    private final CoverImposition coverImposition;

    public DigitalCalculator(PriceCatalog catalog, CoverImposition coverImposition) {
        this.catalog = catalog;
        this.coverImposition = coverImposition;
    }

    /** 견적서 라인 하나(단가·수량·합계) — 각 *Detail() 메서드가 반환, 견적서 항목 분리용. */
    public record DigitalLine(int danga, long qty, String unit, BigDecimal hap) {}

    private static String sizeKey(PaperSize size) {
        return size.name().toLowerCase();
    }

    /** 인쇄용 busuStr — ⌈부수/10⌉ 정수나눗셈(구형 takePrintDanga_dig). 부수1→"30". */
    static String printBusuStr(int busu) {
        int b = busu / 10; // 정수 나눗셈 후 ceil → 그대로
        if (b == 1) return "10";
        if (b < 4) return "30";
        if (b < 11) return "100";
        return "200";
    }

    /** 제본용 버킷 — ⌈부수/10.0⌉ 실수(구형 digital bind). 부수1→"10". */
    static String bindBucket(int busu) {
        int d = (int) Math.ceil(busu / 10.0);
        if (d == 1) return "10";
        if (d < 4) return "30";
        if (d < 11) return "100";
        return "200";
    }

    private int digDanga(PrintColor color, PaperSize size, int busu) {
        String colorYn = color.isGrayscale() ? "g" : "c";
        return catalog.price("digital", colorYn + "_" + sizeKey(size) + "_" + printBusuStr(busu));
    }

    /** 국전지(GUK*)→regular0(×0.7 안 함), 사육(SA*)→regular1(×0.7). (구형 digital paper 의 ×0.7 반대 방향) */
    private static double regularMul(SheetForm form) {
        return switch (form) {
            case GUK_1, GUK_2, GUK_3, GUK_4, GUK_8, GUK_16, GUK_JANG2 -> 1.0;
            default -> 0.7;
        };
    }

    /** 표지 인쇄 = 부수 × digDanga × (부수1 → 1.5). */
    public BigDecimal coverPrint(PaperSize size, PrintColor color, int busu) {
        return coverPrintDetail(size, color, busu).hap();
    }

    public DigitalLine coverPrintDetail(PaperSize size, PrintColor color, int busu) {
        int danga = digDanga(color, size, busu);
        double bonus = (busu == 1) ? catalog.price("digital", "one_busu_order_bonus") / 100.0 : 1.0;
        BigDecimal hap = BigDecimal.valueOf((long) (busu * danga * bonus));
        return new DigitalLine(danga, busu, "부", hap);
    }

    /** 표지 종이 = ⌈sadanga/500/julSu × 0.7?⌉ × 부수. realSize=resolve. */
    public BigDecimal coverPaper(PaperSize size, boolean nalGae, double seneker, int busu,
                                 String paper, String weight) {
        return coverPaperDetail(size, nalGae, seneker, busu, paper, weight).hap();
    }

    public DigitalLine coverPaperDetail(PaperSize size, boolean nalGae, double seneker, int busu,
                                        String paper, String weight) {
        SheetForm form = coverImposition.resolve(size, nalGae, seneker);
        int sadanga = catalog.paperDanga(PaperPricing.paperDangaName(paper), weight.replace("g", ""));
        double da = sadanga / 500.0 / form.julSu() * regularMul(form);
        int dangaTrans = (int) Math.ceil(da);
        BigDecimal hap = BigDecimal.valueOf((long) dangaTrans * busu);
        return new DigitalLine(dangaTrans, busu, "부", hap);
    }

    /** 본문 인쇄 = 부수 × ⌈digDanga⌉ × 페이지. */
    public BigDecimal bodyPrint(PaperSize size, PrintColor color, int busu, int page) {
        return bodyPrintDetail(size, color, busu, page).hap();
    }

    public DigitalLine bodyPrintDetail(PaperSize size, PrintColor color, int busu, int page) {
        int printDanga = digDanga(color, size, busu); // 이미 정수단가
        BigDecimal hap = BigDecimal.valueOf((long) busu * printDanga * page);
        return new DigitalLine(printDanga, (long) busu * page, "매", hap);
    }

    /** 본문 종이 = ⌈sadanga/500/jul × 0.7?⌉ × 장수. 장수=양면이면 page×부수/2. */
    public BigDecimal bodyPaper(PaperSize size, PrintColor color, int busu, int page,
                               String paper, String weight) {
        return bodyPaperDetail(size, color, busu, page, paper, weight).hap();
    }

    public DigitalLine bodyPaperDetail(PaperSize size, PrintColor color, int busu, int page,
                                       String paper, String weight) {
        int jul = bodyJul(size);
        int sadanga = catalog.paperDanga(PaperPricing.paperDangaName(paper), weight.replace("g", ""));
        SheetForm bonRealSize = (size == PaperSize.B5 || size == PaperSize.B4 || size == PaperSize.CROWN)
                ? SheetForm.SA_2 : SheetForm.GUK_1;
        double da = sadanga / 500.0 / jul * regularMul(bonRealSize);
        int dangaTrans = (int) Math.ceil(da);
        boolean danMyeon = (color == PrintColor.DAN_4 || color == PrintColor.DAN_1 || color == PrintColor.DAN_GRACE);
        long paperJang = danMyeon ? (long) page * busu : (long) page * busu / 2;
        BigDecimal hap = BigDecimal.valueOf(dangaTrans * paperJang);
        return new DigitalLine(dangaTrans, paperJang, "매", hap);
    }

    private static int bodyJul(PaperSize size) {
        return switch (size) {
            case A5, B5, CROWN -> 16;
            case A4, B4 -> 8;
            case A3 -> 4;
        };
    }

    /** 디지털 제본 = max(bind_soft_{버킷} × 부수, bind_soft_base). */
    public BigDecimal bind(int busu) {
        return bindDetail(busu).hap();
    }

    public DigitalLine bindDetail(int busu) {
        int danga = catalog.price("digital", "bind_soft_" + bindBucket(busu));
        long cost = (long) danga * busu;
        int base = catalog.price("digital", "bind_soft_base");
        BigDecimal hap = BigDecimal.valueOf(Math.max(cost, base));
        return new DigitalLine(danga, busu, "부", hap);
    }

    /**
     * 디지털 코팅 = danga(digital.coating) × 부수 — 골든 검증 케이스가 없어 다른 디지털
     * 단가(표지 인쇄·제본 등)와 같은 "danga × 부수" 패턴을 그대로 따른 추정 공식이다.
     * 실제 청구액과 다르게 확인되면 이 메서드만 고치면 된다.
     */
    public DigitalLine coatingDetail(int busu) {
        int danga = catalog.price("digital", "coating");
        BigDecimal hap = BigDecimal.valueOf((long) danga * busu);
        return new DigitalLine(danga, busu, "부", hap);
    }

    // ── 디지탈 윤전인쇄 ─────────────────────────────────────────────────────────

    /** 부수 버킷: ≤50 → "50", ≤100 → "100", >100 → "200". */
    static String yunBusuStr(int busu) {
        if (busu <= 50)  return "50";
        if (busu <= 100) return "100";
        return "200";
    }

    /** 윤전 표지 인쇄 = busu × c_cover_{bucket}. */
    public DigitalLine yunCoverPrintDetail(PaperSize size, int busu) {
        int danga = catalog.price("digital_yun", "c_cover_" + yunBusuStr(busu));
        BigDecimal hap = BigDecimal.valueOf((long) danga * busu);
        return new DigitalLine(danga, busu, "부", hap);
    }

    /** 윤전 본문 인쇄 = busu × page × c_{size}_{bucket}. */
    public DigitalLine yunBodyPrintDetail(PaperSize size, int busu, int page) {
        int danga = catalog.price("digital_yun", "c_" + sizeKey(size) + "_" + yunBusuStr(busu));
        BigDecimal hap = BigDecimal.valueOf((long) danga * busu * page);
        return new DigitalLine(danga, (long) busu * page, "매", hap);
    }

    /** 윤전 단인쇄 보너스 = busu × dan_print_bonus. */
    public DigitalLine yunDanBonusDetail(int busu) {
        int danga = catalog.price("digital_yun", "dan_print_bonus");
        BigDecimal hap = BigDecimal.valueOf((long) danga * busu);
        return new DigitalLine(danga, busu, "부", hap);
    }
}
