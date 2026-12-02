# Nhật ký AI: Xây dựng Khung Selenium Page Object Model (POM) Cơ Bản (Y4 - Tuần 3 & Y6)

## 1. Ngữ cảnh & Mục tiêu
* **Dự án:** MOTO STORE - Showroom Siêu Xe Mô Tô Phân Khối Lớn Cao Cấp
* **Sinh viên thực hiện:** Tạ Minh Hoàng (MSSV: TS02696 - Lớp: SD21307)
* **Mục tiêu Tuần 3 (Y4 - Phần 1):**
  * Thiết kế khung tự động hóa giao diện Web với **Selenium WebDriver 4** theo chuẩn **Page Object Model (POM)**.
  * Phân tách triệt để 2 tầng:
    * `src/test/java/com/poly/sof309/ui/pages/`: Quản lý toàn bộ `By` locator và hành động người dùng (`BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ProductPage.java`).
    * `src/test/java/com/poly/sof309/ui/tests/`: Chứa các kịch bản kiểm thử và Assert (`BaseUiTest.java`, `LoginTest.java`, `CrudTest.java`), tuyệt đối không chứa locator lẫn lộn.
  * Tối ưu hóa định vị phần tử: Ưu tiên `By.id()`, `By.name()`, XPath tương đối; dùng 100% `WebDriverWait` (Explicit Wait), không dùng `Thread.sleep()`.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Dựa trên mã nguồn web MOTO STORE trong repository https://github.com/hoangtmts026960-tech/SOF309-TaMinhHoang-TS02696.git, hãy thực hiện trọn vẹn yêu cầu Tuần 3 (Y4 - Phần 1):
> 1. Tạo các Page Classes trong `src/test/java/com/poly/sof309/ui/pages/`: `LoginPage.java`, `RegisterPage.java`, `ProductPage.java` (có `BasePage.java` dùng `WebDriverWait`, tuyệt đối không dùng `Thread.sleep()`).
> 2. Ưu tiên dùng `By.id()`, `By.name()`, và XPath tương đối.
> 3. Tạo Test Scripts trong `src/test/java/com/poly/sof309/ui/tests/`: `LoginTest.java` (đăng nhập & assert URL) và `CrudTest.java` (thêm/sửa/xóa sản phẩm & assert thông báo thành công).
> 4. Chạy xác thực Selenium thực tế bằng Chrome tại local đạt 100% Pass."

---

## 3. Kết quả do AI sinh ra & Tích hợp
1. **Bổ sung giao diện Quản Lý Sản Phẩm (CRUD) trên Web MOTO STORE (`src/main/resources/static/index.html`):**
   * Bổ sung trang `#product-manage-page` với form thêm/sửa xe (`#form-product`), bảng danh sách xe (`#product-table-body`), nút Sửa/Xóa và hộp thông báo kết quả `#product-alert-msg`.
   * Cập nhật điều hướng Hash Routing (`#home-page`, `#auth-page`, `#product-manage-page`) và xử lý xác thực mật khẩu đăng nhập chuẩn xác.
   * Tạo `WebServerMain.java` và `LocalWebServer.java` dùng `com.sun.net.httpserver.HttpServer` tích hợp sẵn của JDK giúp Selenium tự động khởi động web tại `http://localhost:8080` mà không cần cấu hình server thủ công.
2. **Tầng Page Objects (`src/test/java/com/poly/sof309/ui/pages/`):**
   * `BasePage.java`: Đóng gói `WebDriverWait(driver, Duration.ofSeconds(10))`, `waitForVisible`, `waitForClickable`, `click`, `type`, `selectByVisibleText`, `waitForUrlContains`.
   * `LoginPage.java`: Quản lý locator đăng nhập và hành động `login(user, pass)`, `logout()`, `getErrorMessage()`, `getUserGreeting()`.
   * `RegisterPage.java`: Quản lý locator đăng ký và hành động `register(name, email, phone, pass)`.
   * `ProductPage.java`: Quản lý locator form CRUD và hành động `createProduct(...)`, `updateProduct(...)`, `deleteProductByName(...)`, `isProductPresentInTable(...)`.
3. **Tầng Test Scripts (`src/test/java/com/poly/sof309/ui/tests/`):**
   * `BaseUiTest.java`: Tự động bật/tắt `LocalWebServer` và cấu hình `ChromeDriver` (tự động chuyển `--headless=new` khi chạy CI/CD).
   * `LoginTest.java`: 3 kịch bản kiểm thử (Đăng nhập thành công + Assert URL `#home-page`, Đăng nhập sai mật khẩu, Đăng ký tài khoản mới).
   * `CrudTest.java`: 3 kịch bản kiểm thử (Thêm mới sản phẩm, Sửa sản phẩm, Xóa sản phẩm + Assert thông báo & bảng dữ liệu).

---

## 4. Chỉnh sửa & Kiểm chứng thực tế
* Loại bỏ thẻ `<script src="assignment.js"></script>` cũ bị xung đột tên hàm trong `index.html` để tránh lỗi JavaScript console và xung đột popup `alert()` khi Selenium chạy.
* Xác thực thành công bằng lệnh `mvn test -Dtest=LoginTest,CrudTest` và `mvn test` toàn bộ dự án: Chrome mở lên, tự động thao tác gõ phím, click chuột và hoàn tất 100% Pass, 0 Failure, 0 Error.
