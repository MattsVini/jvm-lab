import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

/**
 * Case 1 - "The report service dies after a while".
 *
 * A small HTTP service with one endpoint, /report, that builds a fake report.
 * It works fine at first. After enough requests it gets slow and then crashes.
 * Your job: find out why, using only JVM tools (no reading this file first!).
 */
public class Case1Memory {

    // Reports are "cached" so the same report is faster next time.
    private static final Map<String, byte[]> CACHE = new HashMap<>();

    public static void main(String[] args) throws IOException {
        int port = 8081;
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);

        server.createContext("/report", exchange -> {
            String key = "report-" + System.nanoTime();
            byte[] report = new byte[1024 * 1024]; // 1 MB report
            CACHE.put(key, report);

            byte[] body = ("report ok, cache size: " + CACHE.size() + "\n").getBytes();
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });

        server.createContext("/health", exchange -> {
            byte[] body = "up\n".getBytes();
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });

        server.start();
        System.out.println("Case 1 running on http://127.0.0.1:" + port + " (pid " + ProcessHandle.current().pid() + ")");
    }
}
