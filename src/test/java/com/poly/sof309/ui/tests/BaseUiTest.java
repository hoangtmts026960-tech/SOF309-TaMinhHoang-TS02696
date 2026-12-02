package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.utils.LocalWebServer;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.io.IOException;

/**
 * =========================================================================
 * [Y4 - TUẦN 4] LỚP CƠ SỞ TESTNG CHO CÁC KỊCH BẢN SELENIUM UI TEST
 * - Tự động khởi chạy LocalWebServer phục vụ web MOTO STORE cho toàn bộ Suite.
 * - Luôn gắn alwaysRun = true để hoạt động ổn định cả khi chạy lọc theo -Dgroups=smoke.
 * - Không chứa bất kỳ By locator nào (tuân thủ nghiêm ngặt kiến trúc POM).
 * =========================================================================
 */
public abstract class BaseUiTest {

    protected static LocalWebServer webServer;
    protected static String baseUrl;

    @BeforeSuite(alwaysRun = true)
    public void startLocalServer() throws IOException {
        if (webServer == null) {
            webServer = new LocalWebServer();
            baseUrl = webServer.start();
            System.out.println("[BaseUiTest] Local Web Server started at: " + baseUrl);
        }
    }

    @AfterSuite(alwaysRun = true)
    public void stopLocalServer() {
        if (webServer != null) {
            webServer.stop();
            webServer = null;
            System.out.println("[BaseUiTest] Local Web Server stopped.");
        }
    }
}
