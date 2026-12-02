package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.utils.LocalWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] LỚP CƠ SỞ CHO CÁC KỊCH BẢN SELENIUM UI TEST (BASE UI TEST)
 * - Tự động khởi chạy LocalWebServer phục vụ web MOTO STORE trước khi chạy test.
 * - Khởi tạo ChromeDriver sạch cho từng Test Case (hỗ trợ cả Local GUI & CI Headless).
 * - Không chứa bất kỳ By locator nào (tuân thủ nghiêm ngặt POM).
 * =========================================================================
 */
public abstract class BaseUiTest {

    protected static LocalWebServer webServer;
    protected static String baseUrl;
    protected WebDriver driver;

    @BeforeAll
    public static void startLocalServer() throws IOException {
        webServer = new LocalWebServer();
        baseUrl = webServer.start();
    }

    @AfterAll
    public static void stopLocalServer() {
        if (webServer != null) {
            webServer.stop();
        }
    }

    @BeforeEach
    public void setUpDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");

        // Tự động bật Headless trên GitHub Actions CI hoặc khi truyền -Dheadless=true
        boolean isHeadless = Boolean.parseBoolean(System.getenv("CI"))
                || Boolean.parseBoolean(System.getProperty("headless", "false"));
        if (isHeadless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        driver = new ChromeDriver(options);
        if (!isHeadless) {
            driver.manage().window().maximize();
        }
    }

    @AfterEach
    public void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }
}
