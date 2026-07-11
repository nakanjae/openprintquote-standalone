package io.openprintquote.engine.pricing;

/**
 * 엔진이 단가를 조회하는 유일한 창구 (hexagonal port).
 *
 * <p>원본 DangaPriceCatalog(DB 구현)의 조회 API를 인터페이스로 추출한 것.
 * 구현체는 quote-pricing 모듈이 제공한다 (구글시트 → price_book DB 캐시,
 * 인메모리/TSV 등). 엔진은 단가가 어디서 오는지 알지 못한다.
 *
 * <p>키 의미론 (원본과 동일):
 * <ul>
 *   <li>{@code price(category, name)} — 일반 단가. 내부 키 {@code category.name}
 *       (예: {@code ctp.국전}, {@code onesheetprint.gukjun_1R})</li>
 *   <li>{@code paperDanga(name, weight)} — 용지 단가. 키 {@code name.weight},
 *       weight는 "g" 제거된 숫자 문자열 (예: {@code 뉴플러스.100})</li>
 *   <li>{@code bindDanga(type, name, way)} — 제본 단가. 키 {@code type.name.way}
 *       (예: {@code cada.a4_1000.무선_좌철})</li>
 * </ul>
 */
public interface PriceCatalog {

    /** @throws IllegalArgumentException 단가 없음 */
    int price(String category, String name);

    boolean has(String category, String name);

    /** @throws IllegalArgumentException 종이 단가 없음 */
    int paperDanga(String name, String weight);

    boolean hasPaperDanga(String name, String weight);

    /** @throws IllegalArgumentException 제본 단가 없음 */
    int bindDanga(String type, String name, String way);

    boolean hasBindDanga(String type, String name, String way);
}
