package io.openprintquote.engine;

import io.openprintquote.engine.calculation.bind.BindCalculator;
import io.openprintquote.engine.calculation.bind.BindKind;
import io.openprintquote.engine.calculation.digital.DigitalCalculator;
import io.openprintquote.engine.calculation.hardcover.HardBindKind;
import io.openprintquote.engine.calculation.hardcover.HardCoverCalculator;
import io.openprintquote.engine.calculation.hardcover.SavaryKind;
import io.openprintquote.engine.calculation.hugagong.CoatingCalculator;
import io.openprintquote.engine.calculation.hugagong.HugagongCalculator;
import io.openprintquote.engine.calculation.hugagong.JepCalculator;
import io.openprintquote.engine.calculation.imposition.BonImposition;
import io.openprintquote.engine.calculation.imposition.CoverImposition;
import io.openprintquote.engine.calculation.output.BonCtpCalculator;
import io.openprintquote.engine.calculation.output.CoverCtpCalculator;
import io.openprintquote.engine.calculation.output.CtpPricing;
import io.openprintquote.engine.calculation.paper.BonPaperCalculator;
import io.openprintquote.engine.calculation.paper.CoverPaperCalculator;
import io.openprintquote.engine.calculation.paper.PaperPricing;
import io.openprintquote.engine.calculation.print.PrintCostService;
import io.openprintquote.engine.calculation.print.offset.OffsetCalculator;
import io.openprintquote.engine.calculation.print.offset.OffsetBodyInput;
import io.openprintquote.engine.calculation.print.offset.OffsetInput;
import io.openprintquote.engine.calculation.print.offset.OffsetPricing;
import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.domain.PrintColor;
import io.openprintquote.engine.domain.PrintPart;
import io.openprintquote.engine.domain.SheetForm;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 신규 견적 엔진(병행 검증용) — 블록별 슬라이스를 조립해 allTotal 을 낸다.
 *
 * <pre>
 *   allTotal = coverTotal + myunTotal + bon1Total + bon2Total + bindTotal + huTotal + addTotal
 * </pre>
 * (nego·합리적이윤·관리비는 allTotal 에 더하지 않는 별도 표시 항목 — 구형 동일.)
 *
 * <p><b>현재 지원 범위</b>: category=book/cada, 무날개·비합판·비A3 표지, 무후가공, 무면지, 본문2 없음,
 * 무선/중철 제본, CTP 출력. 그 외는 {@link UnsupportedOperationException}.
 * (구형 quirk 반영: <b>book 의 bon1Total 은 항상 돈땡(don) 경로</b> 합, <b>cada 는 min(don,nondon)</b>.)
 */
public class EstimateEngineImpl implements EstimateEngine {

    private final CoverImposition coverImposition;
    private final BonImposition bonImposition;
    private final PrintCostService printCost;
    private final OffsetCalculator offsetCalc;
    private final CoverPaperCalculator coverPaper;
    private final BonPaperCalculator bonPaper;
    private final CoverCtpCalculator coverCtp;
    private final BonCtpCalculator bonCtp;
    private final BindCalculator bindCalc;
    private final CoatingCalculator coating;
    private final HugagongCalculator hugagong;
    private final JepCalculator jep;
    private final DigitalCalculator digital;
    private final HardCoverCalculator hardCover;

    public EstimateEngineImpl(CoverImposition coverImposition, BonImposition bonImposition,
                              PrintCostService printCost, OffsetCalculator offsetCalc,
                              CoverPaperCalculator coverPaper,
                              BonPaperCalculator bonPaper, CoverCtpCalculator coverCtp,
                              BonCtpCalculator bonCtp, BindCalculator bindCalc,
                              CoatingCalculator coating, HugagongCalculator hugagong,
                              io.openprintquote.engine.calculation.hugagong.JepCalculator jep,
                              io.openprintquote.engine.calculation.digital.DigitalCalculator digital,
                              HardCoverCalculator hardCover) {
        this.coverImposition = coverImposition;
        this.bonImposition = bonImposition;
        this.printCost = printCost;
        this.offsetCalc = offsetCalc;
        this.coverPaper = coverPaper;
        this.bonPaper = bonPaper;
        this.coverCtp = coverCtp;
        this.bonCtp = bonCtp;
        this.bindCalc = bindCalc;
        this.coating = coating;
        this.hugagong = hugagong;
        this.jep = jep;
        this.digital = digital;
        this.hardCover = hardCover;
    }

