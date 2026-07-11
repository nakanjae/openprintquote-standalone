package io.openprintquote.engine.calculation.imposition;

import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.domain.SheetForm;


import java.util.ArrayList;
import java.util.List;

/**
 * 본문(bon) 판걸이 + 돈땡 분해 — 레거시 그대로 재현(라이브 전 구간 검증).
 *
 * <p>본문 인쇄/용지는 <b>두 경로</b>를 모두 산출하고 (인쇄+용지+CTP) 합이 작은 쪽을 채택한다
 * (구형 "고립판 제작비 절감": {@code bon1Total > bon1Total_nondon} 이면 nondon, 아니면 don).
 * <ul>
 *   <li><b>don</b>: 돈땡 분해표({@link #resolveDon}) — 정대수 = floor(p/P), 부분대는 1/2·1/4·1/8·1/16
 *       돈땡 조합. 구형 {@code Dongttang.takeDon} 의 md→플래그 테이블을 그대로 옮김.</li>
 *   <li><b>nondon</b>({@link #resolveNondon}): 거친 분해 — 정대수(필요시 ceil 올림) + 최대 1/2·1/4 돈땡.
 *       구형 {@code takeTotalBonPrintCost_nondon} 의 페이지 구간 규칙.</li>
 * </ul>
 * 돈땡 런 분모: 1/2=2, 1/4=4, 1/8=8, 1/16=16 (런=부수/분모). realSize: A계열→GUK_1, B계열→SA_2.
 * 대당페이지 P: A5=32, A4/B5=16, A3/B4=8.
 *
 * <p>검증(라이브 8081, A5 128~160p 전 구간 + A4/A3): don/nondon 각 인쇄비와 min 선택이 모두 일치.
 */
public class BonImposition {

    /**
     * 본문 분해 결과(한 경로).
     * @param daeJung     정대수(완전 대)
     * @param donDivisors 돈땡 런 분모 목록(2=1/2, 4=1/4, 8=1/8, 16=1/16). 빈 목록=돈땡 없음.
     */
    public record BonLayout(SheetForm realSize, int daeJung, List<Integer> donDivisors) {}

    public SheetForm realSize(PaperSize size) {
        return switch (size) {
            case A5, A4, A3 -> SheetForm.GUK_1;
            case B5, B4, CROWN -> SheetForm.SA_2;
        };
    }

    /** 대당 페이지 P (양면 대 한 장에 앉는 페이지). */
    private int perDae(PaperSize size) {
        return switch (size) {
            case A5 -> 32;
            case A4, B5, CROWN -> 16;
            case A3, B4 -> 8;
        };
    }

    /** 홀수 페이지는 +1(구형 getDae). */
    private static int evenPage(int page) {
        return (page % 2 == 1) ? page + 1 : page;
    }

    /**
     * 돈땡 경로 분해 — 구형 {@code Dongttang.takeDon} 테이블 그대로.
     * 정대수 = floor(p/P), 부분대(md = p%P)는 아래 표대로 1/2·1/4·1/8·1/16 돈땡 조합.
     */
    public BonLayout resolveDon(PaperSize size, int page) {
        SheetForm rs = realSize(size);
        int P = perDae(size);
        int p = evenPage(page);
        int daeJung = p / P;
        int md = p % P;
        List<Integer> dons = new ArrayList<>();
        // 플래그: 1don=1/2(÷2), 2don=1/4(÷4), 4don=1/8(÷8), 8don=1/16(÷16)
        boolean d1 = false, d2 = false, d4 = false, d8 = false;
        if (P == 32) { // A5
            switch (md) {
                case 0 -> {}
                case 2 -> d8 = true;
                case 4 -> d4 = true;
                case 6, 8 -> d2 = true;
                case 10 -> { d2 = true; d8 = true; }
                case 12 -> { d2 = true; d4 = true; }
                case 14, 16 -> d1 = true;
                case 18 -> { d1 = true; d8 = true; }
                case 20 -> { d1 = true; d4 = true; }
                case 22, 24 -> { d1 = true; d2 = true; }
                case 26 -> { d1 = true; d2 = true; d8 = true; }
                case 28 -> { d1 = true; d4 = true; }
                case 30 -> { d1 = true; d2 = true; d4 = true; }
                default -> daeJung += 1; // 도달 불가(md 짝수 0~30)
            }
        } else if (P == 16) { // A4, B5
            switch (md) {
                case 0 -> {}
                case 2 -> d4 = true;
                case 4 -> d2 = true;
                case 6 -> { d2 = true; d4 = true; }
                case 8 -> d1 = true;
                case 10 -> { d1 = true; d4 = true; }
                case 12 -> { d1 = true; d2 = true; }
                case 14 -> { d1 = true; d2 = true; d4 = true; }
                default -> {}
            }
        } else { // P == 8 : A3, B4
            switch (md) {
                case 0 -> {}
                case 2 -> d2 = true;
                case 4 -> d1 = true;
                case 6 -> { d1 = true; d2 = true; }
                default -> {}
            }
        }
        if (d1) dons.add(2);
        if (d2) dons.add(4);
        if (d4) dons.add(8);
        if (d8) dons.add(16);
        return new BonLayout(rs, daeJung, dons);
    }

