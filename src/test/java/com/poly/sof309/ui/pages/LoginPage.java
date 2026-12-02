package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG NHẬP (LOGIN PAGE)
 * - Chỉ chứa các By locator (ưu tiên By.id, By.name, XPath tương đối)
 *   và các hàm hành động nghiệp vụ sử dụng WebDriverWait.
 * - Không chứa logic Assert (tuân thủ nghiêm ngặt kiến trúc POM).
 * =========================================================================
 */
public class LoginPage extends BasePage {

    // 1. Khai báo Locator (Ưu tiên By.id(), By.name() và XPath tương đối)
    private final By btnOpenAuth = By.id("btn-open-auth");
    private final By tabLogin = By.id("tab-login");
    private final By txtUsername = By.id("login-user");
    private final By txtPassword = By.id("login-pass");
    private final By btnLogin = By.xpath("//form[@id='form-login']//button[@type='submit']");
    private final By lblErrorMessage = By.id("login-error-msg");
    private final By lblUserGreeting = By.id("user-greeting");
    private final By btnLogout = By.id("btn-logout");
    private final By toastMessage = By.cssSelector("#toast-container > div span");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // 2. Các hành động điều hướng & thao tác Form bằng WebDriverWait
    public void openLoginPage() {
        WebElement openBtn = wait.until(ExpectedConditions.elementToBeClickable(btnOpenAuth));
        openBtn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername));
    }

    public void switchToLoginTab() {
        click(tabLogin);
        waitForVisible(txtUsername);
    }

    public void enterUsername(String username) {
        type(txtUsername, username);
    }

    public void enterPassword(String password) {
        type(txtPassword, password);
    }

    public void clickLogin() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnLogin));
        btn.click();
    }

    /**
     * Luồng đăng nhập trọn vẹn: nhập username -> nhập password -> bấm Đăng Nhập
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public void logout() {
        click(btnLogout);
        waitForVisible(btnOpenAuth);
    }

    // 3. Các hàm lấy dữ liệu trạng thái UI phục vụ Assert trong Test Class
    public String getErrorMessage() {
        return getText(lblErrorMessage);
    }

    public String getUserGreeting() {
        return getText(lblUserGreeting);
    }

    public String getToastMessage() {
        return getText(toastMessage);
    }

    public boolean isLoggedIn() {
        return isElementVisible(btnLogout);
    }
}
