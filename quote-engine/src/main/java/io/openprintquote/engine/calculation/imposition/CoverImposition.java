package io.openprintquote.engine.calculation.imposition;

import io.openprintquote.engine.calculation.print.offset.CombinedCoverPlate;
import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.domain.SheetForm;


/**
 * 표지 판형(realSize) 결정 — 구형 {@code TakeRealSize.getRealSizeForCover()} 이관.
 *
 * <p>책등(세네커) 두께와 날개 유무로 판형이 갈린다.
 * 세네커 = (본문1평량×page1 + 본문2평량×page2) × 0.6 / 1000  (cm).
 * 날개 없을 때만 세네커 2.5cm 로 분기(두꺼운 책은 한 단계 큰 판형).
 *
 * <p>⚠️ <b>검증 범위</b>: A4/B4 전부, A5/B5 저부수(R1) 는 골든 일치.
 * A5(양 날개)·B5(날개) 의 <b>고부수 합판 케이스는 통당이 연수표와 어긋남</b>(세네커 통수 기반 별도
 * 가격 경로 추정) → {@code CoverImposition} 의 판형 결정은 구형과 같으나, 그 가격은 미해결(저자 확인 대기).
 */
public class CoverImposition {

    /** 책등(세네커) cm. */
    public double seneker(int bon1Weight, int page1, int bon2Weight, int page2) {
        return (bon1Weight * (double) page1 + bon2Weight * (double) page2) * 0.6 / 1000d;
    }

    /** 표지 realSize 결정. (구형 getRealSizeForCover 의 책 규격 분기) */
    public SheetForm resolve(PaperSize size, boolean nalGae, double seneker) {
        if (!nalGae) {
            if (seneker <= 2.5) {
                return switch (size) {
                    case A5 -> SheetForm.SA_8;
                    case A4 -> SheetForm.GUK_4;
                    case A3 -> SheetForm.GUK_2;
                    case B5, CROWN -> SheetForm.GUK_4;
                    case B4 -> SheetForm.SA_2;
                };
            } else { // 두꺼운 책
                return switch (size) {
                    case A5 -> SheetForm.GUK_4;
                    case A4 -> SheetForm.SA_4;
                    case A3 -> SheetForm.GUK_1;
                    case B5, CROWN -> SheetForm.SA_4;
                    case B4 -> SheetForm.SA_2;
                };
            }
        } else { // 날개 있음 (세네커 무관)
            return switch (size) {
                case A5 -> SheetForm.SA_JANG6;
                case A4 -> SheetForm.SA_3;
                case A3 -> SheetForm.GUK_2;
                case B5, CROWN -> SheetForm.SA_3;
                case B4 -> SheetForm.SA_2;
            };
        }
    }

    /**
     * 합판 표지 가격 명세(있으면). A5/B5 일부는 표준 연수표가 아닌 합판 경로를 탄다(레거시 역추적·검증).
     * 해당 없으면 null → 호출부는 표준 {@link #resolve}+OffsetInput 경로를 쓴다.
     *
     * <p>세네커 의존성(라이브 검증):
     * <ul>
     *   <li>A5 무날개: <b>세네커&gt;2.5(두꺼운 책)만</b> 합판 경로(이중 분모). 얇은 책은 표준 SA_8 경로가 재현.</li>
     *   <li>A5/B5 날개: 세네커 무관(날개 분기는 두께 미고려) → 항상 합판 경로.</li>
     *   <li>B5 무날개: 표준 경로(SA_4)가 동일 결과라 합판 분기 불필요.</li>
     * </ul>
     */
    public CombinedCoverPlate resolveCombined(PaperSize size, boolean nalGae, double seneker) {
        if (size == PaperSize.A5 && !nalGae && seneker > 2.5) return new CombinedCoverPlate(8, 4, "gukjun", 25);
        if (size == PaperSize.A5 && nalGae)  return new CombinedCoverPlate(4, 4, "sa3", 10);
        if ((size == PaperSize.B5 || size == PaperSize.CROWN) && nalGae)  return new CombinedCoverPlate(2, 4, "guk2", 8);
        return null;
    }
}
