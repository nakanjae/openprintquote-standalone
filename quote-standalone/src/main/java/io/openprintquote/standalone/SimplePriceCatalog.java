package io.openprintquote.standalone;

import io.openprintquote.engine.pricing.PriceCatalog;

/**
 * 샘플 실행용 간단한 가격 공급자. 모든 가격 요청에 대해 1원을 반환하여 엔진 계산을 확인할 수 있다.
 */
public final class SimplePriceCatalog implements PriceCatalog {

    @Override
    public int price(String category, String name) {
        return 1;
    }

    @Override
    public boolean has(String category, String name) {
        return true;
    }

    @Override
    public int paperDanga(String name, String weight) {
        return 1;
    }

    @Override
    public boolean hasPaperDanga(String name, String weight) {
        return true;
    }

    @Override
    public int bindDanga(String type, String name, String way) {
        return 1;
    }

    @Override
    public boolean hasBindDanga(String type, String name, String way) {
        return true;
    }
}
