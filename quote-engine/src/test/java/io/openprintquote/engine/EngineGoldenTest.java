package io.openprintquote.engine;

import io.openprintquote.engine.golden.GoldenCase;
import io.openprintquote.engine.golden.TsvPriceCatalog;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ★ 이식 회귀 게이트 ★ — 원본(구형 라이브) 골든과 1원 차이도 불허.
 *
 * <p>원본은 라이브 DB 단가로 검증했지만, 이식판은 시드 TSV(구글시트 원장 사본)를
 * {@link TsvPriceCatalog}로 로드해 완전 오프라인으로 같은 게이트를 돌린다.
 *
 * <p>지원 범위 밖 케이스({@link UnsupportedOperationException})는 자동 스킵 →
 * 슬라이스가 늘수록 게이트 적용 케이스가 자동 확대된다.
 */
class EngineGoldenTest {

    static EstimateEngine engine;

    @org.junit.jupiter.api.BeforeAll
    static void requirePrivateFixtures() {
        Assumptions.assumeTrue(TsvPriceCatalog.available() && GoldenCase.available(),
                "프라이빗 픽스처(실단가 TSV/골든) 없음 — 골든 게이트 스킵 (docs/PRIVATE_FIXTURES.md)");
        engine = EngineFactory.create(new TsvPriceCatalog());
    }

    static List<GoldenCase> cases() {
        return GoldenCase.loadAll();
    }

    /** 면지(BOOKSPEC2)·본문2(BOOKSPEC3) 조립 — book_01 변형, 원본 라이브 allTotal 대조. */
    @org.junit.jupiter.api.Test
    void 면지_본문2_조립이_구형과_일치한다() {
        var book = cases().stream().filter(c -> c.name().equals("book_01")).findFirst().orElseThrow();
        java.util.Map<String, Object> s2 = new java.util.HashMap<>(book.input());
        s2.put("bookVar", "표지+면지+본문");
        s2.put("myunPaper", "백상지"); s2.put("myunWeight", "70g"); s2.put("myunPrintColor", "인쇄없음");
        assertEquals(new BigDecimal("933230"),  // 라이브 933,229.84
                engine.calculateTotal(s2).setScale(0, RoundingMode.HALF_UP));

        java.util.Map<String, Object> s3 = new java.util.HashMap<>(s2);
        s3.put("bookVar", "표지+면지+본문1+본문2");
        s3.put("bon2Page", 50); s3.put("bon2Paper", "백상지");
        s3.put("bon2Weight", "70g"); s3.put("bon2PrintColor", "단면4도");
        assertEquals(new BigDecimal("1352056"), // 라이브 1,352,055.54
                engine.calculateTotal(s3).setScale(0, RoundingMode.HALF_UP));
    }

    @ParameterizedTest(name = "{0} allTotal")
    @MethodSource("cases")
    void 신규엔진_총액이_구형과_일치한다(GoldenCase c) {
        BigDecimal actual;
        try {
            actual = engine.calculateTotal(c.input()).setScale(0, RoundingMode.HALF_UP);
        } catch (UnsupportedOperationException e) {
            Assumptions.abort("미지원 케이스(스킵): " + c.name() + " — " + e.getMessage());
            return;
        }
        assertEquals(c.expectedTotalWon(), actual, c.name() + " allTotal 불일치");
    }
}
