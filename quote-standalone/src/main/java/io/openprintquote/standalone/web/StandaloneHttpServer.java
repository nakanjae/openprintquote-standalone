package io.openprintquote.standalone.web;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * quote-engine을 위한 초경량 HTTP 서버 — Spring 등 외부 웹 프레임워크 의존 없이
 * JDK 내장 {@link HttpServer}만 사용한다. private quote-api의 {@code /api/v1/quotes}와
 * 동일한 요청/응답 계약을 제공해, 데모 웹클라이언트(apps/print 경량 포크)가 코드 변경
 * 없이 두 백엔드 중 아무거나 바라볼 수 있게 한다.
 */
public final class StandaloneHttpServer {

    // Spring Boot의 기본 Jackson 설정(private quote-api가 쓰는 것)은 알 수 없는 필드를
    // 무시한다 — apps/print 폼이 QuoteRequest에 없는 필드(coverPrintMethod 등, 계산에
    // 안 쓰여 의도적으로 뺀 필드)를 같이 보내도 에러가 나지 않는다. 순정 Jackson은 기본이
    // 반대(엄격 모드)라 여기서도 명시적으로 꺼서 두 백엔드의 관용성을 맞춘다.
    private static final ObjectMapper JSON = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * 폼에서 선택 가능한 옵션 목록(카테고리별 규격/제본/후가공 값 등) — {@code resources/catalog.json}.
     * 이 서버가 원본(source of truth)이고, quote-web 등 프론트엔드는 하드코딩하지 않고
     * {@code GET /api/v1/catalog}로 받아서 써야 한다(값 불일치/drift 방지).
     * 계산 로직과 무관한 읽기 전용 데이터라 서버 기동 시 한 번만 읽어 메모리에 캐시한다.
     */
    private static final byte[] CATALOG_JSON = loadCatalogResource();

    private static byte[] loadCatalogResource() {
        try (InputStream in = StandaloneHttpServer.class.getResourceAsStream("/catalog.json")) {
            if (in == null) throw new IllegalStateException("catalog.json 리소스를 찾을 수 없음");
            return in.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("catalog.json 로드 실패", e);
        }
    }

    private final QuoteService quoteService;
    private final int port;

    public StandaloneHttpServer(QuoteService quoteService, int port) {
        this.quoteService = quoteService;
        this.port = port;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", this::handleHealth);
        server.createContext("/api/v1/quotes/server-time", this::handleServerTime);
        server.createContext("/api/v1/quotes", this::handleQuotes);
        server.createContext("/api/v1/catalog", this::handleCatalog);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("OpenPrintQuote standalone HTTP server listening on :" + port);
        System.out.println("  POST /api/v1/quotes             — 견적 계산");
        System.out.println("  GET  /api/v1/quotes/server-time — 서버 날짜");
        System.out.println("  GET  /api/v1/catalog             — 폼 옵션 목록(카테고리별 규격/제본/후가공 등)");
        System.out.println("  GET  /health                    — 헬스체크");
    }

    private void handleHealth(HttpExchange ex) throws IOException {
        withCors(ex);
        writeText(ex, 200, "OK");
    }

    private void handleServerTime(HttpExchange ex) throws IOException {
        withCors(ex);
        if (handledPreflight(ex)) return;
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            writeText(ex, 405, "Method Not Allowed");
            return;
        }
        writeText(ex, 200, quoteService.serverTime());
    }

    private void handleQuotes(HttpExchange ex) throws IOException {
        withCors(ex);
        if (handledPreflight(ex)) return;
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            writeText(ex, 405, "Method Not Allowed");
            return;
        }
        try {
            QuoteRequest request = JSON.readValue(ex.getRequestBody(), QuoteRequest.class);
            CalcData result = quoteService.calculate(request);
            writeJson(ex, 200, result);
        } catch (Exception e) {
            writeJson(ex, 400, Map.of("error", "요청 파싱 실패: " + e.getMessage()));
        }
    }

    private void handleCatalog(HttpExchange ex) throws IOException {
        withCors(ex);
        if (handledPreflight(ex)) return;
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            writeText(ex, 405, "Method Not Allowed");
            return;
        }
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(200, CATALOG_JSON.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(CATALOG_JSON);
        }
    }

    private boolean handledPreflight(HttpExchange ex) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }

    private void withCors(HttpExchange ex) {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, X-API-KEY");
    }

    private void writeText(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void writeJson(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(body);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
