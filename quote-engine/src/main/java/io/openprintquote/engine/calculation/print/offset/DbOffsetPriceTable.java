package io.openprintquote.engine.calculation.print.offset;

import io.openprintquote.engine.domain.SheetForm;
import io.openprintquote.engine.pricing.PriceCatalog;


import java.math.BigDecimal;

/**
 * DB {@code danga}(category=onesheetprint)에서 옵셋 통당단가를 읽는 구현.
 */
public class DbOffsetPriceTable implements OffsetPriceTable {

    private static final String CAT = "onesheetprint";

    private final PriceCatalog catalog;

    public DbOffsetPriceTable(PriceCatalog catalog) {
        this.catalog = catalog;
    }

    @Override
    public BigDecimal unitPrice(SheetForm form, int r) {
        return BigDecimal.valueOf(catalog.price(CAT, OffsetPricing.priceKeyName(form, r)));
    }

    @Override
    public BigDecimal unitPriceByPrefix(String prefix, int r) {
        return BigDecimal.valueOf(catalog.price(CAT, prefix + "_" + r + "R"));
    }

    @Override
    public BigDecimal flatBasePrice() {
        return BigDecimal.valueOf(catalog.price(CAT, "dan1Nyangp2_printPrice"));
    }
}
