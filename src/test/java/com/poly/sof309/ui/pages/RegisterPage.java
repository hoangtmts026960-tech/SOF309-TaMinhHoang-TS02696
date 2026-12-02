package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG KÝ (REGISTER PAGE)
 * - Quản lý toàn bộ Locator các trường đăng ký và hàm hành động register(...).
 * - Sử dụng 100% WebDriverWait (Explicit Wait).
 * =========================================================================
 */
public class RegisterPage extends BasePage {

    // 1. Khai báo Locator các trường đăng ký
    private final By btnOpenAuth = By.id("btn-open-auth");
    private final By tabRegister = By.id("tab-register");
    private final By txtFullname = By.id("reg-name");
    private final By txtEmail = By.id("reg-email");
    private final By txtPhone = By.id("reg-phone");
    private final By txtPassword = By.id("reg-pass");
    private final By btnRegister = By.xpath("//form[@id='form-register']//button[@type='submit']");
    private final By lblErrorMessage = By.id("register-error-msg");
    private final By lblUserGreeting = By.id("user-greeting");
    private final By toastMessage = By.cssSelector("#toast-container > div span");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    // 2. Các hành động nghiệp vụ
    public void openRegisterPage() {
        click(btnOpenAuth);
        click(tabRegister);
        waitForVisible(txtFullname);
    }

    public void enterFullname(String fullname) {
        type(txtFullname, fullname);
    }

    public void enterEmail(String email) {
        type(txtEmail, email);
    }

    public void enterPhone(String phone) {
        type(txtPhone, phone);
    }

    public void enterPassword(String password) {
        type(txtPassword, password);
    }

    public void clickRegister() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnRegister));
        btn.click();
    }

    /**
     * Thực hiện điền toàn bộ form đăng ký và nhấn nút Tạo Tài Khoản
     */
    public void register(String fullname, String email, String phone, String password) {
        enterFullname(fullname);
        enterEmail(email);
        enterPhone(phone);
        enterPassword(password);
        clickRegister();
    }

    // 3. Lấy dữ liệu giao diện phục vụ Assert
    public String getErrorMessage() {
        return getText(lblErrorMessage);
    }

    public String getUserGreeting() {
        return getText(lblUserGreeting);
    }

    public String getToastMessage() {
        return getText(toastMessage);
    }
}
