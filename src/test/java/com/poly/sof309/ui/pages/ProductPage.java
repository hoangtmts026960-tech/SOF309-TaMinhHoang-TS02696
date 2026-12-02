package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] PAGE OBJECT MODEL (POM) CHO TRANG QUẢN LÝ SẢN PHẨM (CRUD)
 * - Chứa Locator form thêm mới, sửa, xóa sản phẩm và bảng dữ liệu xe mô tô.
 * - Sử dụng hoàn toàn WebDriverWait (Explicit Wait), không dùng Thread.sleep().
 * =========================================================================
 */
public class ProductPage extends BasePage {

    // 1. Khai báo Locator thanh điều hướng & Form Thêm / Sửa sản phẩm
    private final By navManageProducts = By.id("nav-manage-products");
    private final By txtProdName = By.id("prod-name");
    private final By selProdBrand = By.id("prod-brand");
    private final By selProdCategory = By.id("prod-category");
    private final By txtProdPrice = By.id("prod-price");
    private final By txtProdCc = By.id("prod-cc");
    private final By txtProdYear = By.id("prod-year");
    private final By btnSaveProduct = By.id("btn-save-product");
    private final By btnResetProduct = By.id("btn-reset-product");

    // 2. Khai báo Locator thông báo kết quả & Bảng dữ liệu sản phẩm
    private final By lblAlertMessage = By.id("product-alert-msg");
    private final By lblTotalCount = By.id("product-total-count");
    private final By tableBody = By.id("product-table-body");
    private final By tableRows = By.cssSelector("#product-table-body tr");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    // 3. Hành động điều hướng
    public void openProductManagementPage() {
        click(navManageProducts);
        waitForVisible(txtProdName);
        waitForVisible(tableBody);
    }

    // 4. Hành động điền form Thêm mới / Cập nhật sản phẩm
    public void fillProductForm(String name, String brand, String category, String price, String cc, String year) {
        type(txtProdName, name);
        selectByVisibleText(selProdBrand, brand);
        selectByVisibleText(selProdCategory, category);
        type(txtProdPrice, price);
        type(txtProdCc, cc);
        type(txtProdYear, year);
    }

    public void clickSaveProduct() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnSaveProduct));
        scrollIntoView(btn);
        btn.click();
    }

    public void clickResetForm() {
        click(btnResetProduct);
    }

    /**
     * Nghiệp vụ CREATE: Thêm mới 1 sản phẩm mô tô vào bảng dữ liệu
     */
    public void createProduct(String name, String brand, String category, String price, String cc, String year) {
        fillProductForm(name, brand, category, price, cc, year);
        clickSaveProduct();
        waitForVisible(lblAlertMessage);
    }

    /**
     * Nghiệp vụ UPDATE: Bấm nút Sửa trên dòng sản phẩm theo tên, cập nhật và lưu
     */
    public void updateProduct(String existingName, String newName, String newBrand, String newCategory,
                              String newPrice, String newCc, String newYear) {
        By editBtnLocator = By.xpath(
                "//tbody[@id='product-table-body']//tr[td[normalize-space()='" + existingName + "']]//button[contains(@class,'btn-edit-product')]"
        );
        WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(editBtnLocator));
        scrollIntoView(editBtn);
        editBtn.click();

        fillProductForm(newName, newBrand, newCategory, newPrice, newCc, newYear);
        clickSaveProduct();
        waitForVisible(lblAlertMessage);
    }

    /**
     * Nghiệp vụ DELETE: Bấm nút Xóa trên dòng sản phẩm theo tên
     */
    public void deleteProductByName(String productName) {
        By deleteBtnLocator = By.xpath(
                "//tbody[@id='product-table-body']//tr[td[normalize-space()='" + productName + "']]//button[contains(@class,'btn-delete-product')]"
        );
        WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(deleteBtnLocator));
        scrollIntoView(deleteBtn);
        deleteBtn.click();
        waitForVisible(lblAlertMessage);
    }

    // 5. Các phương thức đọc dữ liệu bảng & thông báo phục vụ Assert
    public String getAlertMessage() {
        return getText(lblAlertMessage);
    }

    public int getProductCount() {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(tableRows));
        return rows.size();
    }

    public String getTotalCountLabel() {
        return getText(lblTotalCount);
    }

    public boolean isProductPresentInTable(String productName) {
        List<WebElement> rows = driver.findElements(tableRows);
        for (WebElement row : rows) {
            if (row.getText().contains(productName)) {
                return true;
            }
        }
        return false;
    }
}
