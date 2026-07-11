package io.openprintquote.engine.calculation.hardcover;

import io.openprintquote.engine.calculation.bind.BindImposition;
import io.openprintquote.engine.domain.PaperSize;
import io.openprintquote.engine.pricing.PriceCatalog;

import java.math.BigDecimal;

/**
 * 하드커버 제본공임 + 사바리(지/천/인쇄) 단가 — 순수 단가표 조회 부분만 담당한다.
 *
 * <p>사바리_인쇄의 자체 표지(종이·인쇄·CTP)·후가공, 덥개(재킷) 공임(날개공임 재사용)은
 * 기존 계산기(CoverPaperCalculator/PrintCostService/CoverCtpCalculator/BindCalculator 등)를
 * {@code EstimateEngineImpl}에서 직접 조합한다 — 이미 있는 표지 계산 경로를 그대로 재사용하기 위함.
 *
 * <pre>
 *   양장 제본공임 = 대수 × 단가[하드커버(접지).{규격}.{아지노|사철}] × 부수   (기본비 floor)
 *   사바리(지/천) = 단가[사바리_지|천.{규격}.no] × 원부수                    (기본비 floor)
 *   사바리(인쇄) 공임 = 단가[사바리_인쇄.{규격}.no] × 원부수                  (기본비 floor, 표지/후가공은 별도 가산)
 * </pre>
 */
public class HardCoverCalculator {

    private final PriceCatalog catalog;
    private final BindImposition imposition;

    public HardCoverCalculator(PriceCatalog catalog, BindImposition imposition) {
        this.catalog = catalog;
        this.imposition = imposition;
    }

    /** 제본 대수 — 일반 무선/중철과 동일 산식(구형 Cada_Bind_Daesu 그대로) 재사용. */
    public int daeSu(PaperSize size, int page, int page2, boolean coverCheck,
                     int weight1, int weight2, boolean hasHugagong, boolean hasMyunji) {
        return imposition.bindDae(size, page, page2, coverCheck, weight1, weight2, hasHugagong, hasMyunji);
    }

    /** 양장 제본공임 = 대수 × 단가 × 부수, 기본비 floor. */
    public long bindCost(int daeSu, PaperSize size, HardBindKind kind, int busu) {
        int danga = catalog.bindDanga("하드커버(접지)", size.priceLabel(), kind.priceWay);
        long cost = (long) daeSu * danga * busu;
        int base = catalog.bindDanga("하드커버(접지)기본비", "기본비", "기본비");
        return Math.max(cost, base);
    }

    public int bindUnitDanga(PaperSize size, HardBindKind kind) {
        return catalog.bindDanga("하드커버(접지)", size.priceLabel(), kind.priceWay);
    }

    /** 지사바리 또는 천사바리 비용 = 단가 × 원부수, 기본비 floor. JI/CHON 전용(PRINT는 {@link #savaryPrintUnitCost}). */
    public long savaryMaterialCost(SavaryKind kind, PaperSize size, int orginBusu) {
        String table = tableName(kind);
        int danga = catalog.bindDanga(table, size.priceLabel(), "no");
        long cost = (long) danga * orginBusu;
        int base = catalog.bindDanga(table + "기본비", "기본비", "기본비");
        return Math.max(cost, base);
    }

    public int savaryUnitDanga(SavaryKind kind, PaperSize size) {
        return catalog.bindDanga(tableName(kind), size.priceLabel(), "no");
    }

    /** 인쇄사바리 자체 공임(표지 재질 결합 공임) = 단가 × 원부수, 기본비 floor. 표지/후가공은 별도. */
    public long savaryPrintLaborCost(PaperSize size, int orginBusu) {
        int danga = catalog.bindDanga("사바리_인쇄", size.priceLabel(), "no");
        long cost = (long) danga * orginBusu;
        int base = catalog.bindDanga("사바리_인쇄기본비", "기본비", "기본비");
        return Math.max(cost, base);
    }

    public int savaryPrintUnitDanga(PaperSize size) {
        return catalog.bindDanga("사바리_인쇄", size.priceLabel(), "no");
    }

    private static String tableName(SavaryKind kind) {
        return switch (kind) {
            case JI -> "사바리_지";
            case CHON -> "사바리_천";
            case PRINT -> throw new IllegalArgumentException("PRINT는 savaryPrintLaborCost() 사용");
        };
    }
}
