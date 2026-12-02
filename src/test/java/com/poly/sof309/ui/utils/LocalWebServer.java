package com.poly.sof309.ui.utils;

import com.poly.sof309.WebServerMain;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * =========================================================================
 * [Y4] EMBEDDED LOCAL WEB SERVER PHỤC VỤ CHẠY SELENIUM TỰ ĐỘNG
 * Tự động khởi động HTTP server phục vụ src/main/resources/static/ khi chạy
 * test (Local hoặc GitHub Actions CI/CD) và tự động giải phóng sau khi test xong.
 * =========================================================================
 */
public class LocalWebServer {

    private HttpServer server;
    private int port;

    public String start() throws IOException {
        Path staticDir = Paths.get("src", "main", "resources", "static").toAbsolutePath().normalize();
        // Ưu tiên cổng 8080; nếu đang bận thì cấp phát cổng rảnh ngẫu nhiên (0)
        try {
            server = HttpServer.create(new InetSocketAddress(8080), 0);
        } catch (IOException e) {
            server = HttpServer.create(new InetSocketAddress(0), 0);
        }
        server.createContext("/", new WebServerMain.StaticFileHandler(staticDir));
        server.setExecutor(null);
        server.start();
        this.port = server.getAddress().getPort();
        return getBaseUrl();
    }

    public String getBaseUrl() {
        return "http://localhost:" + port;
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }
}
