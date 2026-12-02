package com.poly.sof309.ui.utils;

import com.poly.sof309.WebServerMain;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * =========================================================================
 * [Y4] EMBEDDED LOCAL WEB SERVER PHỤC VỤ CHẠY SELENIUM TỰ ĐỘNG
 * Tự động khởi động HTTP server đa luồng phục vụ src/main/resources/static/
 * khi chạy test (Local hoặc GitHub Actions CI/CD) và tự giải phóng sau test.
 * =========================================================================
 */
public class LocalWebServer {

    private HttpServer server;
    private ExecutorService executor;
    private int port;

    public String start() throws IOException {
        Path staticDir = Paths.get("src", "main", "resources", "static").toAbsolutePath().normalize();
        // Bind trực tiếp IPv4 127.0.0.1 để tránh trễ phân giải IPv6 ::1 trên Windows
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        } catch (IOException e) {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        }
        server.createContext("/", new WebServerMain.StaticFileHandler(staticDir));
        executor = Executors.newCachedThreadPool();
        server.setExecutor(executor);
        server.start();
        this.port = server.getAddress().getPort();
        return getBaseUrl();
    }

    public String getBaseUrl() {
        return "http://127.0.0.1:" + port;
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }
}
