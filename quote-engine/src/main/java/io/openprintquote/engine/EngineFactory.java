package io.openprintquote.engine;

import io.openprintquote.engine.calculation.bind.BindCalculator;
import io.openprintquote.engine.calculation.bind.BindImposition;
import io.openprintquote.engine.calculation.digital.DigitalCalculator;
import io.openprintquote.engine.calculation.hardcover.HardCoverCalculator;
import io.openprintquote.engine.calculation.hugagong.CoatingCalculator;
import io.openprintquote.engine.calculation.hugagong.HugagongCalculator;
import io.openprintquote.engine.calculation.hugagong.JepCalculator;
import io.openprintquote.engine.calculation.imposition.BonImposition;
import io.openprintquote.engine.calculation.imposition.CoverImposition;
import io.openprintquote.engine.calculation.output.BonCtpCalculator;
import io.openprintquote.engine.calculation.output.CoverCtpCalculator;
import io.openprintquote.engine.calculation.paper.BonPaperCalculator;
import io.openprintquote.engine.calculation.paper.CoverPaperCalculator;
import io.openprintquote.engine.calculation.print.PrintCostService;
import io.openprintquote.engine.calculation.print.offset.DbOffsetPriceTable;
import io.openprintquote.engine.calculation.print.offset.OffsetCalculator;
import io.openprintquote.engine.pricing.PriceCatalog;

import java.util.List;

/**
 * 엔진 수동 조립기 — 프레임워크 없이 전체 계산기 그래프를 구성한다.
 *
 * <p>원본은 Spring DI로 조립했지만, quote-engine은 순수 Java 모듈이므로
 * 조립을 여기 한 곳에 고정한다. quote-api는 이 팩토리를 @Bean 으로 감싸기만 하면 된다.
 * 테스트도 동일 경로를 쓴다 — 조립 차이로 인한 동작 차이를 없앤다.
 */
public final class EngineFactory {

    private EngineFactory() {}

    /** 주어진 단가 카탈로그로 완전히 조립된 엔진을 만든다. */
    public static EstimateEngine create(PriceCatalog catalog) {
        CoverImposition coverImposition = new CoverImposition();
        BonImposition bonImposition = new BonImposition();
        BindImposition bindImposition = new BindImposition();

        OffsetCalculator offsetCalc = new OffsetCalculator(new DbOffsetPriceTable(catalog));
        PrintCostService printCost = new PrintCostService(List.of(offsetCalc));

        return new EstimateEngineImpl(
                coverImposition,
                bonImposition,
                printCost,
                offsetCalc,
                new CoverPaperCalculator(catalog, coverImposition),
                new BonPaperCalculator(catalog),
                new CoverCtpCalculator(catalog),
                new BonCtpCalculator(catalog),
                new BindCalculator(catalog, bindImposition),
                new CoatingCalculator(catalog, coverImposition),
                new HugagongCalculator(catalog, coverImposition),
                new JepCalculator(catalog, coverImposition),
                new DigitalCalculator(catalog, coverImposition),
                new HardCoverCalculator(catalog, bindImposition));
    }
}
