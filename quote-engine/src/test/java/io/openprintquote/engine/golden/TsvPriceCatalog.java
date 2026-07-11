package io.openprintquote.engine.golden;

import io.openprintquote.engine.pricing.PriceCatalog;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 골든 테스트용 오프라인 카탈로그 — 원본 시드 TSV(구글시트 원장 사본)를 그대로 로드한다.
 *
 * <p>키 조합은 DB 구현(DangaPriceCatalog)과 동일:
 * danga {@code category.name} / paper {@code name.weight} / bind {@code type.name.way}.
 * 라이브 DB와 같은 단가여야 골든 총액이 재현된다.
 */
public final class TsvPriceCatalog implements PriceCatalog {

    /**
     * 프라이빗 픽스처(실단가 TSV) 존재 여부 — 없으면 이 카탈로그를 쓰는 테스트는 스킵한다.
     * 공개 저장소에는 포함되지 않는다 (docs/PRIVATE_FIXTURES.md 참고).
     */
    public static boolean available() {
        return TsvPriceCatalog.class.getResource("/danga/danga.tsv") != null;
    }

    final Map<String, Integer> danga = load("/danga/danga.tsv", 3, r -> r[0] + "." + r[1]);
    final Map<String, Integer> paper = load("/danga/danga_paper.tsv", 3, r -> r[0] + "." + r[1]);
    final Map<String, Integer> bind  = load("/danga/danga_bind.tsv", 4, r -> r[0] + "." + r[1] + "." + r[2]);

    @Override
    public int price(String category, String name) {
        return require(danga, category + "." + name, "단가 없음");
    }

    @Override
    public boolean has(String category, String name) {
        return danga.containsKey(category + "." + name);
    }

    @Override
    public int paperDanga(String name, String weight) {
        return require(paper, name + "." + weight, "종이 단가 없음");
    }

    @Override
    public boolean hasPaperDanga(String name, String weight) {
        return paper.containsKey(name + "." + weight);
    }

    @Override
    public int bindDanga(String type, String name, String way) {
        return require(bind, type + "." + name + "." + way, "제본 단가 없음");
    }

    @Override
    public boolean hasBindDanga(String type, String name, String way) {
        return bind.containsKey(type + "." + name + "." + way);
    }

    private static int require(Map<String, Integer> m, String key, String what) {
        Integer v = m.get(key);
        if (v == null) throw new IllegalArgumentException(what + ": " + key);
        return v;
    }

    private interface KeyFn { String key(String[] row); }

    private static Map<String, Integer> load(String resource, int cols, KeyFn keyFn) {
        Map<String, Integer> m = new HashMap<>();
        try (InputStream in = TsvPriceCatalog.class.getResourceAsStream(resource);
             BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line = r.readLine(); // 헤더 스킵
            while ((line = r.readLine()) != null) {
                line = line.replace("﻿", "").trim();
                if (line.isEmpty()) continue;
                String[] row = line.split("\t");
                if (row.length < cols) continue;
                m.put(keyFn.key(row), (int) Math.round(Double.parseDouble(row[cols - 1].trim())));
            }
        } catch (Exception e) {
            throw new IllegalStateException("TSV 로드 실패: " + resource, e);
        }
        return m;
    }
}