    @Override
    public EstimateBreakdown calculate(Map<String, Object> s) {
        String category = str(s, "category");
        if ("pam".equals(category)) {
            return EstimateBreakdown.ofSection(pamSection(s));
        }
        if ("digPam".equals(category) || "digBook".equals(category)) {
            return EstimateBreakdown.ofSection(digitalSection(s, category));
        }
        if ("digRotary".equals(category)) {
            return digRotaryBreakdown(s);
        }
        if (!"book".equals(category) && !"cada".equals(category)) {
            throw new UnsupportedOperationException("현재 book/cada/pam/digital 만 지원: " + category);
        }
        PaperSize size = PaperSize.from(str(s, "size"));
        int busu = intv(s, "busu");
        boolean nalGae = "있음".equals(str(s, "coverNalGae"));
        int bon2Page = intv(s, "bon2Page");
        boolean hasMyunji = str(s, "bookVar").contains("면지");

        boolean ctpYes = "CTP판  출력후 인쇄".equals(str(s, "outPut"));
        boolean uv = false;
        boolean coverCheck = Boolean.TRUE.equals(s.get("coverCheck"));
        boolean cada = "cada".equals(category);

        int bon1Page = intv(s, "bon1Page");
        int bon1Weight = weightInt(str(s, "bon1Weight"));
        int bon2Weight = weightInt(strOr(s, "bon2Weight", "0g"));
        double seneker = coverImposition.seneker(bon1Weight, bon1Page, bon2Weight, bon2Page);
        requireSupported(size, nalGae, seneker);

        String bindValStr = str(s, "bindVal");
        if ("하드커버".equals(bindValStr)) {
            return hardCoverBreakdown(s, size, busu, seneker, ctpYes, coverCheck, cada,
                    bon1Page, bon1Weight, bon2Page, bon2Weight, hasMyunji);
        }

        SectionBreakdown cover = coverSection(size, busu, seneker, ctpYes, uv, nalGae,
                PrintColor.from(str(s, "coverPrintColor")), str(s, "coverPaper"), str(s, "coverWeight"));
        SectionBreakdown bon1 = bodySection(cada, size, busu, bon1Page,
                str(s, "bon1Paper"), str(s, "bon1Weight"), PrintColor.from(str(s, "bon1PrintColor")), ctpYes, uv);

        BindKind bindKind = BindKind.fromOrNull(bindValStr);
        if (bindKind == null) throw new UnsupportedOperationException("제본 미지원: " + bindValStr);
        BindCalculator.BindResult bindResult = bindCalc.softBindResult(bindKind, size, bon1Page, bon2Page,
                busu, coverCheck, bon1Weight, bon2Weight, false, hasMyunji, nalGae);
        List<LineItem> bindItems = new ArrayList<>();
        BigDecimal bindBaseTotal = bindResult.total();
        if (nalGae) {
            // softBindResult()의 total 은 기본 제본비 + 날개공임(있으면)의 합이다(BindCalculator
            // 참고) — 견적서에서는 두 금액을 합쳐서 한 줄로만 보여주고 있었는데, 날개공임이
            // 안 보인다는 지적을 반영해 별도 줄로 분리한다. 날개공임 자체는 이미 독립적으로
            // 계산 가능한 값(하드커버의 "덥개(자켓) 공임"과 동일한 bindCalc.nalGae 재사용)이라
            // 총액에는 영향이 없다(단순 분리 표시).
            long jacketCost = bindCalc.nalGae(size, busu);
            bindBaseTotal = bindBaseTotal.subtract(BigDecimal.valueOf(jacketCost));
            int jacketDanga = bindCalc.nalGaeUnitDanga(size);
            bindItems.add(new LineItem(" - 표지날개 공임", "", busu + "부",
                    BigDecimal.valueOf(jacketDanga), BigDecimal.valueOf(jacketCost), ""));
        }
        bindItems.add(0, new LineItem(
                bindKind.displayName(),
                busu + "부",
                bindResult.daeSu() + "(대)",
                BigDecimal.valueOf(bindResult.unitDanga()),
                bindBaseTotal,
                ""
        ));
        SectionBreakdown bind = new SectionBreakdown(bindItems);

        SectionBreakdown hu;
        try {
            hu = huSection(s, size, busu, seneker);
        } catch (IllegalArgumentException e) {
            throw new UnsupportedOperationException("후가공 미지원: " + e.getMessage(), e);
        }
        SectionBreakdown myun = myunSection(s, size, busu, hasMyunji);
        SectionBreakdown bon2 = SectionBreakdown.ZERO;
        if (bon2Page != 0 && !cada) {
            PrintColor bon2Color = PrintColor.from(str(s, "bon2PrintColor"));
            if (bon2Color == null) throw new UnsupportedOperationException("본문2 인쇄없음 미지원");
            bon2 = bodySection(false, size, busu, bon2Page,
                    str(s, "bon2Paper"), str(s, "bon2Weight"), bon2Color, ctpYes, uv);
        }
        return new EstimateBreakdown(cover, SectionBreakdown.ZERO, bon1, bon2, bind, hu, myun);
    }

    /**
     * 하드커버(양장) 총액. bindVal="하드커버"일 때 {@link #calculate}에서 위임된다.
     *
     * <p>일반 book/cada와 슬롯 대응이 다르다:
     * <ul>
     *   <li>{@code cover} — "덮개표지"(덥개/재킷). {@code hardDupGae}(덮개 유무)="있음"일 때만
     *       계산되며, 전용 {@code dupGaePaper}/{@code dupGaeWeight}/{@code dupGaePrintColor}
     *       필드로 {@link #coverSection}을 호출한다("없음"이면 0, 구형 quirk 그대로). 하드커버에는
     *       일반 표지가 없으므로 {@code coverPaper} 등 일반 표지 필드는 절대 읽지 않는다.</li>
     *   <li>{@code savaryCover} — "인쇄사바리표지". {@code kindOfSavary}="인쇄사바리"일 때만
     *       계산되는 사바리 자체의 표지(용지·CTP·인쇄, {@link #savaryCoverSection}). 사장님 요청으로
     *       제본(bind) 안에 묻히지 않고 표지류로 분리해 cover 바로 다음, 본문보다 앞에 노출한다.</li>
     *   <li>{@code hu} — 덥개 자체의 후가공(코팅/박/형압/부분코팅/에폭시), 전용 {@code dupGae*}
     *       필드로 계산({@link #dupGaeHuSection}). cover와 마찬가지로 덮개 없으면 0.</li>
     *   <li>{@code bind} — 양장 제본공임 + 사바리 공임/재료비 + 덥개(재킷) 공임(날개공임 단가 재사용)만
     *       모은다({@link #hardBindSection}) — 인쇄사바리의 표지·후가공은 여기 포함되지 않는다.</li>
     *   <li>{@code bon1}/{@code bon2}/{@code myun} — 일반 book/cada와 동일하게 계산.</li>
     * </ul>
     */
    private EstimateBreakdown hardCoverBreakdown(Map<String, Object> s, PaperSize size, int busu, double seneker,
                                                 boolean ctpYes, boolean coverCheck, boolean cada,
                                                 int bon1Page, int bon1Weight, int bon2Page, int bon2Weight,
                                                 boolean hasMyunji) {
        boolean hasDupGae = "있음".equals(strOr(s, "hardDupGae", "없음"));
        HardBindKind hardKind = HardBindKind.from(str(s, "kindOfHard"));
        SavaryKind savaryKind = SavaryKind.from(str(s, "kindOfSavary"));

        SectionBreakdown cover = SectionBreakdown.ZERO;
        SectionBreakdown hu = SectionBreakdown.ZERO;
        if (hasDupGae) {
            PrintColor dupGaeColor = PrintColor.from(str(s, "dupGaePrintColor"));
            if (dupGaeColor == null) throw new UnsupportedOperationException("덥개 인쇄없음 미지원");
            cover = coverSection(size, busu, seneker, ctpYes, false, false,
                    dupGaeColor, str(s, "dupGaePaper"), str(s, "dupGaeWeight"));
            hu = dupGaeHuSection(s, size, busu, seneker);
        }
        SectionBreakdown savaryCover = savaryKind == SavaryKind.PRINT
                ? savaryCoverSection(s, size, busu, ctpYes, seneker)
                : SectionBreakdown.ZERO;

        SectionBreakdown bon1 = bodySection(cada, size, busu, bon1Page,
                str(s, "bon1Paper"), str(s, "bon1Weight"), PrintColor.from(str(s, "bon1PrintColor")), ctpYes, false);
        SectionBreakdown bon2 = SectionBreakdown.ZERO;
        if (bon2Page != 0 && !cada) {
            PrintColor bon2Color = PrintColor.from(str(s, "bon2PrintColor"));
            if (bon2Color == null) throw new UnsupportedOperationException("본문2 인쇄없음 미지원");
            bon2 = bodySection(false, size, busu, bon2Page,
                    str(s, "bon2Paper"), str(s, "bon2Weight"), bon2Color, ctpYes, false);
        }
        SectionBreakdown myun = myunSection(s, size, busu, hasMyunji);

        SectionBreakdown bind = hardBindSection(s, size, busu, seneker, coverCheck,
                bon1Page, bon2Page, bon1Weight, bon2Weight, hasMyunji, hasDupGae, hardKind, savaryKind);

        return new EstimateBreakdown(cover, savaryCover, bon1, bon2, bind, hu, myun);
    }

