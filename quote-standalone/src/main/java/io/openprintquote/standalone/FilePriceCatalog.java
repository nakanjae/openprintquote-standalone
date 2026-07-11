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
 *
 * <p><b>주의</b>: 엔진의 일부 키는 "단가"가 아니라 할인율·배율(예: {@code paper_discount},
 * {@code digital.one_busu_order_bonus}, {@code hu_sin.*_bonus})이라 일반 placeholder 범위를
 * 쓰면 공식이 깨진다(예: 할인율이 100을 넘으면 종이비가 음수가 되고, 총액이 0 이하인 섹션은
 * 응답에서 통째로 빠진다) — 알려진 키는 아래에서 별도 범위로 처리하지만, 이 목록에 없는
 * 새로운 배율/할인율 키가 추가되면 같은 문제가 재발할 수 있다. 정확한 결과가 필요하면
 * 항상 실제 단가 TSV를 마운트할 것.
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
        Integer real = danga.get(category + "." + name);
        if (real != null) return real;
        // 엔진의 몇몇 키는 "단가"가 아니라 배율/할인율이다 — 일반 placeholder(500~5000)를 그대로
        // 쓰면 예를 들어 paper_discount가 (100-pct)/100 공식에서 음수 배율이 돼 종이비가 대폭
        // 음수로 튀고, 그 결과 표지/본문/면지 섹션 전체가 사라진다(합계가 0 이하면 응답에서 제외됨).
        if ("paper_discount".equals(category)) {
            return 5 + Math.abs((category + "." + name).hashCode()) % 26; // 5~30% — 그럴듯한 할인율
        }
        if ("digital".equals(category) && "one_busu_order_bonus".equals(name)) {
            return 100 + Math.abs((category + "." + name).hashCode()) % 51; // /100 배율 → 1.00~1.50배
        }
        if ("hu_sin".equals(category) && name.endsWith("_bonus")) {
            return 1 + Math.abs((category + "." + name).hashCode()) % 2; // 원값 그대로 곱해지는 배율 → 1~2
        }
        return placeholder(category, name);
    }

    @Override
    public boolean has(String category, String name) {
        return true; // placeholder 대체가 항상 가능하므로 데모 목적상 모든 키를 지원한다고 응답
    }

    @Override
    public int paperDanga(String name, String weight) {
        Integer real = paper.get(name + "." + weight);
        if (real != null) return real;
        // 종이단가는 연(500매)당 단가라 CTP/인쇄 단가보다 자릿수가 훨씬 크다(실측 예: 아트100g ≈ 56,822).
        // 일반 placeholder 범위(500~5000)를 쓰면 종이비가 다른 항목 대비 비정상적으로 작아진다.
        int h = Math.abs((name + "." + weight).hashCode()) % 45000;
        return 15000 + (h / 10) * 10;
    }

    @Override
    public boolean hasPaperDanga(String name, String weight) {
        return true;
    }

    @Override
    public int bindDanga(String type, String name, String way) {
        Integer real = bind.get(type + "." + name + "." + way);
        if (real != null) return real;
        // 제본 단가는 대(sheet)당 단가라 실측 스케일이 수십~수백 원대(예: 인쇄사바리공임 550,
        // 양장 제본공임 95)로 CTP/인쇄 단가보다 훨씬 작다 — 일반 placeholder(500~5000)를 쓰면
        // 대수(정수)와 곱해질 때 제본비가 다른 항목을 압도해 총액이 크게 왜곡된다.
        int h = Math.abs((type + "." + name + "." + way).hashCode()) % 250;
        return 50 + h;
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
