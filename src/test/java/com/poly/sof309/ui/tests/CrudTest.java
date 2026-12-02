package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.ProductPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] KỊCH BẢN SELENIUM UI TEST: CRUD SẢN PHẨM (CRUD TEST)
 * - Tự động điền form thêm 1 bản ghi xe mô tô mới và assert thông báo thành công.
 * - Kiểm thử đầy đủ luồng Thêm mới (Create), Cập nhật (Update) và Xóa (Delete).
 * - Tuân thủ nghiêm ngặt POM: Toàn bộ Locator đóng gói trong ProductPage.java.
 * =========================================================================
 */
public class CrudTest extends BaseUiTest {

    private ProductPage productPage;

    @BeforeEach
    public void initPages() {
        productPage = new ProductPage(driver);
    }

    @Test
    @DisplayName("TC_UI_CRUD_01: Tự động điền form thêm mới 1 bản ghi xe mô tô và assert thông báo thành công")
    public void testCreateProductSuccess() {
        driver.get(baseUrl);
        productPage.openProductManagementPage();

        int initialCount = productPage.getProductCount();
        String newBikeName = "Ducati Panigale V4 R 2025";

        productPage.createProduct(
                newBikeName,
                "Ducati",
                "Sportbike",
                "1350000000",
                "998 cc",
                "2025"
        );

        String alertMsg = productPage.getAlertMessage();
        assertTrue(alertMsg.contains("Thêm sản phẩm") && alertMsg.contains("thành công"),
                "Phải hiển thị thông báo thêm sản phẩm thành công. Thực tế: " + alertMsg);
        assertEquals(initialCount + 1, productPage.getProductCount(),
                "Số lượng dòng trong bảng sản phẩm phải tăng thêm 1");
        assertTrue(productPage.isProductPresentInTable(newBikeName),
                "Bản ghi mới thêm phải hiển thị trong bảng dữ liệu");
    }

    @Test
    @DisplayName("TC_UI_CRUD_02: Tự động sửa thông tin bản ghi xe mô tô và assert thông báo cập nhật thành công")
    public void testUpdateProductSuccess() {
        driver.get(baseUrl);
        productPage.openProductManagementPage();

        String originalName = "Kawasaki Ninja H2 Carbon";
        String updatedName = "Kawasaki Ninja H2R Track";

        productPage.createProduct(originalName, "Kawasaki", "Sportbike", "1290000000", "998 cc", "2024");
        productPage.updateProduct(originalName, updatedName, "Kawasaki", "Sportbike", "1450000000", "998 cc", "2025");

        String alertMsg = productPage.getAlertMessage();
        assertTrue(alertMsg.contains("Cập nhật sản phẩm") && alertMsg.contains("thành công"),
                "Phải hiển thị thông báo cập nhật thành công. Thực tế: " + alertMsg);
        assertTrue(productPage.isProductPresentInTable(updatedName),
                "Tên sản phẩm sau khi sửa phải hiển thị trong bảng dữ liệu");
    }

    @Test
    @DisplayName("TC_UI_CRUD_03: Tự động xóa bản ghi xe mô tô khỏi bảng dữ liệu và assert thông báo thành công")
    public void testDeleteProductSuccess() {
        driver.get(baseUrl);
        productPage.openProductManagementPage();

        String bikeToDelete = "Yamaha R1 GYTR Test";
        productPage.createProduct(bikeToDelete, "Yamaha", "Sportbike", "980000000", "998 cc", "2024");
        int countAfterCreate = productPage.getProductCount();

        productPage.deleteProductByName(bikeToDelete);

        String alertMsg = productPage.getAlertMessage();
        assertTrue(alertMsg.contains("Xóa sản phẩm") && alertMsg.contains("thành công"),
                "Phải hiển thị thông báo xóa sản phẩm thành công. Thực tế: " + alertMsg);
        assertEquals(countAfterCreate - 1, productPage.getProductCount(),
                "Số lượng bản ghi trong bảng phải giảm đi 1 sau khi xóa");
        assertFalse(productPage.isProductPresentInTable(bikeToDelete),
                "Bản ghi đã xóa không được còn xuất hiện trong bảng");
    }
}
