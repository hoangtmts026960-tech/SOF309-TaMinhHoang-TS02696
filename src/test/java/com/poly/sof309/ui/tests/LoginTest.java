package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] KỊCH BẢN SELENIUM UI TEST: ĐĂNG NHẬP & ĐĂNG KÝ (LOGIN TEST)
 * - Tuân thủ 100% mô hình Page Object Model (POM): KHÔNG viết chung Locator
 *   trong Test Class; toàn bộ thao tác gọi qua LoginPage và RegisterPage.
 * - Mở trình duyệt Chrome, nhập tài khoản và assert URL + trạng thái sau đăng nhập.
 * =========================================================================
 */
public class LoginTest extends BaseUiTest {

    private LoginPage loginPage;
    private RegisterPage registerPage;

    @BeforeEach
    public void initPages() {
        loginPage = new LoginPage(driver);
        registerPage = new RegisterPage(driver);
    }

    @Test
    @DisplayName("TC_UI_AUTH_03: Đăng nhập thành công với tài khoản Admin và assert URL chuyển về trang chủ")
    public void testLoginSuccessUI() {
        driver.get(baseUrl);

        loginPage.openLoginPage();
        loginPage.login("admin@gmail.com", "123456");

        assertTrue(loginPage.waitForUrlContains("#home-page"),
                "Sau khi đăng nhập thành công, URL phải chứa #home-page");
        assertTrue(loginPage.isLoggedIn(),
                "Header phải hiển thị trạng thái đã đăng nhập");
        assertTrue(loginPage.getUserGreeting().contains("Nguyễn Văn Admin"),
                "Header phải hiển thị lời chào tài khoản Admin");
    }

    @Test
    @DisplayName("TC_UI_AUTH_04: Đăng nhập thất bại khi nhập sai mật khẩu")
    public void testLoginFailureWithWrongPasswordUI() {
        driver.get(baseUrl);

        loginPage.openLoginPage();
        loginPage.login("admin@gmail.com", "mat_khau_sai_123");

        String errorMsg = loginPage.getErrorMessage();
        assertTrue(errorMsg.contains("Tài khoản hoặc mật khẩu không chính xác"),
                "Phải hiển thị thông báo lỗi khi nhập sai mật khẩu");
        assertTrue(loginPage.getCurrentUrl().contains("#auth-page"),
                "Đăng nhập thất bại phải giữ nguyên tại trang xác thực #auth-page");
    }

    @Test
    @DisplayName("TC_UI_AUTH_01: Đăng ký tài khoản mới thành công qua RegisterPage POM")
    public void testRegisterNewAccountSuccessUI() {
        driver.get(baseUrl);

        registerPage.openRegisterPage();
        registerPage.register("Tạ Minh Hoàng", "hoang.selenium@fpt.edu.vn", "0987654321", "Pass@1234");

        assertTrue(registerPage.waitForUrlContains("#home-page"),
                "Sau khi đăng ký thành công, URL phải chuyển về #home-page");
        assertTrue(registerPage.getUserGreeting().contains("Tạ Minh Hoàng"),
                "Header phải hiển thị tên người dùng vừa đăng ký");
    }
}
