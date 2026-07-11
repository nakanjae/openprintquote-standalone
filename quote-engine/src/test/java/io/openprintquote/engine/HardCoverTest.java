package io.openprintquote.engine;

import io.openprintquote.engine.golden.TsvPriceCatalog;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 하드커버(양장) 견적 — 실제 프라이빗 단가(TsvPriceCatalog)로 손으로 검산한 값과 대조한다.
 * (레거시 시스템에 완성된 하드커버 계산이 없어 골든 마스터가 없다 — 대신 원본 공식을
 * 그대로 재현했는지 대수·단가·기본비 각 단계를 손 계산으로 검증한다.)
 *
 * <p>프라이빗 픽스처(danga_bind.tsv) 없으면 스킵 — 실단가라 공개 저장소에는 없음.
 */
class HardCoverTest {

    static EstimateEngine engine;

    @BeforeAll
    static void requirePrivateFixtures() {
        org.junit.jupiter.api.Assumptions.assumeTrue(TsvPriceCatalog.available(),
                "프라이빗 픽스처(실단가 TSV) 없음 — 스킵 (docs/PRIVATE_FIXTURES.md)");
        engine = EngineFactory.create(new TsvPriceCatalog());
    }

    /**
     * A4 100p 500부, 지사바리+아지노, 덥개 없음.
     *
     * <p>손 계산:
     * <ul>
     *   <li>대수 = 14 (A4/100p/70g uncheck — book_01 골든과 동일 조건이라 daeSu 동일)</li>
     *   <li>양장 제본공임 = 14대 × 95원(하드커버(접지).A4.아지노) × 500부 = 665,000원 (기본비 250,000 미만 아님)</li>
     *   <li>지사바리 = 550원(사바리_지.A4) × 500부(원부수) = 275,000원 (기본비 250,000 미만 아님)</li>
     *   <li>본문(bon1) = book_01 골든과 완전히 동일한 입력(A4/100p/백상지70g/단면4도/500부)
     *       → 628,257.84원 (golden book_01.output.json과 대조 가능)</li>
     *   <li>표지(cover)/후가공(hu) = 0 (hardDupGae=없음)</li>
     * </ul>
     * allTotal = 665,000 + 275,000 + 628,257.84 = 1,568,257.84원
     */
    @Test
    void 지사바리_아지노_덥개없음() {
        Map<String, Object> s = baseSpec();
        s.put("hardDupGae", "없음");
        s.put("kindOfHard", "둥근양장+아지노제본");
        s.put("kindOfSavary", "지사바리");

        EstimateBreakdown bd = engine.calculate(s);

        assertThat(bd.coverTotal()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(bd.huTotal()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(bd.bon1Total().setScale(2, RoundingMode.HALF_UP))
                .isEqualByComparingTo(new BigDecimal("628257.84"));
        assertThat(bd.bindTotal()).isEqualByComparingTo(new BigDecimal("940000")); // 665,000 + 275,000

        BigDecimal expectedTotal = new BigDecimal("1568257.84");
        assertThat(bd.allTotal().setScale(2, RoundingMode.HALF_UP)).isEqualByComparingTo(expectedTotal);
    }

    /**
     * 위와 동일하지만 천사바리로 교체 — 단가만 다르고 나머지 구조는 동일함을 확인.
     * 천사바리.A4 = 600원 × 500부 = 300,000원(기본비 250,000 초과).
     */
    @Test
    void 천사바리로_바꾸면_사바리_금액만_달라진다() {
        Map<String, Object> s = baseSpec();
        s.put("hardDupGae", "없음");
        s.put("kindOfHard", "둥근양장+아지노제본");
        s.put("kindOfSavary", "천사바리");

        EstimateBreakdown bd = engine.calculate(s);

        // 양장 제본공임(665,000) + 천사바리(300,000) = 965,000
        assertThat(bd.bindTotal()).isEqualByComparingTo(new BigDecimal("965000"));
    }

    /**
     * 사철 제본유형으로 바꾸면 제본공임 단가만 125→(사철)125? 아니, A4 사철=125, 아지노=95.
     * 14대 × 125원 × 500부 = 875,000원 + 지사바리 275,000원 = 1,150,000원.
     */
    @Test
    void 사철_제본유형은_아지노보다_비싸다() {
        Map<String, Object> s = baseSpec();
        s.put("hardDupGae", "없음");
        s.put("kindOfHard", "둥근양장+사철제본");
        s.put("kindOfSavary", "지사바리");

        EstimateBreakdown bd = engine.calculate(s);

        assertThat(bd.bindTotal()).isEqualByComparingTo(new BigDecimal("1150000")); // 875,000 + 275,000
    }

    /**
     * 인쇄사바리 — 가장 복잡한 경로(공임 + 자체 표지 + 후가공). 표지 재질을 book_01 골든의
     * 표지(아트100g/양면8도)와 똑같이 맞춰서, 그 표지 부분 합계(131,887원)를 그대로 재사용해
     * 검증한다 — coverSection() 재사용이 정확한지 별도 확인하는 셈.
     *
     * <p>사장님 요청(2026-07-09)으로 인쇄사바리의 자체 표지(용지·CTP·인쇄)는 더 이상 제본(bind)
     * 섹션에 묻히지 않고 "인쇄사바리표지"라는 별도 섹션({@code savaryCover})으로 분리됐다 — 표지류로
     * 취급해 화면 맨 앞(cover 다음)에 노출하기 위함. bindTotal은 공임만 남는다.
     *
     * <p>손 계산: bind = 제본공임(665,000, 아지노) + 인쇄사바리 공임(550×500=275,000, 기본비 이상)
     * = 940,000원. savaryCover(인쇄사바리표지) = 용지 19,887 + CTP 56,000 + 인쇄 56,000 = 131,887원
     * (book_01과 동일 조건). 합은 이전과 동일하게 1,071,887원. 사바리 후가공은 전부 없음으로 시험.
     */
    @Test
    void 인쇄사바리는_공임과_자체_표지를_모두_더한다() {
        Map<String, Object> s = baseSpec();
        s.put("hardDupGae", "없음");
        s.put("kindOfHard", "둥근양장+아지노제본");
        s.put("kindOfSavary", "인쇄사바리");
        s.put("savaryPaper", "아트");
        s.put("savaryWeight", "100g");
        s.put("savaryPrintColor", "양면8도(4/4)");
        s.put("saCoating", "없음");
        s.put("savaryBubun", "없음");
        s.put("savaryEpoxy", "없음");
        s.put("savaryPark", "없음");
        s.put("savaryHyung", "없음");

        EstimateBreakdown bd = engine.calculate(s);

        assertThat(bd.bindTotal()).isEqualByComparingTo(new BigDecimal("940000")); // 665,000 + 275,000
        assertThat(bd.savaryCoverTotal()).isEqualByComparingTo(new BigDecimal("131887"));
    }

    /**
     * 저부수(원부수 200부)에서 지사바리 기본비 하한선(250,000)이 적용되는지 확인.
     * 원단가로는 550×200=110,000인데 250,000 미만이라 250,000으로 올라간다.
     * 제본공임도 마찬가지로 원단가(14×95×500=665,000, busu는 500 floor 적용된 값이라 그대로 665,000
     * — busu=200이면 effBusu=max(200,500)=500 이므로 제본공임 자체는 busu floor로 인해 변화 없음).
     */
    @Test
    void 저부수는_사바리_기본비_하한선이_적용된다() {
        Map<String, Object> s = baseSpec();
        s.put("busu", 200);
        s.put("hardDupGae", "없음");
        s.put("kindOfHard", "둥근양장+아지노제본");
        s.put("kindOfSavary", "지사바리");

        EstimateBreakdown bd = engine.calculate(s);

        // 제본공임: effBusu=500 floor 적용 → 665,000 그대로. 사바리: 110,000 < 250,000 → 250,000 적용.
        assertThat(bd.bindTotal()).isEqualByComparingTo(new BigDecimal("915000")); // 665,000 + 250,000
    }

    /**
     * 덮개(재킷) 있음 — 덮개 표지·후가공은 반드시 전용 {@code dupGae*} 필드로 계산되고, 일반
     * {@code coverPaper} 등은 절대 읽지 않는다. 표지 재질을 book_01 골든과 동일(아트100g/양면8도)
     * 하게 맞춰 {@link EstimateEngineImpl#coverSection}이 정확히 재사용됐는지 확인한다.
     *
     * <p>손 계산: 표지(덮개) = 131,887원(book_01과 동일 조건) + 제본공임(665,000) +
     * 덥개공임(날개공임 A4=55원×500=27,500 &lt; 기본비 100,000 → 100,000) + 지사바리(275,000)
     * = bind 1,040,000. allTotal = 131,887 + 628,257.84(본문) + 1,040,000 = 1,800,144.84원.
     */
    @Test
    void 덮개_있음은_전용_dupGae_필드로_표지를_계산한다() {
        Map<String, Object> s = baseSpec();
        s.put("hardDupGae", "있음");
        s.put("kindOfHard", "둥근양장+아지노제본");
        s.put("kindOfSavary", "지사바리");
        s.put("dupGaePaper", "아트");
        s.put("dupGaeWeight", "100g");
        s.put("dupGaePrintColor", "양면8도(4/4)");

        EstimateBreakdown bd = engine.calculate(s);

        assertThat(bd.coverTotal().setScale(2, RoundingMode.HALF_UP))
                .isEqualByComparingTo(new BigDecimal("131887"));
        assertThat(bd.huTotal()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(bd.bindTotal()).isEqualByComparingTo(new BigDecimal("1040000")); // 665,000 + 100,000 + 275,000

        BigDecimal expectedTotal = new BigDecimal("1800144.84");
        assertThat(bd.allTotal().setScale(2, RoundingMode.HALF_UP)).isEqualByComparingTo(expectedTotal);
    }

    /**
     * 회귀 확인 — 일반 표지 폼(coverPaper/coverWeight/coverPrintColor)에 덮개와 다른 값을 채워도
     * 덮개 표지 계산에는 전혀 반영되지 않는다(버그 리포트: "덮개 선택시 계산이 일반표지 계산이
     * 나오고 있어"). 위 테스트와 표지 재질(dupGae*)이 같으므로 결과도 131,887로 동일해야 한다.
     */
    @Test
    void 일반_표지_필드는_덮개_계산에_영향을_주지_않는다() {
        Map<String, Object> s = baseSpec();
        s.put("hardDupGae", "있음");
        s.put("kindOfHard", "둥근양장+아지노제본");
        s.put("kindOfSavary", "지사바리");
        s.put("coverPaper", "몽블랑");
        s.put("coverWeight", "300g");
        s.put("coverPrintColor", "단면4도");
        s.put("dupGaePaper", "아트");
        s.put("dupGaeWeight", "100g");
        s.put("dupGaePrintColor", "양면8도(4/4)");

        EstimateBreakdown bd = engine.calculate(s);

        assertThat(bd.coverTotal().setScale(2, RoundingMode.HALF_UP))
                .isEqualByComparingTo(new BigDecimal("131887"));
    }

    /**
     * 덮개(재킷) + 인쇄사바리를 동시에 선택하면 "덮개표지"와 "인쇄사바리표지" 두 표지 섹션이
     * 모두 독립적으로 채워지고, 제본(bind)에는 공임 라인만 남는지 확인한다(사장님 요청:
     * 두 표지가 선택되면 둘 다 표지류로 앞에 배열돼야 한다).
     *
     * <p>손 계산: cover(덮개표지) = savaryCover(인쇄사바리표지) = 131,887원(둘 다 아트100g/양면8도,
     * book_01과 동일 조건). bind = 제본공임(665,000) + 덥개공임(A4 기본비 100,000) +
     * 인쇄사바리 공임(275,000) = 1,040,000원.
     */
    @Test
    void 덮개와_인쇄사바리표지는_각자_독립된_표지_섹션이다() {
        Map<String, Object> s = baseSpec();
        s.put("hardDupGae", "있음");
        s.put("kindOfHard", "둥근양장+아지노제본");
        s.put("kindOfSavary", "인쇄사바리");
        s.put("dupGaePaper", "아트");
        s.put("dupGaeWeight", "100g");
        s.put("dupGaePrintColor", "양면8도(4/4)");
        s.put("savaryPaper", "아트");
        s.put("savaryWeight", "100g");
        s.put("savaryPrintColor", "양면8도(4/4)");

        EstimateBreakdown bd = engine.calculate(s);

        assertThat(bd.coverTotal().setScale(2, RoundingMode.HALF_UP))
                .isEqualByComparingTo(new BigDecimal("131887"));
        assertThat(bd.savaryCoverTotal().setScale(2, RoundingMode.HALF_UP))
                .isEqualByComparingTo(new BigDecimal("131887"));
        assertThat(bd.bindTotal()).isEqualByComparingTo(new BigDecimal("1040000")); // 665,000 + 100,000 + 275,000
    }

    /**
     * A3는 지사바리 단가표에 아예 없다(사장님 확인) — 실제로 그 경로까지 시험해보고 싶었지만,
     * A3는 하드커버 여부와 무관하게 {@code requireSupported()}가 "표지 규격 미확정"으로
     * 이미 전역 차단하고 있어 지사바리 단가 조회 자체에 도달하지 못한다. 그래서 이 테스트는
     * "A3가 여전히 미지원"이라는 기존 동작만 확인한다 — 지사바리의 A3 단가 부재를 별도로
     * 검증하려면 A3의 표지 규격 미확정 제한이 먼저 풀려야 한다(범위 밖).
     */
    @Test
    void A3는_하드커버에서도_여전히_규격_미확정으로_미지원() {
        Map<String, Object> s = baseSpec();
        s.put("size", "A3");
        s.put("hardDupGae", "없음");
        s.put("kindOfHard", "둥근양장+아지노제본");
        s.put("kindOfSavary", "지사바리");

        org.junit.jupiter.api.Assertions.assertThrows(UnsupportedOperationException.class,
                () -> engine.calculate(s));
    }

    private static Map<String, Object> baseSpec() {
        Map<String, Object> s = new HashMap<>();
        s.put("category", "book");
        s.put("size", "A4");
        s.put("busu", 500);
        s.put("bindVal", "하드커버");
        s.put("bookVar", "표지+본문");
        s.put("outPut", "CTP판  출력후 인쇄");
        s.put("coverNalGae", "없음");
        s.put("bon1Page", 100);
        s.put("bon1Paper", "백상지");
        s.put("bon1Weight", "70g");
        s.put("bon1PrintColor", "단면4도");
        return s;
    }
}
