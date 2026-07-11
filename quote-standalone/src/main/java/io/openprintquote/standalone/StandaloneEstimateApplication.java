package io.openprintquote.standalone;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.openprintquote.engine.EstimateBreakdown;
import io.openprintquote.engine.EstimateEngine;
import io.openprintquote.engine.EngineFactory;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class StandaloneEstimateApplication {

    public static void main(String[] args) throws IOException {
        Map<String, Object> spec = args.length > 0
                ? loadSpec(new File(args[0]))
                : defaultSampleSpec();

        EstimateEngine engine = EngineFactory.create(new SimplePriceCatalog());
        EstimateBreakdown breakdown = engine.calculate(spec);

        System.out.println("=== OpenPrintQuote Standalone Estimate ===");
        System.out.println("Spec: " + spec);
        System.out.println();
        System.out.println("Total: " + breakdown.allTotal());
        System.out.println();
        printSection("Cover", breakdown.cover());
        printSection("Savary Cover", breakdown.savaryCover());
        printSection("Bon1", breakdown.bon1());
        printSection("Bon2", breakdown.bon2());
        printSection("Bind", breakdown.bind());
        printSection("Hu", breakdown.hu());
        printSection("Myun", breakdown.myun());
        System.out.println();
        System.out.println("Run with a JSON spec file: java -jar quote-standalone-0.1.0.jar /path/to/spec.json");
    }

    private static Map<String, Object> loadSpec(File specFile) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(specFile, new TypeReference<>() {});
    }

    private static Map<String, Object> defaultSampleSpec() {
        Map<String, Object> spec = new LinkedHashMap<>();
        spec.put("category", "book");
        spec.put("size", "A4");
        spec.put("busu", 100);
        spec.put("coverNalGae", "없음");
        spec.put("bookVar", "표지+본문");
        spec.put("outPut", "CTP판  출력후 인쇄");
        spec.put("coverPaper", "아트");
        spec.put("coverWeight", "100g");
        spec.put("coverPrintColor", "양면8도(4/4)");
        spec.put("coverCheck", false);
        spec.put("coating", "없음");
        spec.put("bon1Page", 100);
        spec.put("bon1Paper", "백상지");
        spec.put("bon1Weight", "70g");
        spec.put("bon1PrintColor", "단면4도");
        spec.put("bindVal", "무선(좌철)");
        return spec;
    }

    private static void printSection(String label, Object section) {
        System.out.printf("%s: %s\n", label, section);
    }
}
