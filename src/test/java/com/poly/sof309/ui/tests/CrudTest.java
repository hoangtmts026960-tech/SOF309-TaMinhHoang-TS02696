package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.ProductPage;
import com.poly.sof309.ui.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - TUẦN 4] TESTNG GROUPS & RÀNG BUỘC PHỤ THUỘC (DEPENDS ON METHODS)
 * - Kế thừa Lab 5: Gắn nhãn @Test(groups = "smoke") cho luồng chính và
 *   @Test(groups = "regression", dependsOnMethods = {...}) cho luồng sửa/xóa.
 * - Tuân thủ 100% POM: Toàn bộ Locator nằm trong ProductPage.java.
 * =========================================================================
 */
public class CrudTest extends BaseUiTest {

    private WebDriver driver;
    private ProductPage productPage;

    private static final String CREATED_BIKE_NAME = "Ducati Panigale V4 R 2025";
    private static final String UPDATED_BIKE_NAME = "Ducati Panigale V4 R Special";

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        driver = DriverManager.initDriver();
        productPage = new ProductPage(driver);
        driver.get(baseUrl);
        productPage.openProductManagementPage();
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        DriverManager.quitDriver();
    }

    @Test(groups = "smoke", priority = 1,
          description = "Smoke Test: Kiểm tra hiển thị danh sách sản phẩm ban đầu trong bảng dữ liệu")
    public void testDisplayProductList() {
        int count = productPage.getProductCount();
        Assert.assertTrue(count >= 8,
                "Bảng danh sách sản phẩm phải hiển thị ít nhất 8 xe mô tô mặc định. Thực tế: " + count);
        Assert.assertTrue(productPage.isProductPresentInTable("BMW S1000RR 2024"),
                "Sản phẩm nổi bật BMW S1000RR 2024 phải hiển thị trong bảng dữ liệu");
    }

    @Test(groups = "smoke", priority = 2,
          description = "Smoke Test: Tự động điền form thêm mới 1 bản ghi xe mô tô và assert thông báo thành công")
    public void testCreateProductSuccess() {
        int initialCount = productPage.getProductCount();

        productPage.createProduct(
                CREATED_BIKE_NAME,
                "Ducati",
                "Sportbike",
                "1350000000",
                "998 cc",
                "2025"
        );

        String alertMsg = productPage.getAlertMessage();
        Assert.assertTrue(alertMsg.contains("Thêm sản phẩm") && alertMsg.contains("thành công"),
                "Phải hiển thị thông báo thêm sản phẩm thành công. Thực tế: " + alertMsg);
        Assert.assertEquals(productPage.getProductCount(), initialCount + 1,
                "Số lượng bản ghi trong bảng phải tăng thêm 1");
        Assert.assertTrue(productPage.isProductPresentInTable(CREATED_BIKE_NAME),
                "Bản ghi mới thêm phải xuất hiện trong bảng dữ liệu");
    }

    @Test(groups = "regression", dependsOnMethods = {"testCreateProductSuccess"}, priority = 3,
          description = "Regression Test (dependsOnMethods): Sửa bản ghi vừa tạo thành công")
    public void testUpdateProduct() {
        productPage.updateProduct(
                CREATED_BIKE_NAME,
                UPDATED_BIKE_NAME,
                "Ducati",
                "Sportbike",
                "1490000000",
                "998 cc",
                "2025"
        );

        String alertMsg = productPage.getAlertMessage();
        Assert.assertTrue(alertMsg.contains("Cập nhật sản phẩm") && alertMsg.contains("thành công"),
                "Phải hiển thị thông báo cập nhật sản phẩm thành công. Thực tế: " + alertMsg);
        Assert.assertTrue(productPage.isProductPresentInTable(UPDATED_BIKE_NAME),
                "Tên sản phẩm sau khi cập nhật phải xuất hiện trong bảng dữ liệu");
    }

    @Test(groups = "regression", dependsOnMethods = {"testCreateProductSuccess", "testUpdateProduct"}, priority = 4,
          description = "Regression Test (dependsOnMethods): Xóa bản ghi sau khi thêm và sửa thành công")
    public void testDeleteProduct() {
        int countBeforeDelete = productPage.getProductCount();

        productPage.deleteProductByName(UPDATED_BIKE_NAME);

        String alertMsg = productPage.getAlertMessage();
        Assert.assertTrue(alertMsg.contains("Xóa sản phẩm") && alertMsg.contains("thành công"),
                "Phải hiển thị thông báo xóa sản phẩm thành công. Thực tế: " + alertMsg);
        Assert.assertEquals(productPage.getProductCount(), countBeforeDelete - 1,
                "Số lượng bản ghi trong bảng phải giảm đi 1 sau khi xóa");
        Assert.assertFalse(productPage.isProductPresentInTable(UPDATED_BIKE_NAME),
                "Bản ghi đã xóa không được còn tồn tại trong bảng dữ liệu");
    }
}
