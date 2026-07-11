package io.openprintquote.standalone;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.openprintquote.engine.EstimateBreakdown;
import io.openprintquote.engine.EstimateEngine;
import io.openprintquote.engine.EngineFactory;
import io.openprintquote.engine.pricing.PriceCatalog;
import io.openprintquote.standalone.web.QuoteService;
import io.openprintquote.standalone.web.StandaloneHttpServer;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * 진입점 — 인자가 없으면(또는 {@code --server}) HTTP 서버를 띄우고, JSON 스펙 파일
 * 경로가 주어지면 그 스펙 하나만 계산해 콘솔에 출력하는 1회성 CLI로 동작한다.
 */
public final class StandaloneEstimateApplication {

    public static void main(String[] args) throws IOException {
        if (args.length == 0 || "--server".equals(args[0])) {
            runServer();
            return;
        }
        runCli(new File(args[0]));
    }

    private static void runServer() throws IOException {
        PriceCatalog catalog = buildCatalog();
        EstimateEngine engine = EngineFactory.create(catalog);
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        new StandaloneHttpServer(new QuoteService(engine), port).start();
    }

    private static PriceCatalog buildCatalog() {
        String dirEnv = System.getenv("OPQ_PRICE_DIR");
        FilePriceCatalog fileCatalog = new FilePriceCatalog(dirEnv == null ? null : Path.of(dirEnv));
        if (fileCatalog.anyFileLoaded()) {
            System.out.println("가격 카탈로그: " + dirEnv + " 의 TSV 값 사용 (없는 키는 placeholder로 대체)");
        } else {
            System.out.println("가격 카탈로그: 실제 단가 파일 없음 — 모든 값이 데모용 placeholder (OPQ_PRICE_DIR로 자기 단가 TSV를 마운트하세요)");
        }
        return fileCatalog;
    }

    private static void runCli(File specFile) throws IOException {
        Map<String, Object> spec = loadSpec(specFile);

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
    }

    private static Map<String, Object> loadSpec(File specFile) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(specFile, new TypeReference<>() {});
    }

    private static void printSection(String label, Object section) {
        System.out.printf("%s: %s\n", label, section);
    }
}