    /** 인쇄사바리 자체 표지(용지·CTP·인쇄) — "인쇄사바리표지" 섹션으로 제본과 분리한다. */
    private SectionBreakdown savaryCoverSection(Map<String, Object> s, PaperSize size, int orginBusu,
                                                boolean ctpYes, double seneker) {
        PrintColor savaryColor = PrintColor.from(str(s, "savaryPrintColor"));
        if (savaryColor == null) throw new UnsupportedOperationException("사바리 인쇄없음 미지원");
        return coverSection(size, orginBusu, seneker, ctpYes, false, false,
                savaryColor, str(s, "savaryPaper"), str(s, "savaryWeight"));
    }

    /** 양장 제본공임 + 사바리 공임/재료비 + (있으면) 덥개공임. 인쇄사바리의 표지·후가공은 별도 섹션. */
    private SectionBreakdown hardBindSection(Map<String, Object> s, PaperSize size, int busu, double seneker,
                                             boolean coverCheck,
                                             int bon1Page, int bon2Page, int bon1Weight, int bon2Weight,
                                             boolean hasMyunji, boolean hasDupGae, HardBindKind hardKind,
                                             SavaryKind savaryKind) {
        int orginBusu = busu;
        int effBusu = Math.max(busu, 500);

        int daeSu = hardCover.daeSu(size, bon1Page, bon2Page, coverCheck, bon1Weight, bon2Weight, false, hasMyunji);
        long bindCost = hardCover.bindCost(daeSu, size, hardKind, effBusu);
        int bindDanga = hardCover.bindUnitDanga(size, hardKind);

        List<LineItem> items = new ArrayList<>();
        items.add(new LineItem(" - 양장 제본공임", effBusu + "부", daeSu + "(대)",
                BigDecimal.valueOf(bindDanga), BigDecimal.valueOf(bindCost),
                orginBusu < 500 ? "제본 기본부수 500부" : ""));

        if (hasDupGae) {
            long jacketCost = bindCalc.nalGae(size, orginBusu);
            int jacketDanga = bindCalc.nalGaeUnitDanga(size);
            items.add(new LineItem(" - 덥개(자켓) 공임", "", orginBusu + "부",
                    BigDecimal.valueOf(jacketDanga), BigDecimal.valueOf(jacketCost), ""));
        }

        items.addAll(savaryItems(s, savaryKind, size, orginBusu, seneker));

        return new SectionBreakdown(items);
    }

