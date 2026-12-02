# Nhật ký AI: Selenium Page Object Model (POM) & TestNG Nâng Cao (Y4 - Tuần 3, Tuần 4 & Y6)

## 1. Ngữ cảnh & Mục tiêu
* **Dự án:** MOTO STORE - Showroom Siêu Xe Mô Tô Phân Khối Lớn Cao Cấp
* **Sinh viên thực hiện:** Tạ Minh Hoàng (MSSV: TS02696 - Lớp: SD21307)
* **Mục tiêu Tuần 3 (Y4 - Phần 1):**
  * Xây dựng khung tự động hóa giao diện Web với **Selenium WebDriver 4** theo kiến trúc chuẩn **Page Object Model (POM)**.
  * Phân tách triệt để 2 tầng: `pages/` (quản lý Locator & `WebDriverWait`) và `tests/` (chỉ chứa kịch bản và Assert, không viết chung Locator).
* **Mục tiêu Tuần 4 (Y4 - Phần 2):**
  * Nâng cấp khung Selenium lên **TestNG Framework** chuyên nghiệp, kế thừa toàn bộ kỹ thuật môn cũ:
    * **Lab 5:** Phân nhóm `@Test(groups = "smoke")` / `groups = "regression"` và ràng buộc phụ thuộc `dependsOnMethods`.
    * **Lab 6:** Data-Driven Testing với `@DataProvider(name = "loginAccounts")` kiểm thử đăng nhập lặp nhiều tài khoản.
    * **Lab 8:** Bắt sự kiện `ITestListener` (`TestListener.java`) tự động chụp ảnh màn hình vào thư mục `screenshots/` khi có test fail.
  * Tạo file `testng.xml` tại thư mục gốc để điều phối toàn bộ Suite và Listener.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Dựa trên mã nguồn web MOTO STORE và khung Selenium POM ở Tuần 3 trong repo https://github.com/hoangtmts026960-tech/SOF309-TaMinhHoang-TS02696.git, hãy hoàn thiện trọn vẹn yêu cầu Tuần 4 (Y4 - Phần 2):
> 1. Tích hợp TestNG 7.10.2 và Apache Commons IO vào `pom.xml`, cấu hình Maven Surefire chạy file `testng.xml` (đồng thời giữ profile `-Pjunit` cho các bài Unit Test JUnit Tuần 2 & Lab 2).
> 2. Tạo `DriverManager.java` (ThreadLocal) và `TestListener.java` implements `ITestListener` để tự động chụp ảnh màn hình vào thư mục `screenshots/` trong `onTestFailure()`.
> 3. Nâng cấp `LoginTest.java` dùng `@DataProvider(name = "loginAccounts")` với `groups = "smoke"` và kiểm thử đăng ký với `groups = "regression"`.
> 4. Nâng cấp `CrudTest.java` dùng `groups = "smoke"` cho hiển thị/thêm mới và `groups = "regression", dependsOnMethods = {"testCreateProductSuccess"}` cho luồng sửa và xóa sản phẩm.
> 5. Tạo file `testng.xml` ở thư mục gốc đăng ký `TestListener` và chạy kiểm chứng cả 3 tiêu chí nghiệm thu Tuần 4."

---

## 3. Kết quả do AI sinh ra & Cấu trúc mã nguồn
1. **Quản lý cấu hình & Suite:**
   * `pom.xml`: Bổ sung `org.testng:testng:7.10.2`, `commons-io:commons-io:2.16.1`, cấu hình Surefire chạy `testng.xml` (hỗ trợ cả `mvn test` và `mvn clean test -Dgroups=smoke` cho Tuần 5).
   * `testng.xml`: Đăng ký `<listener class-name="com.poly.sof309.ui.listeners.TestListener"/>` và điều phối tuần tự `LoginTest` & `CrudTest`.
2. **Tầng Tiện ích & Listener:**
   * `src/test/java/com/poly/sof309/ui/utils/DriverManager.java`: Quản lý `WebDriver` bằng `ThreadLocal`, hỗ trợ cả Local GUI Chrome và CI Headless (`--headless=new`).
   * `src/test/java/com/poly/sof309/ui/listeners/TestListener.java`: Triển khai `ITestListener`, bắt `onTestFailure()` và lưu ảnh chụp lỗi vào `screenshots/<testName>_<timestamp>.png` bằng `TakesScreenshot` + `FileUtils.copyFile()`.
3. **Tầng Page Objects (`src/test/java/com/poly/sof309/ui/pages/`):**
   * `BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ProductPage.java` (100% dùng `WebDriverWait`, ưu tiên `By.id()` và XPath tương đối, không dùng `Thread.sleep()`).
4. **Tầng TestNG Scripts (`src/test/java/com/poly/sof309/ui/tests/`):**
   * `BaseUiTest.java`: Tự động khởi động và dừng `LocalWebServer` bằng `@BeforeSuite(alwaysRun = true)` và `@AfterSuite(alwaysRun = true)`.
   * `LoginTest.java`: `@DataProvider(name = "loginAccounts")` chạy 4 bộ tài khoản (`admin@gmail.com`, `admin`, `wrongPass`, `lockedUser`), cộng thêm kịch bản đăng ký và kiểm tra thông báo lỗi form.
   * `CrudTest.java`: Chuỗi 4 bước `testDisplayProductList` (`smoke`) $\rightarrow$ `testCreateProductSuccess` (`smoke`) $\rightarrow$ `testUpdateProduct` (`regression`, `dependsOnMethods`) $\rightarrow$ `testDeleteProduct` (`regression`, `dependsOnMethods`).

---

## 4. Chỉnh sửa của Sinh viên & Kết quả kiểm chứng thực tế
* **Xử lý lỗi TestNG thường gặp khi lọc Groups:** Bổ sung `alwaysRun = true` cho toàn bộ `@BeforeSuite`, `@AfterSuite`, `@BeforeClass`, `@AfterClass`, `@BeforeMethod`, `@AfterMethod` để lệnh `mvn test -Dgroups=smoke` không bỏ qua bước khởi tạo server và WebDriver.
* **Kiểm chứng thực tế Tiêu chí 1 (Chụp ảnh lỗi tự động):**
  * Chạy thử `mvn test -DsimulateFailure=true`: Khi test cố tình fail, `TestListener.onTestFailure()` tự động chụp ảnh màn hình trình duyệt Chrome và lưu thành công file `.png` trong thư mục `screenshots/`.
* **Kiểm chứng chạy toàn bộ `testng.xml` (`mvn test`):**
  * Chạy tuần tự 10/10 kịch bản (4 DataProvider login + 1 register + 1 login validation + 4 CRUD tests): **Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS**.
* **Kiểm chứng lọc nhóm Smoke (`mvn test -Dgroups=smoke`):**
  * Chạy đúng 6/6 kịch bản nhóm `smoke` (4 DataProvider login + 2 CRUD smoke): **BUILD SUCCESS** (sẵn sàng cho GitHub Actions Tuần 5).
