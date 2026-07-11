package io.openprintquote.engine.calculation.bind;

import io.openprintquote.engine.domain.PaperSize;


/**
 * 제본 대수(daeSu) 산출 — 구형 {@code Cada_Bind_Daesu.getBindCadaBonDae} 그대로.
 *
 * <p>인쇄/용지 대수와 별개. 페이지 기반 접지 대수 + 꼬리대(부분 접지) + 면지(1). 평량 150g 경계로 접지 패가 갈림.
 * 제본 bookSize 분류: A3 / (A4·B4) / (A5·B5·B6). 본문은 보통 {@code coverCheck=false}(uncheck)·후가공무.
 *
 * <p>검증(라이브): A5 146p→11, 154p→10, 128p→9 (uncheck, 70g, 후가공무) = floor(p/16)+1 + 꼬리대.
 */
public class BindImposition {

    private enum Grp { A3, A4, A5 }

    private static Grp grp(PaperSize size) {
        return switch (size) {
            case A3 -> Grp.A3;
            case A4, B4 -> Grp.A4;
            case A5, B5, CROWN -> Grp.A5;
        };
    }

    /**
     * 제본 총대수 = 본문1대수 + 본문2대수 + 면지(있으면 1).
     * @param coverCheck   spec.coverCheck (별도 표지대 처리 여부)
     * @param hasHugagong  후가공 존재 여부(있으면 page-4 후 +1 표지대 보정)
     * @param hasMyunji    면지 포함(BOOKSPEC2/3)
     */
    public int bindDae(PaperSize size, int page, int page2, boolean coverCheck,
                       int weight1, int weight2, boolean hasHugagong, boolean hasMyunji) {
        double jd = mainDae(grp(size), page, coverCheck, weight1, hasHugagong);
        double jd2 = (page2 == 0) ? 0 : bon2Dae(grp(size), page2, weight2);
        double jd3 = hasMyunji ? 1 : 0;
        return (int) (jd + jd2 + jd3);
    }

    private static double mainDae(Grp g, int page, boolean coverCheck, int w, boolean hasHu) {
        double jung, tail;
        if (w < 150) {
            if (coverCheck && !hasHu) {            // 표지 별도 · 후가공 무 → +1 없음
                jung = switch (g) {
                    case A3 -> Math.floor(page / 4.0);
                    case A4 -> Math.floor(page / 8.0);
                    case A5 -> Math.floor(page / 16.0);
                };
                tail = tail(g, page, false);
            } else if (coverCheck) {               // 표지 별도 · 후가공 유 → (page-4) 후 +1
                jung = switch (g) {
                    case A3 -> Math.floor((page - 4) / 4.0) + 1;
                    case A4 -> Math.floor((page - 4) / 8.0) + 1;
                    case A5 -> Math.floor((page - 4) / 16.0) + 1;
                };
                tail = tail(g, page - 4, false);
            } else {                               // uncheck → +1 (표지 포함)
                jung = switch (g) {
                    case A3 -> Math.floor(page / 4.0) + 1;
                    case A4 -> Math.floor(page / 8.0) + 1;
                    case A5 -> Math.floor(page / 16.0) + 1;
                };
                tail = tail(g, page, false);
            }
        } else {                                   // ≥150g (두꺼운 본문: A5/B5 도 8패 접지)
            if (coverCheck && !hasHu) {
                jung = switch (g) {
                    case A3 -> Math.floor(page / 4.0);
                    case A4 -> Math.floor(page / 8.0);
                    case A5 -> Math.floor(page / 8.0);
                };
                tail = tail(g, page, true);
            } else if (coverCheck) {
                jung = switch (g) {
                    case A3 -> Math.floor((page - 4) / 4.0) + 1;
                    case A4 -> Math.floor((page - 4) / 8.0) + 1;
                    case A5 -> Math.floor((page - 4) / 8.0) + 1;
                };
                tail = tail(g, page - 4, true);
            } else {
                // 구형: ≥150g & uncheck 분기 없음 → 0 (레거시 그대로 재현)
                jung = 0;
                tail = 0;
            }
        }
        return jung + tail;
    }

    /** 본문 꼬리대(부분 접지). heavy=≥150g(A5도 8패). */
    private static double tail(Grp g, int page, boolean heavy) {
        return switch (g) {
            case A3 -> (page % 4 == 2) ? 1 : 0;
            case A4 -> (page % 8 != 0) ? 1 : 0;
            case A5 -> {
                if (!heavy) {
                    int md = page % 16;
                    if (md == 12) yield 2;
                    if (md == 8 || md == 4 || md == 2) yield 1;
                    yield 0;
                } else {
                    int md = page % 8;
                    if (md == 4 || md == 2) yield 1;
                    yield 0;
                }
            }
        };
    }

    /** 본문2 대수(접지만, +1 없음). */
    private static double bon2Dae(Grp g, int page2, int w2) {
        double jung = switch (g) {
            case A3 -> Math.floor(page2 / 4.0);
            case A4 -> Math.floor(page2 / 8.0);
            case A5 -> (w2 < 150) ? Math.floor(page2 / 16.0) : Math.floor(page2 / 8.0);
        };
        double tail = switch (g) {
            case A3 -> (page2 % 4 == 2) ? 1 : 0;
            case A4 -> (page2 % 8 != 0) ? 1 : 0;
            case A5 -> {
                int mod = (w2 < 150) ? page2 % 16 : page2 % 8;
                yield (mod != 0) ? 1 : 0;
            }
        };
        return jung + tail;
    }
}
