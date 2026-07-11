package io.openprintquote.engine.golden;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 골든마스터 한 건(입력 + 구형 정답 출력)을 로드/표현.
 *
 * <p>classpath 의 {@code /golden/*.input.json} 과 짝 {@code *.output.json} 을 읽는다.
 * 구형 출력은 double 기반이라 총액에 부동소수 잡음(...8400000001)이 섞여 있으므로,
 * 비교용 총액은 <b>원 단위 반올림</b>으로 정규화한다.
 */
public record GoldenCase(String name, Map<String, Object> input, Map<String, Object> output) {

    private static final ObjectMapper M = new ObjectMapper();

    /** 구형이 낸 총액(allTotal)을 원 단위로 반올림. */
    public BigDecimal expectedTotalWon() {
        Object v = output.get("allTotal");
        return new BigDecimal(String.valueOf(v)).setScale(0, RoundingMode.HALF_UP);
    }

    /** 표지/본문/제본 등 세부 합계(없으면 null). 부분 검증용. */
    public BigDecimal subTotalWon(String key) {
        Object v = output.get(key);
        if (v == null) return null;
        return new BigDecimal(String.valueOf(v)).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * 프라이빗 픽스처(실단가 파생 골든) 존재 여부 — 없으면 골든 게이트는 스킵된다.
     * 공개 저장소에는 포함되지 않는다 (docs/PRIVATE_FIXTURES.md 참고).
     */
    public static boolean available() {
        return GoldenCase.class.getResource("/golden") != null;
    }

    /** classpath:/golden 아래 모든 케이스 로드. */
    public static List<GoldenCase> loadAll() {
        try {
            Path dir = Paths.get(GoldenCase.class.getResource("/golden").toURI());
            List<GoldenCase> cases = new ArrayList<>();
            try (Stream<Path> files = Files.list(dir)) {
                for (Path in : files.filter(p -> p.toString().endsWith(".input.json")).sorted().toList()) {
                    String name = in.getFileName().toString().replace(".input.json", "");
                    Path out = in.resolveSibling(name + ".output.json");
                    cases.add(new GoldenCase(
                            name,
                            M.readValue(in.toFile(), Map.class),
                            M.readValue(out.toFile(), Map.class)));
                }
            }
            return cases;
        } catch (Exception e) {
            throw new IllegalStateException("골든마스터 로드 실패", e);
        }
    }
}
