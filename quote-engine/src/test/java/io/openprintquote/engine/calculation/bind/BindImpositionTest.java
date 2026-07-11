package io.openprintquote.engine.calculation.bind;

import io.openprintquote.engine.domain.PaperSize;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/** 제본 대수(daeSu) 순수 로직 — 구형 Cada_Bind_Daesu. (uncheck·70g·후가공무·면지무 기본) */
class BindImpositionTest {

    private final BindImposition imp = new BindImposition();

    private int dae(PaperSize size, int page) {
        return imp.bindDae(size, page, 0, false, 70, 0, false, false);
    }

    @ParameterizedTest(name = "{0} {1}p → 제본 {2}대")
    @CsvSource({
            "A5, 128, 9",   // floor(128/16)+1=9, md0
            "A5, 140, 11",  // 8+1 + 꼬리2(md12)
            "A5, 144, 10",  // 9+1, md0
            "A5, 146, 11",  // 9+1 + 꼬리1(md2)
            "A5, 154, 10",  // 9+1, md10→0
            "A5, 200, 14",  // 12+1 + 꼬리1(md8)
            "A4, 96,  13",  // floor(96/8)+1=13, md0
            "A4, 100, 14",  // 12+1 + 꼬리1(md4)
            "A3, 100, 26",  // floor(100/4)+1=26, md0
    })
    void 제본대수_uncheck_70g(PaperSize size, int page, int expected) {
        assertEquals(expected, dae(size, page));
    }

    @Test
    void 면지있으면_1대_추가() {
        assertEquals(11, imp.bindDae(PaperSize.A5, 146, 0, false, 70, 0, false, false));
        assertEquals(12, imp.bindDae(PaperSize.A5, 146, 0, false, 70, 0, false, true));
    }

    @Test
    void 본문2_있으면_접지대수_합산() {
        // page2=160, A5 70g → floor(160/16)=10, md0→0 = 10대 추가
        assertEquals(11 + 10, imp.bindDae(PaperSize.A5, 146, 160, false, 70, 70, false, false));
    }

    @Test
    void 중량150g이상_uncheck는_0_레거시quirk() {
        // 구형 ≥150g 분기에 uncheck else 가 없어 0 이 됨(레거시 그대로 재현)
        assertEquals(0, imp.bindDae(PaperSize.A5, 146, 0, false, 150, 0, false, false));
    }
}