    /** 사바리(표지 재질) 공임/재료비 + (인쇄사바리면) 자체 후가공. 표지(용지·CTP·인쇄)는 {@link #savaryCoverSection} 참고. */
    private List<LineItem> savaryItems(Map<String, Object> s, SavaryKind kind, PaperSize size,
                                       int orginBusu, double seneker) {
        List<LineItem> items = new ArrayList<>();
        if (kind == SavaryKind.JI || kind == SavaryKind.CHON) {
            long cost = hardCover.savaryMaterialCost(kind, size, orginBusu);
            int danga = hardCover.savaryUnitDanga(kind, size);
            String label = (kind == SavaryKind.JI) ? "지사바리 공임" : "천사바리 공임";
            items.add(new LineItem(label, "", orginBusu + "부", BigDecimal.valueOf(danga), BigDecimal.valueOf(cost), ""));
            return items;
        }

        // 인쇄사바리: 공임 + 자체 후가공 (표지는 savaryCoverSection으로 분리됨)
        long laborCost = hardCover.savaryPrintLaborCost(size, orginBusu);
        int laborDanga = hardCover.savaryPrintUnitDanga(size);
        items.add(new LineItem("인쇄사바리 공임", "", orginBusu + "부",
                BigDecimal.valueOf(laborDanga), BigDecimal.valueOf(laborCost), ""));

        String saCoatingVal = strOr(s, "saCoating", "없음");
        BigDecimal saCoatingCost = coating.cost(saCoatingVal, size, false, seneker, orginBusu);
        if (saCoatingCost.compareTo(BigDecimal.ZERO) > 0) {
            items.add(new LineItem(saCoatingVal, "", orginBusu + "부",
                    saCoatingCost.divide(BigDecimal.valueOf(orginBusu), 0, RoundingMode.HALF_UP), saCoatingCost, "사바리"));
        }
        if (yes(strOr(s, "savaryBubun", "없음"))) {
            BigDecimal hap = hugagong.bubun(size, seneker, orginBusu);
            items.add(new LineItem("사바리 부분코팅", "", orginBusu + "부",
                    hap.divide(BigDecimal.valueOf(orginBusu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "savaryEpoxy", "없음"))) {
            BigDecimal hap = hugagong.epoxy(size, seneker, orginBusu);
            items.add(new LineItem("사바리 에폭시", "", orginBusu + "부",
                    hap.divide(BigDecimal.valueOf(orginBusu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "savaryPark", "없음"))) {
            double garo = gaRoSeRoCm(s, "savaryParkGaRo"), sero = gaRoSeRoCm(s, "savaryParkSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.park(garo, sero, orginBusu);
            items.add(new LineItem("사바리 박", area + "㎠", orginBusu + "부",
                    hap.divide(BigDecimal.valueOf(orginBusu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "savaryHyung", "없음"))) {
            double garo = gaRoSeRoCm(s, "savaryHyungGaRo"), sero = gaRoSeRoCm(s, "savaryHyungSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.hyungAp(garo, sero, orginBusu);
            items.add(new LineItem("사바리 형압", area + "㎠", orginBusu + "부",
                    hap.divide(BigDecimal.valueOf(orginBusu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        return items;
    }

    /**
     * 덥개(재킷) 자체 후가공 — 코팅/부분코팅/에폭시/박/형압(사바리 인쇄 후가공과 동일 하위집합,
     * 오시·미싱·접지는 표지류 huSection과 달리 미지원). 전용 {@code dupGae*} 필드로만 읽는다.
     */
    private SectionBreakdown dupGaeHuSection(Map<String, Object> s, PaperSize size, int busu, double seneker) {
        List<LineItem> items = new ArrayList<>();
        String coatingVal = strOr(s, "dupGaeCoating", "없음");
        BigDecimal coatingCost = coating.cost(coatingVal, size, false, seneker, busu);
        if (coatingCost.compareTo(BigDecimal.ZERO) > 0) {
            items.add(new LineItem(coatingVal, "", busu + "부",
                    coatingCost.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), coatingCost, "덥개"));
        }
        if (yes(strOr(s, "dupGaeBubun", "없음"))) {
            BigDecimal hap = hugagong.bubun(size, seneker, busu);
            items.add(new LineItem("덥개 부분코팅", "", busu + "부",
                    hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "dupGaeEpoxy", "없음"))) {
            BigDecimal hap = hugagong.epoxy(size, seneker, busu);
            items.add(new LineItem("덥개 에폭시", "", busu + "부",
                    hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "dupGaePark", "없음"))) {
            double garo = gaRoSeRoCm(s, "dupGaeParkGaRo"), sero = gaRoSeRoCm(s, "dupGaeParkSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.park(garo, sero, busu);
            items.add(new LineItem("덥개 박", area + "㎠", busu + "부",
                    hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "dupGaeHyung", "없음"))) {
            double garo = gaRoSeRoCm(s, "dupGaeHyungGaRo"), sero = gaRoSeRoCm(s, "dupGaeHyungSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.hyungAp(garo, sero, busu);
            items.add(new LineItem("덥개 형압", area + "㎠", busu + "부",
                    hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        return new SectionBreakdown(items);
    }

    /** 본문 블록. book=돈땡(don) 고정, cada=min(don,nondon). */
    private SectionBreakdown bodySection(boolean cada, PaperSize size, int busu, int page,
                                         String paper, String weightStr, PrintColor color, boolean ctpYes, boolean uv) {
        if (color == null) throw new UnsupportedOperationException("본문 인쇄없음 미지원");
        SectionBreakdown don = bodyDonSection(size, busu, page, paper, weightStr, color, ctpYes, uv);
        if (!cada) return don;
        SectionBreakdown nondon = bodyNondonSection(size, busu, page, paper, weightStr, color, ctpYes, uv);
        return don.total().compareTo(nondon.total()) <= 0 ? don : nondon;
    }

    /** 면지 섹션 = 면지 종이(인쇄없음) 1행. BOOKSPEC2/3 만, 인쇄 면지는 미지원. */
    private SectionBreakdown myunSection(Map<String, Object> s, PaperSize size, int busu, boolean hasMyunji) {
        if (!hasMyunji) return SectionBreakdown.ZERO;
        String myunColor = strOr(s, "myunPrintColor", "인쇄없음");
        if (!"인쇄없음".equals(myunColor)) throw new UnsupportedOperationException("인쇄 면지 미지원: " + myunColor);
        String paper = str(s, "myunPaper");
        String weight = str(s, "myunWeight");
        BigDecimal total = coverPaper.myunNoPrint(size, busu, paper, weight);
        var form = PaperPricing.myunRealSize(size);
        double just = PaperPricing.ryunPerDae(busu, form);
        double more = PaperPricing.myunMoreNoPrint(form, just);
        double totalRyun = just + more;
        int pct = coverPaper.discountPct(totalRyun, paper);
        return new SectionBreakdown(List.of(paperItem(totalRyun, total, pct, paper + weight)));
    }

    /**
     * pam(낱장) 총액 = 종이 + CTP + 인쇄 + 후가공.
     * 규격=realSize 직결(세네커 무관), 본문/제본/면지 없음.
     */
    private SectionBreakdown pamSection(Map<String, Object> s) {
        SheetForm realSize = SheetForm.fromPamSize(str(s, "size"));
        int busu = intv(s, "busu");
        PrintColor color = PrintColor.from(str(s, "coverPrintColor"));
        if (color == null) throw new UnsupportedOperationException("pam 인쇄없음 미지원");

        boolean ctpYes = "CTP판  출력후 인쇄".equals(str(s, "outPut"));
        BigDecimal print = printCost.calculate(new OffsetInput(PrintPart.COVER, realSize, color, busu));
        BigDecimal paper = coverPaper.byRealSize(realSize, busu, color, str(s, "coverPaper"), str(s, "coverWeight"));
        double just = PaperPricing.ryunPerDae(busu, realSize);
        double more = PaperPricing.coverMore(realSize, PaperPricing.isCoverMoreDanType(color), just);
        double totalRyun = just + more;
        double r = just; // pam: r = just (구형 quirk — more 이전 값)
        BigDecimal ctp = coverCtp.cost(realSize, color.plates(), ctpYes, false, r);
        int pct = coverPaper.discountPct(totalRyun, str(s, "coverPaper"));
        int ryun = Math.max(1, OffsetPricing.yeonsu(busu, realSize.julSu()));
        BigDecimal unitDanga = print.divide(BigDecimal.valueOf((long) color.plates() * ryun), 0, RoundingMode.HALF_UP);

        List<LineItem> items = new ArrayList<>();
        items.add(paperItem(totalRyun, paper, pct, str(s, "coverPaper") + str(s, "coverWeight")));
        if (ctp.compareTo(BigDecimal.ZERO) > 0)
            items.add(ctpItem(color.plates(), ctp, ""));
        items.add(printItemCover(color.plates(), ryun, unitDanga, print));

        // ── 후가공 (pam 지원 전체) ─────────────────────────────────────
        int ceilR = Math.max(1, (int) Math.ceil(PaperPricing.ryunPerDae(busu, realSize)));
        String busuUnit = busu + "부";
        String ryunUnit = ceilR + "R";
        String sizeLabel = realSize.label();
        String ryunBigo = ceilR == 1 ? "기본 1R 적용" : "";

        String coatingVal = strOr(s, "coating", "없음");
        BigDecimal coatingCost = coating.costByRealSize(coatingVal, realSize, busu);
        if (coatingCost.compareTo(BigDecimal.ZERO) > 0)
            items.add(new LineItem(coatingVal, sizeLabel, busuUnit, coatingCost.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), coatingCost, ""));
        if (yes(strOr(s, "bubun", "없음"))) {
            BigDecimal hap = hugagong.bubun(realSize, busu);
            items.add(new LineItem("부분코팅", sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "epoxy", "없음"))) {
            BigDecimal hap = hugagong.epoxy(realSize, busu);
            items.add(new LineItem("에폭시", sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "osi", "없음"))) {
            BigDecimal hap = hugagong.osi(realSize, busu);
            items.add(new LineItem("오시", sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "missing", "없음"))) {
            BigDecimal hap = hugagong.missing(realSize, busu);
            items.add(new LineItem("미싱", sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "park", "없음"))) {
            double garo = gaRoSeRoCm(s, "parkGaRo"), sero = gaRoSeRoCm(s, "parkSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.park(garo, sero, busu);
            items.add(new LineItem("박", area + "㎠", busuUnit, hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "hyungAp", "없음"))) {
            double garo = gaRoSeRoCm(s, "hyungApGaRo"), sero = gaRoSeRoCm(s, "hyungApSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.hyungAp(garo, sero, busu);
            items.add(new LineItem("형압", area + "㎠", busuUnit, hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "jepCheck", "없음"))) {
            BigDecimal hap = jep.costByRealSize(str(s, "jepVal"), realSize, busu);
            items.add(new LineItem(str(s, "jepVal"), sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }

        return new SectionBreakdown(items);
    }

    /**
     * 디지털(digBook/digPam) 총액. CTP 없음. digPam=표지만, digBook=표지+본문+제본.
     */
    /** 디지털(POD) 견적 — digBook/digPam. 표지/본문/제본 각각을 라인아이템으로 분리해 반환한다. */
    private SectionBreakdown digitalSection(Map<String, Object> s, String category) {
        PaperSize size = PaperSize.from(str(s, "size"));
        int busu = intv(s, "busu");
        boolean nalGae = "있음".equals(str(s, "coverNalGae"));
        if (nalGae) throw new UnsupportedOperationException("디지털 날개 미지원");
        // coating 은 catalog에 danga(digital.coating)가 있어 아래에서 계산한다. 나머지 후가공은
        // 오프셋 전용 공식(연/규격 기반)이라 디지털에 대응하는 단가·공식이 없어 여전히 미지원.
        for (String k : List.of("osi", "missing", "epoxy", "bubun", "jepCheck", "park", "hyungAp")) {
            if (yes(strOr(s, k, "없음"))) throw new UnsupportedOperationException("디지털 후가공 미지원: " + k);
        }
        int bon1Page = intv(s, "bon1Page");
        int bon1Weight = weightInt(str(s, "bon1Weight"));
        double seneker = coverImposition.seneker(bon1Weight, bon1Page, 0, intv(s, "bon2Page"));

        PrintColor coverColor = PrintColor.from(str(s, "coverPrintColor"));
        if (coverColor == null) throw new UnsupportedOperationException("디지털 표지 인쇄없음 미지원");

        List<LineItem> items = new ArrayList<>();
        items.add(digitalItem("표지 인쇄", coverColor.plates() + "(도)",
                digital.coverPrintDetail(size, coverColor, busu)));
        items.add(digitalItem("표지 용지", str(s, "coverPaper") + str(s, "coverWeight"),
                digital.coverPaperDetail(size, false, seneker, busu, str(s, "coverPaper"), str(s, "coverWeight"))));

        if (yes(strOr(s, "coating", "없음"))) {
            items.add(digitalItem("코팅", "", digital.coatingDetail(busu)));
        }

        if ("digBook".equals(category)) {
            if (intv(s, "bon2Page") != 0) throw new UnsupportedOperationException("디지털 본문2 미지원");
            if (str(s, "bookVar").contains("면지")) throw new UnsupportedOperationException("디지털 면지 미지원");
            PrintColor bonColor = PrintColor.from(str(s, "bon1PrintColor"));
            if (bonColor == null) throw new UnsupportedOperationException("디지털 본문 인쇄없음 미지원");
            items.add(digitalItem("본문 인쇄", bonColor.plates() + "(도)",
                    digital.bodyPrintDetail(size, bonColor, busu, bon1Page)));
            items.add(digitalItem("본문 용지", str(s, "bon1Paper") + str(s, "bon1Weight"),
                    digital.bodyPaperDetail(size, bonColor, busu, bon1Page, str(s, "bon1Paper"), str(s, "bon1Weight"))));
            items.add(digitalItem("제본", "", digital.bindDetail(busu)));
        }
        return new SectionBreakdown(items);
    }

    /** digRotary — 표지·본문·제본·후가공을 각 섹션으로 분리해 EstimateBreakdown 반환. */
    private EstimateBreakdown digRotaryBreakdown(Map<String, Object> s) {
        PaperSize size = PaperSize.from(str(s, "size"));
        int busu = intv(s, "busu");

        int bon1Page = intv(s, "bon1Page");
        int bon1Weight = weightInt(str(s, "bon1Weight"));
        double seneker = coverImposition.seneker(bon1Weight, bon1Page, 0, 0);

        PrintColor coverColor = PrintColor.from(str(s, "coverPrintColor"));
        if (coverColor == null) throw new UnsupportedOperationException("윤전인쇄 표지 인쇄없음 미지원");
        PrintColor bonColor = PrintColor.from(str(s, "bon1PrintColor"));
        if (bonColor == null) throw new UnsupportedOperationException("윤전인쇄 본문 인쇄없음 미지원");

        List<LineItem> coverItems = new ArrayList<>();
        coverItems.add(digitalItem("표지 인쇄", coverColor.plates() + "(도)",
                digital.yunCoverPrintDetail(size, busu)));
        coverItems.add(digitalItem("표지 용지", str(s, "coverPaper") + str(s, "coverWeight"),
                digital.coverPaperDetail(size, false, seneker, busu,
                        str(s, "coverPaper"), str(s, "coverWeight"))));

        List<LineItem> bonItems = new ArrayList<>();
        bonItems.add(digitalItem("본문 인쇄", bonColor.plates() + "(도)",
                digital.yunBodyPrintDetail(size, busu, bon1Page)));
        bonItems.add(digitalItem("본문 용지", str(s, "bon1Paper") + str(s, "bon1Weight"),
                digital.bodyPaperDetail(size, bonColor, busu, bon1Page,
                        str(s, "bon1Paper"), str(s, "bon1Weight"))));

        List<LineItem> bindItems = new ArrayList<>();
        String bindValStr = strOr(s, "bindVal", "");
        if (!bindValStr.isBlank()) {
            bindItems.add(digitalItem("제본", "", digital.bindDetail(busu)));
        }

        SectionBreakdown hu = digRotaryHuSection(s, size, busu, seneker);

        return new EstimateBreakdown(
                new SectionBreakdown(coverItems),
                SectionBreakdown.ZERO,
                new SectionBreakdown(bonItems),
                SectionBreakdown.ZERO,
                new SectionBreakdown(bindItems),
                hu,
                SectionBreakdown.ZERO);
    }

    /** digRotary 후가공 — 코팅은 디지탈 단가, 나머지(에폭시·부분코팅·박·형압)는 오프셋 단가. */
    private SectionBreakdown digRotaryHuSection(Map<String, Object> s, PaperSize size, int busu, double seneker) {
        List<LineItem> items = new ArrayList<>();
        SheetForm realSize = coverImposition.resolve(size, false, seneker);
        int ceilR = Math.max(1, (int) Math.ceil(PaperPricing.ryunPerDae(busu, realSize)));
        String busuUnit = busu + "부";
        String ryunUnit = ceilR + "R";
        String sizeLabel = realSize.label();
        String ryunBigo = ceilR == 1 ? "기본 1R 적용" : "";

        String coatingVal = strOr(s, "coating", "없음");
        if (!"없음".equals(coatingVal) && !coatingVal.isBlank()) {
            DigitalCalculator.DigitalLine line = digital.coatingDetail(busu);
            items.add(new LineItem(coatingVal, "", line.qty() + line.unit(),
                    BigDecimal.valueOf(line.danga()), line.hap(), ""));
        }
        if (yes(strOr(s, "bubun", "없음"))) {
            BigDecimal hap = hugagong.bubun(size, seneker, busu);
            items.add(new LineItem("부분코팅", sizeLabel, ryunUnit,
                    hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "epoxy", "없음"))) {
            BigDecimal hap = hugagong.epoxy(size, seneker, busu);
            items.add(new LineItem("에폭시", sizeLabel, ryunUnit,
                    hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "park", "없음"))) {
            double garo = gaRoSeRoCm(s, "parkGaRo"), sero = gaRoSeRoCm(s, "parkSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.park(garo, sero, busu);
            items.add(new LineItem("박", area + "㎠", busuUnit,
                    hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "hyungAp", "없음"))) {
            double garo = gaRoSeRoCm(s, "hyungApGaRo"), sero = gaRoSeRoCm(s, "hyungApSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.hyungAp(garo, sero, busu);
            items.add(new LineItem("형압", area + "㎠", busuUnit,
                    hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        return new SectionBreakdown(items);
    }

    private static LineItem digitalItem(String label, String sizeLabel, DigitalCalculator.DigitalLine line) {
        return new LineItem(label, sizeLabel, line.qty() + line.unit(),
                BigDecimal.valueOf(line.danga()), line.hap(), "");
    }

    /**
     * 표지형 블록 = 종이 + CTP + 인쇄 (비합판). 일반 표지와 하드커버의 인쇄사바리(자체 표지)가
     * 이 메서드를 공유한다 — paper/weight/color를 파라미터로 받아 재사용 가능하게 한다.
     */
    private SectionBreakdown coverSection(PaperSize size, int busu, double seneker,
                                          boolean ctpYes, boolean uv, boolean nalGae,
                                          PrintColor color, String paper, String weight) {
        SheetForm realSize = coverImposition.resolve(size, nalGae, seneker);
        BigDecimal print = printCost.calculate(new OffsetInput(PrintPart.COVER, realSize, color, busu));
        BigDecimal paperCost = coverPaper.simple(size, nalGae, seneker, busu, color, paper, weight);
        BigDecimal ctp = coverCtp.cost(realSize, color.plates(), ctpYes, uv, 0);

        double just = PaperPricing.ryunPerDae(busu, realSize);
        double more = PaperPricing.coverMore(realSize, PaperPricing.isCoverMoreDanType(color), just);
        double totalRyun = just + more;
        int pct = coverPaper.discountPct(totalRyun, paper);
        int ryun = Math.max(1, OffsetPricing.yeonsu(busu, realSize.julSu()));
        BigDecimal unitDanga = print.divide(BigDecimal.valueOf((long) color.plates() * ryun), 0, RoundingMode.HALF_UP);

        List<LineItem> items = new ArrayList<>();
        items.add(paperItem(totalRyun, paperCost, pct, paper + weight));
        if (ctp.compareTo(BigDecimal.ZERO) > 0)
            items.add(ctpItem(color.plates(), ctp, ""));
        items.add(printItemCover(color.plates(), ryun, unitDanga, print));
        return new SectionBreakdown(items);
    }

    /** 본문 돈땡(don) 경로 = 종이 + CTP + 인쇄(정대수+돈땡). */
    private SectionBreakdown bodyDonSection(PaperSize size, int busu, int page, String paper, String weightStr,
                                            PrintColor color, boolean ctpYes, boolean uv) {
        var layout = bonImposition.resolveDon(size, page);
        SheetForm form = layout.realSize();
        OffsetBodyInput bodyInput = new OffsetBodyInput(layout, color, busu);
        BigDecimal pp = bonPaper.don(layout, busu, paper, weightStr);
        BigDecimal ctp = bonCtp.don(form, color.plates(), layout, ctpYes, uv);

        double just = layout.daeJung() > 0
                ? layout.daeJung() * PaperPricing.ryunPerDae(busu, form) : 0.0;
        for (int divisor : layout.donDivisors())
            just += PaperPricing.ryunPerDae((double) busu / divisor, form);
        double more = PaperPricing.moreRyunDon(
                layout.daeJung(), layout.donDivisors().size(), PaperPricing.morePaperPerDae(form));
        double totalRyun = just + more;
        int pct = bonPaper.discountPct(totalRyun, paper);
        int ctpPlates = CtpPricing.panDon(color.plates(), layout.daeJung(), layout.donDivisors().size());

        List<LineItem> items = new ArrayList<>();
        items.add(paperItem(totalRyun, pp, pct, paper + weightStr));
        if (ctp.compareTo(BigDecimal.ZERO) > 0)
            items.add(ctpItem(ctpPlates, ctp, "정대수 판"));
        items.addAll(bodyPrintItems(bodyInput));
        return new SectionBreakdown(items);
    }

    /** 본문 nondon 경로 = 종이 + CTP + 인쇄. cada min 비교용. */
    private SectionBreakdown bodyNondonSection(PaperSize size, int busu, int page, String paper, String weightStr,
                                               PrintColor color, boolean ctpYes, boolean uv) {
        var printLayout = bonImposition.resolveNondon(size, page);
        var paperLayout = bonImposition.resolveNondonPaper(size, page);
        SheetForm form = paperLayout.realSize();
        int ceilDae = bonImposition.ceilDae(size, page);
        OffsetBodyInput bodyInput = new OffsetBodyInput(printLayout, color, busu);
        BigDecimal pp = bonPaper.nondon(paperLayout, ceilDae, busu, paper, weightStr);
        double daeOutput = bonImposition.daeOutput(size, page);
        BigDecimal ctp = bonCtp.nondon(bonImposition.realSize(size), color.plates(), daeOutput, ctpYes, uv);

        double just = paperLayout.daeJung() > 0
                ? paperLayout.daeJung() * PaperPricing.ryunPerDae(busu, form) : 0.0;
        for (int divisor : paperLayout.donDivisors())
            just += PaperPricing.ryunPerDae((double) busu / divisor, form);
        double more = PaperPricing.moreRyunNondon(ceilDae);
        double totalRyun = just + more;
        int pct = bonPaper.discountPct(totalRyun, paper);
        int ctpPlates = (int) Math.ceil(CtpPricing.panNondon(color.plates(), daeOutput));

        List<LineItem> items = new ArrayList<>();
        items.add(paperItem(totalRyun, pp, pct, paper + weightStr));
        if (ctp.compareTo(BigDecimal.ZERO) > 0)
            items.add(ctpItem(ctpPlates, ctp, "정대수 판"));
        items.addAll(bodyPrintItems(bodyInput));
        return new SectionBreakdown(items);
    }

    private void requireSupported(PaperSize size, boolean nalGae, double seneker) {
        if (size == PaperSize.A3) throw new UnsupportedOperationException("A3 표지 종이 미확정");
        if (coverImposition.resolveCombined(size, nalGae, seneker) != null) {
            throw new UnsupportedOperationException("합판 표지 미지원(A5/B5 날개·A5 두꺼움): " + size + " 날개=" + nalGae);
        }
    }

    /** 후가공 섹션 — 항목별 LineItem. */
    private SectionBreakdown huSection(Map<String, Object> s, PaperSize size, int busu, double seneker) {
        List<LineItem> items = new ArrayList<>();
        SheetForm realSize = coverImposition.resolve(size, false, seneker);
        int ceilR = Math.max(1, (int) Math.ceil(PaperPricing.ryunPerDae(busu, realSize)));
        String busuUnit = busu + "부";
        String ryunUnit = ceilR + "R";
        String sizeLabel = realSize.label();
        String ryunBigo = ceilR == 1 ? "기본 1R 적용" : "";

        String coatingVal = strOr(s, "coating", "없음");
        BigDecimal coatingCost = coating.cost(coatingVal, size, false, seneker, busu);
        if (coatingCost.compareTo(BigDecimal.ZERO) > 0)
            items.add(new LineItem(coatingVal, sizeLabel, busuUnit, coatingCost.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), coatingCost, ""));
        if (yes(strOr(s, "bubun", "없음"))) {
            BigDecimal hap = hugagong.bubun(size, seneker, busu);
            items.add(new LineItem("부분코팅", sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "epoxy", "없음"))) {
            BigDecimal hap = hugagong.epoxy(size, seneker, busu);
            items.add(new LineItem("에폭시", sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "osi", "없음"))) {
            BigDecimal hap = hugagong.osi(size, seneker, busu);
            items.add(new LineItem("오시", sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "missing", "없음"))) {
            BigDecimal hap = hugagong.missing(size, seneker, busu);
            items.add(new LineItem("미싱", sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        if (yes(strOr(s, "park", "없음"))) {
            double garo = gaRoSeRoCm(s, "parkGaRo"), sero = gaRoSeRoCm(s, "parkSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.park(garo, sero, busu);
            items.add(new LineItem("박", area + "㎠", busuUnit, hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "hyungAp", "없음"))) {
            double garo = gaRoSeRoCm(s, "hyungApGaRo"), sero = gaRoSeRoCm(s, "hyungApSeRo");
            int area = (int) Math.max(garo * sero, 50);
            BigDecimal hap = hugagong.hyungAp(garo, sero, busu);
            items.add(new LineItem("형압", area + "㎠", busuUnit, hap.divide(BigDecimal.valueOf(busu), 0, RoundingMode.HALF_UP), hap, ""));
        }
        if (yes(strOr(s, "jepCheck", "없음"))) {
            BigDecimal hap = jep.cost(str(s, "jepVal"), size, false, seneker, busu);
            items.add(new LineItem(str(s, "jepVal"), sizeLabel, ryunUnit, hap.divide(BigDecimal.valueOf(ceilR), 0, RoundingMode.HALF_UP), hap, ryunBigo));
        }
        return new SectionBreakdown(items);
    }

    // ── LineItem 팩토리 helper ─────────────────────────────────────────

    /** 용지 행: "용지", size=종이명, unit=XR, danga=합계/연수, bigo=할인율. */
    private static LineItem paperItem(double totalRyun, BigDecimal total, int discountPct, String paperName) {
        double displayRyun = Math.floor(totalRyun * 100) / 100.0;
        String unit = displayRyun + "R";
        BigDecimal danga = totalRyun > 0 ? BigDecimal.valueOf(total.doubleValue() / totalRyun) : BigDecimal.ZERO;
        String bigo = "용지할인:" + discountPct + "%적용";
        return new LineItem("용지", paperName, unit, danga, total, bigo);
    }

    /** CTP 행: "CTP", size="", unit=N(판). bigo는 호출자 지정(본문="정대수 판", 표지=""). */
    private static LineItem ctpItem(int plates, BigDecimal total, String bigo) {
        BigDecimal danga = plates > 0
                ? total.divide(BigDecimal.valueOf(plates), 0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return new LineItem("CTP", "", plates + "(판)", danga, total, bigo);
    }

    /** 표지/낱장 인쇄 행: "인쇄", size=N(도), unit=NR, danga=통당단가. */
    private static LineItem printItemCover(int plates, int ryun, BigDecimal unitDanga, BigDecimal hap) {
        return new LineItem("인쇄", plates + "(도)", ryun + "R", unitDanga, hap, "");
    }

    /**
     * 본문 인쇄 행 목록: 정대수 + 돈땡 별 분리. 대수가 1대를 넘으면(2~6대 등) 비고 칸에
     * "6.0대"로 따로 적던 것 대신 규격 칸에 "4도x6(대)"로 합쳐 표기한다 — 인쇄에서 대수를
     * 적을 자리가 비고밖에 없었는데, 규격 칸에 도수와 함께 적는 편이 더 명확하다는 요청 반영.
     */
    private List<LineItem> bodyPrintItems(OffsetBodyInput bodyInput) {
        List<OffsetCalculator.BodyPrintPart> parts = offsetCalc.bodyParts(bodyInput);
        List<LineItem> items = new ArrayList<>();
        for (OffsetCalculator.BodyPrintPart p : parts) {
            String size = p.daeJung() > 1
                    ? p.plates() + "도x" + p.daeJung() + "(대)"
                    : p.plates() + "(도)";
            items.add(new LineItem(p.label(), size, p.ryun() + "R", p.unitDanga(), p.hap(), ""));
        }
        return items;
    }

    private static boolean yes(String v) {
        return !"없음".equals(v) && !v.isEmpty();
    }

    private static double dbl(Map<String, Object> s, String k) {
        Object v = s.get(k);
        if (v == null) return 0;
        if (v instanceof Number n) return n.doubleValue();
        return Double.parseDouble(String.valueOf(v).trim());
    }

    /** 박/형압 가로·세로 — 폼은 mm로 받지만 단가(hu_sin.park_perC/ap_perC)는 cm² 기준이라 여기서 mm→cm 변환. */
    private static double gaRoSeRoCm(Map<String, Object> s, String k) {
        return dbl(s, k) / 10.0;
    }

    // ── flat-Spec 읽기 helper ───────────────────────────────────────────
    private static String str(Map<String, Object> s, String k) {
        Object v = s.get(k);
        if (v == null) throw new IllegalArgumentException("필드 없음: " + k);
        return String.valueOf(v);
    }

    private static String strOr(Map<String, Object> s, String k, String def) {
        Object v = s.get(k);
        return v == null ? def : String.valueOf(v);
    }

    private static int intv(Map<String, Object> s, String k) {
        Object v = s.get(k);
        if (v == null) return 0;
        if (v instanceof Number n) return n.intValue();
        return Integer.parseInt(String.valueOf(v).trim());
    }

    private static int weightInt(String w) {
        return Integer.parseInt(w.replace("g", "").trim());
    }
}
