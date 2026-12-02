package com.poly.sof309;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * =========================================================================
 * [Y1] MINI WEB SERVER CHẠY LOCAL TẠI http://localhost:8080
 * Phục vụ toàn bộ mã nguồn web tĩnh MOTO STORE trong src/main/resources/static/
 * =========================================================================
 */
public class WebServerMain {

    public static void main(String[] args) throws IOException {
        int port = 8080;
        Path staticDir = Paths.get("src", "main", "resources", "static").toAbsolutePath().normalize();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new StaticFileHandler(staticDir));
        server.setExecutor(null);
        server.start();

        System.out.println("===================================================");
        System.out.println("MOTO STORE Web Server is running!");
        System.out.println("URL: http://localhost:" + port);
        System.out.println("Static Dir: " + staticDir);
        System.out.println("Press Ctrl+C to stop.");
        System.out.println("===================================================");
    }

    public static class StaticFileHandler implements HttpHandler {
        private final Path rootDir;

        public StaticFileHandler(Path rootDir) {
            this.rootDir = rootDir;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();
            if (requestPath == null || requestPath.equals("/") || requestPath.equals("/login")
                    || requestPath.equals("/register") || requestPath.equals("/products")
                    || requestPath.equals("/home")) {
                requestPath = "/index.html";
            }

            Path filePath = rootDir.resolve(requestPath.substring(1)).normalize();
            if (!filePath.startsWith(rootDir) || !Files.exists(filePath) || Files.isDirectory(filePath)) {
                byte[] notFound = "404 Not Found".getBytes();
                exchange.sendResponseHeaders(404, notFound.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound);
                }
                return;
            }

            String contentType = detectContentType(filePath.toString());
            byte[] content = Files.readAllBytes(filePath);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().set("Connection", "close");
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        }

        private String detectContentType(String fileName) {
            String lower = fileName.toLowerCase();
            if (lower.endsWith(".html")) return "text/html; charset=UTF-8";
            if (lower.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (lower.endsWith(".css")) return "text/css; charset=UTF-8";
            if (lower.endsWith(".png")) return "image/png";
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
            if (lower.endsWith(".svg")) return "image/svg+xml";
            return "application/octet-stream";
        }
    }
}