    /**
     * 비돈땡(nondon) 경로 분해 — 구형 {@code takeTotalBonPrintCost_nondon} 의 페이지 구간 규칙.
     * 정대수는 큰 나머지(md &gt; P/2)에서 ceil 로 올림하고, 그 외엔 최대 1/2·1/4 돈땡 1개씩.
     */
    public BonLayout resolveNondon(PaperSize size, int page) {
        SheetForm rs = realSize(size);
        int P = perDae(size);
        int p = evenPage(page);
        int md = p % P;
        int daeJung = 0;
        boolean d1 = false; // 1/2 (÷2)
        boolean d2 = false; // 1/4 (÷4)
        if (P == 32) { // A5
            if (p == 32) daeJung = 1;
            else if (p <= 8) { daeJung = 0; d2 = true; }
            else if (p <= 16) { daeJung = 0; d1 = true; }
            else if (p <= 32) daeJung = 1;
            else {
                daeJung = p / P; // floor
                if (md == 0) { /* none */ }
                else if (md < 8) d2 = true;
                else if (md > 8 && md <= 16) d1 = true;
                else daeJung = ceilDiv(p, P); // md==8 또는 md>16: 정대수 올림
            }
        } else if (P == 16) { // A4, B5
            if (p == 16) daeJung = 1;
            else if (p <= 4) { daeJung = 0; d2 = true; }
            else if (p <= 8) { daeJung = 0; d1 = true; }
            else if (p < 16) daeJung = 1;
            else {
                daeJung = p / P;
                if (md == 0) { /* none */ }
                else if (md < 4) d2 = true;
                else if (md > 4 && md <= 8) d1 = true;
                else daeJung = ceilDiv(p, P); // md==4 또는 md>8: 정대수 올림
            }
        } else { // P == 8 : A3, B4
            if (p == 8) daeJung = 1;
            else if (p <= 4) daeJung = 0;
            else {
                daeJung = p / P;
                if (md == 0) { /* none */ }
                else if (md < 4) d1 = true;
                else daeJung = ceilDiv(p, P);
            }
        }
        List<Integer> dons = new ArrayList<>();
        if (d1) dons.add(2);
        if (d2) dons.add(4);
        return new BonLayout(rs, daeJung, dons);
    }

    /**
     * 비돈땡 <b>종이</b> 경로 분해 — 구형 {@code takeTotalBonPaperCost_nondon}.
     * 인쇄 nondon({@link #resolveNondon})과 거의 같으나 <b>md==0(정확한 배수, p&gt;P)에서 ¼ 돈땡(÷4)을
     * 추가</b>한다(인쇄엔 없는 레거시 차이 — 인쇄는 md==0 가드가 있음). 여분은 별도(⌈정대수⌉×100/500).
     */
    public BonLayout resolveNondonPaper(PaperSize size, int page) {
        SheetForm rs = realSize(size);
        int P = perDae(size);
        int p = evenPage(page);
        int md = p % P;
        int daeJung = 0;
        boolean d1 = false; // 1/2
        boolean d2 = false; // 1/4
        if (P == 32) {
            if (p == 32) daeJung = 1;
            else if (p <= 8) d2 = true;
            else if (p <= 16) d1 = true;
            else if (p <= 32) daeJung = 1;
            else {
                daeJung = p / P;
                if (md < 8) d2 = true;            // ★ md==0 포함 (인쇄와 다름)
                else if (md > 8 && md <= 16) d1 = true;
                else daeJung = ceilDiv(p, P);
            }
        } else if (P == 16) {
            if (p == 16) daeJung = 1;
            else if (p <= 4) d2 = true;
            else if (p <= 8) d1 = true;
            else if (p < 16) daeJung = 1;
            else {
                daeJung = p / P;
                if (md < 4) d2 = true;            // ★ md==0 포함
                else if (md > 4 && md <= 8) d1 = true;
                else daeJung = ceilDiv(p, P);
            }
        } else { // P == 8
            if (p == 8) daeJung = 1;
            else if (p <= 4) daeJung = 0;
            else {
                daeJung = p / P;
                if (md < 4) d1 = true;            // ★ md==0 포함
                else daeJung = ceilDiv(p, P);
            }
        }
        List<Integer> dons = new ArrayList<>();
        if (d1) dons.add(2);
        if (d2) dons.add(4);
        return new BonLayout(rs, daeJung, dons);
    }

    private static int ceilDiv(int a, int b) {
        return (a + b - 1) / b;
    }

    /**
     * nondon CTP 용 "출력 대수" — 구형 {@code getDae_output}(반 단계 반올림).
     * 정대수 = floor(p/P), 나머지 비율 frac: frac=0→+0, frac&gt;0.5→+1, 그 외→+0.5.
     * 예) A5 154p → 4.8125 → 5.0,  A5 144p → 4.5 → 4.5.
     */
    /** 정대수 올림 = ⌈p/P⌉ (nondon 여분 계산용, 구형 Math.ceil(getDae)). */
    public int ceilDae(PaperSize size, int page) {
        return ceilDiv(evenPage(page), perDae(size));
    }

    public double daeOutput(PaperSize size, int page) {
        int P = perDae(size);
        int p = evenPage(page);
        double jd = (double) p / P;
        double floor = Math.floor(jd);
        double frac = jd - floor;
        if (frac == 0) return floor;
        if (frac > 0.5) return floor + 1;
        return floor + 0.5;
    }
}
