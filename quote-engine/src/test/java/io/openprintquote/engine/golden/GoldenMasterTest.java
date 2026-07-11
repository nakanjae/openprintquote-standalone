package io.openprintquote.engine.golden;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 골든마스터 회귀 테스트.
 *
 * <p>[활성] 데이터셋 무결성: 구형 정답지가 잘 로드되고 합리적인지 확인.
 * <p>[비활성] 신규 엔진 대조: {@code EstimateEngine} 구현이 생기면 @Disabled 를 풀어
 *           "구형과 같은 총액"을 강제하는 회귀 게이트로 가동한다.
 */
class GoldenMasterTest {

    @org.junit.jupiter.api.BeforeAll
    static void requirePrivateFixtures() {
        org.junit.jupiter.api.Assumptions.assumeTrue(GoldenCase.available(),
                "프라이빗 픽스처(골든 JSON) 없음 — 스킵 (docs/PRIVATE_FIXTURES.md)");
    }

    static List<GoldenCase> cases() {
        return GoldenCase.loadAll();
    }

    // ── [활성] 데이터셋 무결성 ───────────────────────────────────────────

    @Test
    void 핵심_카테고리_골든이_모두_존재한다() {
        var names = cases().stream().map(GoldenCase::name).toList();
        assertTrue(names.containsAll(List.of("book_01", "cada_01", "digBook_01", "digPam_01", "pam_01")),
                "핵심 카테고리 골든 누락: " + names);
        assertTrue(names.size() >= 5);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    void 각_케이스는_양수_총액을_가진다(GoldenCase c) {
        assertTrue(c.expectedTotalWon().signum() > 0,
                c.name() + " 총액이 0 이하: " + c.expectedTotalWon());
        // 입력 카테고리와 출력 specClass 카테고리가 일치하는지(입력 오염 방지)
        assertEquals(c.input().get("category"),
                ((java.util.Map<?, ?>) c.output().get("specClass")).get("category"));
    }

    @Test
    void 동일_표지사양은_표지합계가_일치한다() {
        // book_01·cada_01 은 표지 사양이 동일(A4·아트100g·양면8도) → 표지합계가 같아야 한다.
        // 표지 계산이 결정적이고 카테고리와 무관함을 보장하는 일관성 검증.
        var byName = cases().stream().collect(
                java.util.stream.Collectors.toMap(GoldenCase::name, c -> c));
        assertEquals(byName.get("book_01").subTotalWon("coverTotal"),
                     byName.get("cada_01").subTotalWon("coverTotal"));
    }

    // ── 신규 엔진 allTotal 회귀 게이트는 EngineGoldenTest(@SpringBootTest) 로 가동됨 ──
    //    (DB 필요 + 엔진 주입. 지원범위 밖은 자동 스킵. 현재 book_01 통과.)
}
