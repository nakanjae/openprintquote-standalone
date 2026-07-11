package io.openprintquote.engine.calculation.digital;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 디지털 부수 버킷 — 인쇄(정수나눗셈)와 제본(실수)이 다른 레거시 quirk 검증.
 * 부수 1: 인쇄 busuStr="30"(⌊1/10⌋=0), 제본 버킷="10"(⌈1/10.0⌉=1).
 */
class DigitalBucketTest {

    @Test
    void 인쇄_busuStr_정수나눗셈() {
        assertEquals("30", DigitalCalculator.printBusuStr(1));   // ⌊0.1⌋=0 → <4
        assertEquals("10", DigitalCalculator.printBusuStr(10));  // 1
        assertEquals("30", DigitalCalculator.printBusuStr(30));  // 3
        assertEquals("100", DigitalCalculator.printBusuStr(40)); // 4
        assertEquals("200", DigitalCalculator.printBusuStr(110));// 11
    }

    @Test
    void 제본_버킷_실수ceil() {
        assertEquals("10", DigitalCalculator.bindBucket(1));    // ⌈0.1⌉=1
        assertEquals("10", DigitalCalculator.bindBucket(10));   // 1
        assertEquals("30", DigitalCalculator.bindBucket(11));   // ⌈1.1⌉=2
        assertEquals("100", DigitalCalculator.bindBucket(40));  // 4
    }
}
