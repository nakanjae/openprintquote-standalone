package io.openprintquote.engine;

import io.openprintquote.engine.golden.TsvPriceCatalog;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A4/B4 날개(비합판) 엔진 지원 검증 + 합판(A5 날개)은 여전히 차단 확인.
 * (리팩토링: requireSupported() 에서 blanket nalGae 블록 제거 후 회귀)
 */
class EngineNalGaeTest {

    static EstimateEngine engine;

    @org.junit.jupiter.api.BeforeAll
    static void requirePrivateFixtures() {
        org.junit.jupiter.api.Assumptions.assumeTrue(TsvPriceCatalog.available(),
                "프라이빗 픽스처(실단가 TSV) 없음 — 스킵 (docs/PRIVATE_FIXTURES.md)");
        engine = EngineFactory.create(new TsvPriceCatalog());
    }

    @Test
    void A4_날개_엔진_통과() {
        // 리팩토링 전: "날개 표지 미지원" UnsupportedOperationException
        // 리팩토링 후: 계산 정상 완료(A4 날개=비합판 경로, 이미 라이브 검증됨)
        BigDecimal total = engine.calculateTotal(spec("A4", true, "book", 500, 100, "70g", "무선(좌철)", "없음", 0, 0));
        assertTrue(total.compareTo(BigDecimal.ZERO) > 0, "A4 날개 총액이 0 이하: " + total);
    }

    @Test
    void B4_날개_엔진_통과() {
        BigDecimal total = engine.calculateTotal(spec("B4", true, "book", 500, 100, "70g", "무선(좌철)", "없음", 0, 0));
        assertTrue(total.compareTo(BigDecimal.ZERO) > 0, "B4 날개 총액이 0 이하: " + total);
    }

    @Test
    void A5_날개_합판_여전히_차단() {
        // A5 날개 = 합판 경로 → 미구현 → 차단 유지
        assertThrows(UnsupportedOperationException.class,
            () -> engine.calculateTotal(spec("A5", true, "book", 500, 100, "70g", "무선(좌철)", "없음", 0, 0)));
    }

    @Test
    void A5_무날개_두꺼운책_합판_여전히_차단() {
        // 세네커 = 80×400×0.6/1000 = 19.2cm > 2.5 → A5 합판 → 차단
        assertThrows(UnsupportedOperationException.class,
            () -> engine.calculateTotal(spec("A5", false, "book", 500, 400, "80g", "무선(좌철)", "없음", 0, 0)));
    }

    private static Map<String, Object> spec(String size, boolean nalGae, String category,
                                            int busu, int bon1Page, String bon1Weight,
                                            String bindVal, String coating,
                                            int bon2Page, int bon2Weight) {
        Map<String, Object> s = new HashMap<>();
        s.put("category", category);
        s.put("size", size);
        s.put("busu", busu);
        s.put("coverNalGae", nalGae ? "있음" : "없음");
        s.put("bon1Page", bon1Page);
        s.put("bon1Weight", bon1Weight);
        s.put("bon2Page", bon2Page);
        s.put("bon2Weight", bon2Weight + "g");
        s.put("bindVal", bindVal);
        s.put("bookVar", "");
        s.put("outPut", "CTP판  출력후 인쇄");
        s.put("coverPrintColor", "양면8도(4/4)");
        s.put("coverPaper", "아트지");
        s.put("coverWeight", "250g");
        s.put("bon1PrintColor", "양면8도(4/4)");
        s.put("bon1Paper", "백상지");
        s.put("coating", coating);
        s.put("osi", "없음");
        s.put("missing", "없음");
        s.put("epoxy", "없음");
        s.put("bubun", "없음");
        s.put("jepCheck", "없음");
        s.put("park", "없음");
        s.put("hyungAp", "없음");
        return s;
    }
}
