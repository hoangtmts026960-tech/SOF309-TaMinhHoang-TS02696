package com.poly.sof309.ui.utils;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4 - TUẦN 4] QUẢN LÝ TẬP TRUNG WEBDRIVER (THREAD-SAFE DRIVER MANAGER)
 * - Hỗ trợ TestListener lấy WebDriver hiện tại thông qua DriverManager.getDriver()
 *   để tự động chụp ảnh màn hình khi kịch bản test fail.
 * - Hỗ trợ cả chế độ có giao diện (Local) và Headless (CI/CD GitHub Actions).
 * =========================================================================
 */
public class DriverManager {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver initDriver() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--window-size=1440,900");

        boolean isHeadless = System.getenv("CI") != null
                || Boolean.parseBoolean(System.getProperty("headless", "false"));
        if (isHeadless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--remote-allow-origins=*");
        }

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        if (!isHeadless) {
            driver.manage().window().maximize();
        }
        driverThreadLocal.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
        }
    }
}
