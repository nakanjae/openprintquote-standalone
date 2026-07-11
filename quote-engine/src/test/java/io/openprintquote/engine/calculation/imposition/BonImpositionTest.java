package io.openprintquote.engine.calculation.imposition;

import io.openprintquote.engine.domain.PaperSize;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 본문 돈땡/비돈땡 분해 순수 로직 — 구형 {@code Dongttang.takeDon} + nondon 페이지 구간 규칙과 1:1.
 * (DB 불필요. 분모 2=1/2, 4=1/4, 8=1/8, 16=1/16.)
 */
class BonImpositionTest {

    private final BonImposition imp = new BonImposition();

    /** 분모 목록을 콤마 없는 '/' 구분 문자열로(CSV 안전). 빈 목록="". */
    private static String dons(List<Integer> d) {
        StringBuilder sb = new StringBuilder();
        for (int x : d) { if (sb.length() > 0) sb.append('/'); sb.append(x); }
        return sb.toString();
    }

    /** A5(P32) 돈땡 분해 = Dongttang 테이블 그대로. daeJung=floor(p/32). */
    @ParameterizedTest(name = "A5 {0}p → 정대수 {1}, 돈땡 {2}")
    @CsvSource({
            "128, 4, ''",
            "130, 4, 16",        // md2  → 1/16
            "132, 4, 8",         // md4  → 1/8
            "134, 4, 4",         // md6  → 1/4
            "136, 4, 4",         // md8  → 1/4
            "138, 4, 4/16",      // md10 → 1/4+1/16
            "140, 4, 4/8",       // md12 → 1/4+1/8
            "142, 4, 2",         // md14 → 1/2
            "144, 4, 2",         // md16 → 1/2
            "146, 4, 2/16",      // md18 → 1/2+1/16
            "148, 4, 2/8",       // md20 → 1/2+1/8
            "150, 4, 2/4",       // md22 → 1/2+1/4
            "152, 4, 2/4",       // md24 → 1/2+1/4
            "154, 4, 2/4/16",    // md26 → 1/2+1/4+1/16
            "156, 4, 2/8",       // md28 → 1/2+1/8
            "158, 4, 2/4/8",     // md30 → 1/2+1/4+1/8
            "160, 5, ''",        // md0
    })
    void A5_돈땡_분해(int page, int daeJung, String expectedDons) {
        var l = imp.resolveDon(PaperSize.A5, page);
        assertEquals(daeJung, l.daeJung());
        assertEquals(expectedDons, dons(l.donDivisors()));
    }

    /** A4(P16) 돈땡 분해. */
    @ParameterizedTest(name = "A4 {0}p → 정대수 {1}, 돈땡 {2}")
    @CsvSource({
            "96,  6, ''",
            "98,  6, 8",       // md2  → 1/8
            "100, 6, 4",       // md4  → 1/4
            "102, 6, 4/8",     // md6  → 1/4+1/8
            "104, 6, 2",       // md8  → 1/2
            "106, 6, 2/8",     // md10 → 1/2+1/8
            "108, 6, 2/4",     // md12 → 1/2+1/4
            "110, 6, 2/4/8",   // md14 → 1/2+1/4+1/8
    })
    void A4_돈땡_분해(int page, int daeJung, String expectedDons) {
        var l = imp.resolveDon(PaperSize.A4, page);
        assertEquals(daeJung, l.daeJung());
        assertEquals(expectedDons, dons(l.donDivisors()));
    }

    /** A3(P8) 돈땡 분해. */
    @ParameterizedTest(name = "A3 {0}p → 정대수 {1}, 돈땡 {2}")
    @CsvSource({
            "48, 6, ''",
            "50, 6, 4",    // md2 → 1/4
            "52, 6, 2",    // md4 → 1/2
            "54, 6, 2/4",  // md6 → 1/2+1/4
    })
    void A3_돈땡_분해(int page, int daeJung, String expectedDons) {
        var l = imp.resolveDon(PaperSize.A3, page);
        assertEquals(daeJung, l.daeJung());
        assertEquals(expectedDons, dons(l.donDivisors()));
    }

    /** nondon: 큰 나머지는 정대수 올림(ceil), 작은 나머지만 1/2·1/4 돈땡 1개. */
    @ParameterizedTest(name = "A5 nondon {0}p → 정대수 {1}, 돈땡 {2}")
    @CsvSource({
            "128, 4, ''",
            "134, 4, 4",   // md6  <8 → 1/4
            "136, 5, ''",  // md8  → 올림(경계, ÷4/÷2 아님)
            "138, 4, 2",   // md10 (8,16] → 1/2
            "144, 4, 2",   // md16 → 1/2
            "146, 5, ''",  // md18 >16 → 올림
            "154, 5, ''",  // md26 → 올림
            "160, 5, ''",  // md0
    })
    void A5_nondon_분해(int page, int daeJung, String expectedDons) {
        var l = imp.resolveNondon(PaperSize.A5, page);
        assertEquals(daeJung, l.daeJung());
        assertEquals(expectedDons, dons(l.donDivisors()));
    }

    @Test
    void A4_nondon_경계_md4는_올림_md8은_절반돈땡() {
        assertEquals(7, imp.resolveNondon(PaperSize.A4, 100).daeJung()); // md4 → ceil(100/16)=7
        assertTrue(imp.resolveNondon(PaperSize.A4, 100).donDivisors().isEmpty());
        assertEquals(List.of(2), imp.resolveNondon(PaperSize.A4, 102).donDivisors()); // md6 (4,8] → 1/2
        // A4 md8 은 (4,8] 에 포함 → 1/2 돈땡(올림 아님). cf. A5 md8 은 올림.
        assertEquals(6, imp.resolveNondon(PaperSize.A4, 104).daeJung());
        assertEquals(List.of(2), imp.resolveNondon(PaperSize.A4, 104).donDivisors());
    }
}
