package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;
import com.poly.sof309.ui.utils.DriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - TUẦN 4] TESTNG DATA-DRIVEN & GROUPS CHO XÁC THỰC (LOGIN TEST)
 * - Kế thừa Lab 5: Phân nhóm Test Groups (groups = "smoke", "regression").
 * - Kế thừa Lab 6: Data-Driven Testing bằng @DataProvider("loginAccounts").
 * - Kế thừa Lab 8: Kết hợp DriverManager + TestListener tự động chụp ảnh
 *   vào thư mục screenshots/ khi có kịch bản thất bại.
 * - Tuân thủ 100% POM: Không chứa bất kỳ By locator nào trong Test Class.
 * =========================================================================
 */
public class LoginTest extends BaseUiTest {

    private WebDriver driver;
    private LoginPage loginPage;
    private RegisterPage registerPage;

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        driver = DriverManager.initDriver();
        loginPage = new LoginPage(driver);
        registerPage = new RegisterPage(driver);
        driver.get(baseUrl);
    }

    @BeforeMethod(alwaysRun = true)
    public void resetSession() {
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear();");
        driver.get(baseUrl + "/?t=" + System.nanoTime());
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        DriverManager.quitDriver();
    }

    /**
     * BƯỚC 4.2: DataProvider nạp danh sách tài khoản kiểm thử đăng nhập hàng loạt
     */
    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][] {
            {"admin@gmail.com", "123456", true},
            {"admin", "123456", true},
            {"admin@gmail.com", "wrongPass", false},
            {"lockedUser", "123456", false}
        };
    }

    @Test(dataProvider = "loginAccounts", groups = "smoke", priority = 1,
          description = "Data-Driven Testing: Kiểm thử đăng nhập hàng loạt với nhiều tài khoản")
    public void testLoginDataDriven(String user, String pass, boolean isExpectedSuccess) {
        loginPage.openLoginPage();
        loginPage.login(user, pass);

        if (isExpectedSuccess) {
            Assert.assertTrue(loginPage.waitForUrlContains("#home-page"),
                    "Tài khoản hợp lệ [" + user + "] phải chuyển về #home-page");
            Assert.assertTrue(loginPage.isLoggedIn(),
                    "Header phải hiển thị trạng thái đã đăng nhập");
            Assert.assertTrue(loginPage.getUserGreeting().contains("Nguyễn Văn Admin"),
                    "Header phải hiển thị tên người dùng Admin");
        } else {
            String errorMsg = loginPage.getErrorMessage();
            Assert.assertTrue(errorMsg.contains("Tài khoản hoặc mật khẩu không chính xác"),
                    "Tài khoản không hợp lệ [" + user + "] phải báo lỗi đăng nhập. Thực tế: " + errorMsg);
            Assert.assertTrue(loginPage.getCurrentUrl().contains("#auth-page"),
                    "Đăng nhập thất bại phải giữ nguyên tại #auth-page");
        }
    }

    @Test(groups = "regression", priority = 2,
          description = "Kiểm thử đăng ký tài khoản mới thành công qua RegisterPage POM")
    public void testRegisterNewAccountSuccessUI() {
        registerPage.openRegisterPage();
        registerPage.register("Tạ Minh Hoàng", "hoang.testng@fpt.edu.vn", "0987654321", "Pass@1234");

        Assert.assertTrue(registerPage.waitForUrlContains("#home-page"),
                "Sau khi đăng ký thành công, URL phải chuyển về #home-page");
        Assert.assertTrue(registerPage.getUserGreeting().contains("Tạ Minh Hoàng"),
                "Header phải hiển thị lời chào người dùng vừa đăng ký");
    }

    @Test(groups = "regression", priority = 3,
          description = "Kiểm thử thông báo lỗi form đăng nhập (hỗ trợ -DsimulateFailure=true để demo chụp ảnh lỗi)")
    public void testLoginErrorValidationUI() {
        loginPage.openLoginPage();
        loginPage.login("invalid_user@gmail.com", "wrong123");

        String actualError = loginPage.getErrorMessage();
        if (Boolean.parseBoolean(System.getProperty("simulateFailure", "false"))) {
            // Chế độ demo kích hoạt TestListener.onTestFailure() để kiểm chứng chụp ảnh màn hình tự động
            Assert.assertEquals(actualError, "THONG_BAO_KHONG_KHOP_DE_CHUP_ANH_LOI",
                    "Cố tình fail để kiểm chứng ITestListener tự động chụp ảnh vào screenshots/");
        }
        Assert.assertTrue(actualError.contains("Tài khoản hoặc mật khẩu không chính xác"),
                "Phải hiển thị đúng thông báo lỗi xác thực");
    }
}
