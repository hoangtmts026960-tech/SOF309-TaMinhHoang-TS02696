package com.poly.sof309.ui.listeners;

import com.poly.sof309.ui.utils.DriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * =========================================================================
 * [Y4 - TUẦN 4] TESTNG LISTENER TỰ ĐỘNG CHỤP ẢNH MÀN HÌNH KHI TEST FAIL
 * Kế thừa kỹ thuật Lab 8: Bắt sự kiện onTestFailure() của ITestListener và
 * lưu ảnh chụp màn hình vào thư mục screenshots/.
 * =========================================================================
 */
public class TestListener implements ITestListener {

    private static final String SCREENSHOT_DIR = "screenshots";

    @Override
    public void onStart(ITestContext context) {
        System.out.println("============================================================");
        System.out.println("[TestListener] Bắt đầu chạy Test Suite: " + context.getName());
        System.out.println("============================================================");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[TestListener] PASS: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("[TestListener] FAIL: " + result.getMethod().getMethodName()
                + " | Nguyên nhân: " + (result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown"));

        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            System.err.println("[TestListener] Không thể chụp ảnh lỗi vì WebDriver hiện tại là null.");
            return;
        }

        try {
            File dir = new File(SCREENSHOT_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            TakesScreenshot ts = (TakesScreenshot) driver;
            File src = ts.getScreenshotAs(OutputType.FILE);
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            File dest = new File(SCREENSHOT_DIR + File.separator + result.getName() + "_" + timestamp + ".png");

            FileUtils.copyFile(src, dest);
            System.out.println("[TestListener] Đã tự động chụp ảnh lỗi lưu tại: " + dest.getPath());
        } catch (Exception e) {
            System.err.println("[TestListener] Lỗi khi lưu ảnh chụp màn hình: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[TestListener] SKIPPED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("============================================================");
        System.out.println("[TestListener] Hoàn tất: " + context.getName()
                + " | Pass: " + context.getPassedTests().size()
                + " | Fail: " + context.getFailedTests().size()
                + " | Skip: " + context.getSkippedTests().size());
        System.out.println("============================================================");
    }
}
