package io.openprintquote.standalone;

import io.openprintquote.engine.pricing.PriceCatalog;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * 파일 기반 단가 카탈로그 — {@code danga.tsv}/{@code danga_paper.tsv}/{@code danga_bind.tsv}
 * (형식은 {@code seed/template/*.tsv}와 동일)를 디렉터리에서 읽는다.
 *
 * <p>회원사가 자기 단가로 채운 TSV 디렉터리를 마운트하면 그 값을 쓰고, 파일이 없거나
 * 특정 키가 비어있으면 데모용 placeholder 단가로 대체한다(계산 자체가 막히지 않도록) —
 * 이 placeholder는 키 문자열에서 결정적으로 파생된 값일 뿐 실제 업계 단가가 아니다.
 */
public final class FilePriceCatalog implements PriceCatalog {

    private static final int PLACEHOLDER_BASE = 500;
    private static final int PLACEHOLDER_RANGE = 4500;

    private final Map<String, Integer> danga = new HashMap<>();
    private final Map<String, Integer> paper = new HashMap<>();
    private final Map<String, Integer> bind = new HashMap<>();
    private final boolean anyFileLoaded;

    public FilePriceCatalog(Path dir) {
        boolean loaded = false;
        if (dir != null && Files.isDirectory(dir)) {
            loaded |= load(dir.resolve("danga.tsv"), 3, danga, r -> r[0] + "." + r[1]);
            loaded |= load(dir.resolve("danga_paper.tsv"), 3, paper, r -> r[0] + "." + r[1]);
            loaded |= load(dir.resolve("danga_bind.tsv"), 4, bind, r -> r[0] + "." + r[1] + "." + r[2]);
        }
        this.anyFileLoaded = loaded;
    }

    /** 하나 이상의 TSV 파일에서 실제 값을 읽었으면 true (전부 placeholder면 false). */
    public boolean anyFileLoaded() {
        return anyFileLoaded;
    }

    @Override
    public int price(String category, String name) {
        return danga.getOrDefault(category + "." + name, placeholder(category, name));
    }

    @Override
    public boolean has(String category, String name) {
        return true; // placeholder 대체가 항상 가능하므로 데모 목적상 모든 키를 지원한다고 응답
    }

    @Override
    public int paperDanga(String name, String weight) {
        return paper.getOrDefault(name + "." + weight, placeholder(name, weight));
    }

    @Override
    public boolean hasPaperDanga(String name, String weight) {
        return true;
    }

    @Override
    public int bindDanga(String type, String name, String way) {
        return bind.getOrDefault(type + "." + name + "." + way, placeholder(type, name, way));
    }

    @Override
    public boolean hasBindDanga(String type, String name, String way) {
        return true;
    }

    /** 키 문자열에서 결정적으로 파생된 데모용 가격(실제 단가 아님). */
    private static int placeholder(String... parts) {
        String key = String.join(".", parts);
        int h = Math.abs(key.hashCode()) % PLACEHOLDER_RANGE;
        return PLACEHOLDER_BASE + (h / 10) * 10; // 10원 단위로 반올림
    }

    private interface KeyFn { String key(String[] row); }

    private static boolean load(Path file, int cols, Map<String, Integer> into, KeyFn keyFn) {
        if (!Files.isRegularFile(file)) return false;
        boolean any = false;
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8))) {
            String line = r.readLine(); // 헤더 스킵
            while ((line = r.readLine()) != null) {
                line = line.replace("﻿", "").trim();
                if (line.isEmpty()) continue;
                String[] row = line.split("\t");
                if (row.length < cols) continue;
                String raw = row[cols - 1].trim();
                if (raw.isEmpty()) continue; // 템플릿의 빈 단가 컬럼은 건너뛰고 placeholder로 대체
                try {
                    into.put(keyFn.key(row), (int) Math.round(Double.parseDouble(raw)));
                    any = true;
                } catch (NumberFormatException ignored) {
                    // 숫자가 아닌 값은 무시 (형식 오류 방어)
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("가격 TSV 로드 실패: " + file, e);
        }
        return any;
    }
}
