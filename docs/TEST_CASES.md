# BỘ KỊCH BẢN KIỂM THỬ CHI TIẾT (TEST CASES SPECIFICATION)
## DỰ ÁN: MOTO STORE - SHOWROOM MÔ TÔ PHÂN KHỐI LỚN CAO CẤP
> **Môn học:** SOF309 – Kiểm thử nâng cao cùng AI  
> **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)  
> **QA Lead / Sinh viên thực hiện:** Tạ Minh Hoàng (MSSV: TS02696 | Lớp: SD21307)  
> **Phiên bản:** 3.0 (Cập nhật đồng bộ hoàn chỉnh từ Tuần 1 đến Tuần 4)  
> **Kỹ thuật thiết kế:** Phân vùng tương đương (EP), Phân tích giá trị biên (BVA), Parameterized Testing, Exception Testing, Data-Driven (`@DataProvider`), Groups & Dependencies (`dependsOnMethods`), `ITestListener` Screenshot.  
> **Khung kiểm thử:** JUnit 5 (Y3) | JUnit 4 (Lab 2) | Selenium WebDriver 4 POM & TestNG 7.10.2 (Y4).

---

## 📊 TỔNG QUAN PHÂN BỔ KỊCH BẢN KIỂM THỬ

| Phần | Phạm vi & Công cụ | Class / Suite thực thi | Tổng lượt chạy | Kết quả |
| :---: | :--- | :--- | :---: | :---: |
| **Phần I** | Unit Test Controller Backend (**JUnit 5 - Tuần 2**) | `AuthControllerTest`, `CartControllerTest`, `ProductControllerTest`, `SampleControllerTest` | 55 tests | **100% Pass** |
| **Phần II** | Kiểm thử Đơn vị & Test Suite (**JUnit 4 - Lab 2**) | `MathFuncTest`, `SuiteTest1/2`, `JunitAnnotationsExample`, `DiemHocSinhTest`, `XetHocLucTest` | 27 tests | **100% Pass** *(1 `@Ignore`)* |
| **Phần III** | Automation UI (**Selenium POM + TestNG - Tuần 3 & 4**) | `LoginTest`, `CrudTest`, `TestListener` (`testng.xml`) | 10 tests | **100% Pass** |
| **Phần IV** | Kịch bản kiểm thử Giao diện Mở rộng (UI Functional) | Catalog, Wishlist, Cart, VietQR Modal, Mini Game 3x3, Theme | 17 cases | **Đã đặc tả** |

---

## 📌 PHẦN I. TEST CASES KIỂM THỬ CONTROLLER BACKEND (JUNIT 5 - TUẦN 2 / Y3)

### 1.1. Phân hệ Xác thực & Đăng ký Tài khoản (`AuthControllerTest`)

| Test Case ID | Hàm kiểm thử | Kỹ thuật | Loại | Mô tả mục tiêu kiểm thử | Dữ liệu kiểm thử (Test Data) | Các bước thực hiện | Kết quả mong đợi (Expected) | Trạng thái |
| :---: | :--- | :---: | :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_CTRL_AUTH_01** | `authenticate()` | EP | Positive | Đăng nhập thành công với tài khoản quản trị mặc định | `user = "admin@gmail.com"`<br>`pass = "123456"` | 1. Gọi `authController.authenticate(user, pass)`<br>2. Kiểm tra giá trị boolean | Trả về `true`, xác thực hợp lệ | **Pass** |
| **TC_CTRL_AUTH_02** | `authenticate()` | EP | Negative | Đăng nhập thất bại khi nhập sai mật khẩu | `user = "admin@gmail.com"`<br>`pass = "mat_khau_sai_123"` | 1. Gọi `authController.authenticate(user, pass)`<br>2. Kiểm tra kết quả | Trả về `false`, từ chối đăng nhập | **Pass** |
| **TC_CTRL_AUTH_03** | `authenticate()` | EP | Negative | Đăng nhập thất bại khi tài khoản chưa đăng ký | `user = "chuadangky@domain.com"`<br>`pass = "123456"` | 1. Gọi `authController.authenticate(user, pass)`<br>2. So sánh kết quả | Trả về `false`, từ chối đăng nhập | **Pass** |
| **TC_CTRL_AUTH_04** | `validateRegister()` | EP / BVA | Parameterized | Kiểm tra validation form đăng ký bằng `@ParameterizedTest` + `@CsvSource` | • `'', 'password123'` $\rightarrow$ `false`<br>• `'user', 'password123'` $\rightarrow$ `false`<br>• `'validUser', '123'` $\rightarrow$ `false`<br>• `'validUser', 'Pass@1234'` $\rightarrow$ `true` | 1. Chạy `@ParameterizedTest` qua `@CsvSource`<br>2. Gọi `validateRegister(username, password)`<br>3. `assertEquals(expected, actual)` | Khớp chính xác kết quả hợp lệ / không hợp lệ của cả 4 bộ dữ liệu biên | **Pass** |
| **TC_CTRL_AUTH_05** | `register()` | BVA | Parameterized | Kiểm tra biên độ dài mật khẩu $[8, 32]$ ký tự | • 7 ký tự (`Min - 1`) $\rightarrow$ `false`<br>• 8 ký tự (`Min`) $\rightarrow$ `true`<br>• 32 ký tự (`Max`) $\rightarrow$ `true`<br>• 33 ký tự (`Max + 1`) $\rightarrow$ `false` | 1. Nạp 4 mốc biên qua `@CsvSource`<br>2. Gọi `register(...)`<br>3. `assertEquals()` | 7 và 33 ký tự trả về `false`; 8 và 32 ký tự trả về `true` | **Pass** |
| **TC_CTRL_AUTH_06** | `register()` | EP | Parameterized | Phân vùng tương đương định dạng Email chuẩn RFC | • `'hoangtm@fpt.edu.vn'` $\rightarrow$ `true`<br>• `'user.name+tag@gmail.com'` $\rightarrow$ `true`<br>• `'hoangfpt.edu.vn'` (thiếu `@`) $\rightarrow$ `false`<br>• `'hoang@'`, `'@domain.com'`, `''` $\rightarrow$ `false` | 1. Chạy lặp `@CsvSource`<br>2. Gọi `register(...)`<br>3. So sánh kết quả | Chỉ các email đúng chuẩn RFC trả về `true` | **Pass** |
| **TC_CTRL_AUTH_07** | `register()` | EP / BVA | Parameterized | Kiểm tra số điện thoại 10 chữ số đầu số Việt Nam (`03, 05, 07, 08, 09`) | • 9 số (`'090123456'`) $\rightarrow$ `false`<br>• 10 số hợp lệ (`'0901234567'`, `'038...'`) $\rightarrow$ `true`<br>• 11 số (`'09012345678'`) $\rightarrow$ `false`<br>• Đầu số lạ `'0123456789'`, chứa chữ `'090abc1234'` $\rightarrow$ `false` | 1. Chạy lặp `@CsvSource`<br>2. Kiểm tra Regex SĐT<br>3. `assertEquals()` | Chỉ SĐT đúng 10 số thuộc đầu số hợp lệ trả về `true` | **Pass** |
| **TC_CTRL_AUTH_08** | `registerExistingAccount()` | EP | Negative (Exception) | Ném `DuplicateUserException` khi đăng ký tài khoản đã tồn tại | `username = "admin"` | 1. Gọi `registerExistingAccount("admin")`<br>2. Kiểm tra bằng `assertThrows(DuplicateUserException.class)` | Ném chính xác `DuplicateUserException` | **Pass** |
| **TC_CTRL_AUTH_09** | `register()` | BVA | Negative (Exception) | Ném `IllegalArgumentException` khi họ tên rỗng hoặc $< 2$ ký tự | `name = ""` hoặc `name = "A"` | 1. Truyền họ tên vi phạm độ dài biên<br>2. Dùng `assertThrows(IllegalArgumentException.class)` | Ném chính xác `IllegalArgumentException` | **Pass** |
| **TC_CTRL_AUTH_10** | `authenticate()` | Non-Functional | Timeout | Kiểm tra thời gian xác thực hoàn tất dưới 2 giây | `user = "admin@gmail.com"`<br>`pass = "123456"` | 1. Gắn `@Timeout(value = 2, unit = TimeUnit.SECONDS)`<br>2. Gọi `authenticate(...)` | Hoàn tất dưới `2000ms`, không bị treo vòng lặp | **Pass** |

---

### 1.2. Phân hệ Giỏ Hàng & Mã Giảm Giá (`CartControllerTest`)

| Test Case ID | Hàm kiểm thử | Kỹ thuật | Loại | Mô tả mục tiêu kiểm thử | Dữ liệu kiểm thử (Test Data) | Các bước thực hiện | Kết quả mong đợi (Expected) | Trạng thái |
| :---: | :--- | :---: | :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_CTRL_CART_01** | `addItem()` | EP | Positive | Thêm sản phẩm hợp lệ vào giỏ với số lượng $> 0$ | `productId = 1L`, `quantity = 1` | 1. Khởi tạo giỏ rỗng<br>2. Gọi `addItem(1L, 1)`<br>3. Kiểm tra kích thước giỏ | Giỏ có 1 sản phẩm ID = 1, `quantity = 1` | **Pass** |
| **TC_CTRL_CART_02** | `addItem()` | EP | Positive | Thêm sản phẩm đã tồn tại trong giỏ sẽ cộng dồn số lượng | `productId = 1L`, thêm `qty = 1` rồi `qty = 2` | 1. Thêm 2 lần cùng 1 sản phẩm<br>2. Kiểm tra số lượng | Vẫn 1 mặt hàng trong giỏ, tổng `quantity = 3` | **Pass** |
| **TC_CTRL_CART_03** | `addItem()` | BVA | Parameterized (Exception) | Ném `InvalidQuantityException` khi thêm số lượng $\le 0$ | `quantity = 0`, `-1`, `-5` | 1. Chạy `@ParameterizedTest` qua `@CsvSource`<br>2. Dùng `assertThrows(InvalidQuantityException.class)` | Ném `InvalidQuantityException`, không thêm vào giỏ | **Pass** |
| **TC_CTRL_CART_04** | `addItem()` | EP | Negative (Exception) | Ném `ProductNotFoundException` khi ID sản phẩm không tồn tại | `productId = 99999L`, `quantity = 1` | 1. Gọi `addItem(99999L, 1)`<br>2. Bắt bằng `assertThrows()` | Ném chính xác `ProductNotFoundException` | **Pass** |
| **TC_CTRL_CART_05** | `calculateSubtotal()` | EP | Positive | Tính đúng tổng tạm tính cho nhiều mặt hàng | • Xe 1: 949.000.000đ (`qty = 1`)<br>• Xe 2: 729.000.000đ (`qty = 2`) | 1. Thêm 2 xe vào giỏ<br>2. Gọi `calculateSubtotal()` | Trả về chính xác `2.407.000.000` VNĐ | **Pass** |
| **TC_CTRL_CART_06** | `applyCoupon()` | EP | Positive | Áp dụng mã `MOTO10` giảm 10% (hỗ trợ trim/không phân biệt hoa thường) | `code = "MOTO10"`, `"moto10"`, `"  MOTO10  "`<br>`subtotal = 1.000.000.000` | 1. Gọi `applyCoupon(code, subtotal)`<br>2. Kiểm tra chiết khấu & tổng tiền | Chiết khấu `100.000.000` VNĐ; tổng thanh toán `900.000.000` VNĐ | **Pass** |
| **TC_CTRL_CART_07** | `applyCoupon()` | EP | Negative (Exception) | Ném `InvalidCouponException` khi nhập mã giảm giá sai | `code = "DISCOUNT50"` / `"MOTO20"` | 1. Gọi `applyCoupon(code, subtotal)`<br>2. Bắt bằng `assertThrows()` | Ném chính xác `InvalidCouponException` | **Pass** |
| **TC_CTRL_CART_08** | `updateQuantity()` | BVA | Positive | Giảm số lượng về biên `0` tự động xóa sản phẩm khỏi giỏ | `productId = 1L`, `qty = 1`, `delta = -1` | 1. Thêm sản phẩm số lượng 1<br>2. Gọi `updateQuantity(1L, -1)` | Sản phẩm bị gỡ khỏi giỏ, `getItemCount() == 0` | **Pass** |
| **TC_CTRL_CART_09** | `setQuantity()` / `clearCart()` | BVA / EP | Positive | Đặt số lượng $\le 0$ tự xóa món; xóa toàn bộ giỏ hàng về 0 | `quantity = 0` và `clearCart()` | 1. Gọi `setQuantity(1L, 0)`<br>2. Gọi `clearCart()` | Giỏ hàng rỗng hoàn toàn, `subtotal = 0` | **Pass** |

---

### 1.3. Phân hệ Danh mục & Lọc Sản phẩm (`ProductControllerTest`)

| Test Case ID | Hàm kiểm thử | Kỹ thuật | Loại | Mô tả mục tiêu kiểm thử | Dữ liệu kiểm thử (Test Data) | Các bước thực hiện | Kết quả mong đợi (Expected) | Trạng thái |
| :---: | :--- | :---: | :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_CTRL_PROD_01** | `filterByCategory()` | EP | Positive | Lọc danh sách xe theo phân khúc `Sportbike` | `category = "Sportbike"` | 1. Gọi `filterByCategory("Sportbike")`<br>2. Duyệt từng phần tử kết quả | Danh sách không rỗng; 100% xe trả về có `category == "Sportbike"` | **Pass** |
| **TC_CTRL_PROD_02** | `filterByBrand()` | EP | Positive | Lọc danh sách xe theo thương hiệu `BMW` | `brand = "BMW"` | 1. Gọi `filterByBrand("BMW")`<br>2. Kiểm tra thuộc tính `brand` | 100% xe trả về thuộc hãng `BMW` | **Pass** |
| **TC_CTRL_PROD_03** | `searchByName()` | EP | Positive | Tìm kiếm xe không phân biệt hoa thường theo từ khóa con | `keyword = "bmw s1000rr"` | 1. Gọi `searchByName("bmw s1000rr")`<br>2. Kiểm tra kết quả | Trả về đúng 1 xe `"BMW S1000RR 2024"` | **Pass** |
| **TC_CTRL_PROD_04** | `searchByName()` | EP | Negative | Tìm kiếm từ khóa không tồn tại trả về danh sách rỗng | `keyword = "Xe May Dien Khong Co"` | 1. Gọi `searchByName(keyword)` | Trả về danh sách rỗng (`isEmpty() == true`) | **Pass** |
| **TC_CTRL_PROD_05** | `sortProducts()` | EP | Parameterized | Sắp xếp giá tăng dần (`asc`) và giảm dần (`desc`) | `'asc'`, `'desc'` | 1. Chạy `@ParameterizedTest` qua `@CsvSource`<br>2. Kiểm tra tính đơn điệu giá | `asc`: $Price_i \le Price_{i+1}$; `desc`: $Price_i \ge Price_{i+1}$ | **Pass** |
| **TC_CTRL_PROD_06** | `findById()` | EP | Pos / Neg | Tìm xe theo ID hợp lệ và ID không tồn tại | `id = 1L` và `id = 9999L` | 1. Gọi `findById(1L)`<br>2. Gọi `findById(9999L)` | `1L` trả về `BMW S1000RR 2024`; `9999L` trả về `Optional.empty()` | **Pass** |

---

## 📌 PHẦN II. TEST CASES THỰC HÀNH NỀN TẢNG (JUNIT 4 - LAB 2 KẾ THỪA)

### 2.1. Bài 1: Kiểm thử Toán học (`MathFuncTest`)

| Test Case ID | Hàm kiểm thử | Kỹ thuật | Loại | Mô tả mục tiêu kiểm thử | Dữ liệu đầu vào | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :---: | :---: | :--- | :--- | :--- | :---: |
| **TC_LAB2_B1_01** | `factorial()` | BVA | Negative (Exception) | Ném `IllegalArgumentException` khi $N < 0$ | `number = -1` | Ném `IllegalArgumentException` | **Pass** |
| **TC_LAB2_B1_02** | `factorial()` | BVA | Positive | Tính giai thừa tại biên $N = 0$ | `number = 0` | Trả về `1` | **Pass** |
| **TC_LAB2_B1_03** | `factorial()` | EP | Positive | Tính giai thừa số nguyên dương | `number = 5` | Trả về `120` | **Pass** |
| **TC_LAB2_B1_04** | `plus()` | EP | Ignored (`@Ignore`) | Minh họa bỏ qua ca kiểm thử phép cộng theo đề Lab 2 | `num1 = 1, num2 = 1` | Được đánh dấu `@Ignore` (Skipped chủ động) | **Skipped** |

---

### 2.2. Bài 2: Kiểm thử Test Suite (`SuiteTest1`, `SuiteTest2`, `JunitTest`)

| Test Case ID | Lớp kiểm thử | Mô tả kịch bản | Dữ liệu đầu vào | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_LAB2_B2_01** | `SuiteTest1` | In và kiểm tra thông điệp cơ bản `printMessage()` | `message = "Fpoly"` | Trả về đúng `"Fpoly"` | **Pass** |
| **TC_LAB2_B2_02** | `SuiteTest1` | In và kiểm tra thông điệp chào `printHiMessage()` | `message = "Fpoly"` | Trả về đúng `"Hi!Fpoly"` | **Pass** |
| **TC_LAB2_B2_03** | `SuiteTest2` | Kiểm tra chuỗi thông điệp trong Test Class thứ 2 | `message = "Y"` | In `"Suite Test 1 is successful Y"`, assert thành công | **Pass** |
| **TC_LAB2_B2_04** | `JunitTest` / `SuiteRunner` | Gom nhóm chạy cả `SuiteTest1` & `SuiteTest2` bằng `@RunWith(Suite.class)` | `JunitTest.class` | Chạy đủ 3 tests, `Result == true` | **Pass** |

---

### 2.3. Bài 3: Vòng đời Annotations (`JunitAnnotationsExample`)

| Test Case ID | Annotation | Mô tả kiểm thử | Hành vi mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :---: |
| **TC_LAB2_B3_01** | `@BeforeClass` / `@AfterClass` | Chạy duy nhất 1 lần trước và sau toàn bộ class | Khởi tạo và dọn dẹp tài nguyên dùng chung đúng thứ tự | **Pass** |
| **TC_LAB2_B3_02** | `@Before` / `@After` | Chạy lặp trước và sau từng `@Test` method | Thiết lập và reset trạng thái sạch cho mỗi test | **Pass** |
| **TC_LAB2_B3_03** | `@Test` / `@Ignore` | Phân biệt test thực thi và test tạm bỏ qua | `@Test` chạy bình thường; `@Ignore` không thực thi | **Pass** |

---

### 2.4. Bài 4: Điểm Học Sinh & Xếp Loại Học Lực (`DiemHocSinhTest` & `XetHocLucTest`)

#### A. Tính Điểm Trung Bình (`DiemHocSinhTest`) — Công thức: $\text{ĐTB} = \frac{\text{Toán} \times 2 + \text{Văn} \times 2 + \text{Anh}}{5}$

| Test Case ID | Kỹ thuật | Loại | Dữ liệu đầu vào (Toán, Văn, Anh) | Điểm TB kỳ vọng | Kết quả mong đợi | Trạng thái |
| :---: | :---: | :---: | :--- | :---: | :--- | :---: |
| **TC_LAB2_B4_DHS_01** | EP | Positive | `toan = 8.0, van = 7.0, anh = 9.0` | `7.8` | Trả về `7.8` (sai số $\pm 0.001$) | **Pass** |
| **TC_LAB2_B4_DHS_02** | BVA | Positive | `toan = 0.0, van = 0.0, anh = 0.0` | `0.0` | Trả về `0.0` (biên dưới) | **Pass** |
| **TC_LAB2_B4_DHS_03** | BVA | Positive | `toan = 10.0, van = 10.0, anh = 10.0` | `10.0` | Trả về `10.0` (biên trên) | **Pass** |
| **TC_LAB2_B4_DHS_04** | BVA | Negative (Exception) | `toan = -1.0, van = 8.0, anh = 7.0` | Ngoại lệ | Ném `IllegalArgumentException` | **Pass** |
| **TC_LAB2_B4_DHS_05** | BVA | Negative (Exception) | `toan = 8.0, van = 11.0, anh = 7.0` | Ngoại lệ | Ném `IllegalArgumentException` | **Pass** |

#### B. Xếp Loại Học Lực (`XetHocLucTest` — 15 ca EP & BVA)

| Test Case ID | Kỹ thuật | Điểm TB đầu vào | Xếp loại kỳ vọng | Ý nghĩa điểm kiểm thử | Trạng thái |
| :---: | :---: | :---: | :---: | :--- | :---: |
| **TC_LAB2_B4_XHL_01 – 03** | EP / BVA | `9.0`, `9.5`, `10.0` | `"Xuất sắc"` | Biên dưới `9.0`, giữa vùng `9.5`, biên trên `10.0` | **Pass** |
| **TC_LAB2_B4_XHL_04 – 06** | EP / BVA | `8.0`, `8.5`, `8.9` | `"Giỏi"` | Biên dưới `8.0`, giữa vùng `8.5`, sát ngưỡng trên `8.9` | **Pass** |
| **TC_LAB2_B4_XHL_07 – 09** | EP / BVA | `6.5`, `7.0`, `7.9` | `"Khá"` | Biên dưới `6.5`, giữa vùng `7.0`, sát ngưỡng trên `7.9` | **Pass** |
| **TC_LAB2_B4_XHL_10 – 12** | EP / BVA | `5.0`, `5.5`, `6.4` | `"Trung bình"` | Biên dưới `5.0`, giữa vùng `5.5`, sát ngưỡng trên `6.4` | **Pass** |
| **TC_LAB2_B4_XHL_13 – 14** | BVA | `0.0`, `4.9` | `"Yếu"` | Biên tối thiểu `0.0`, sát ngưỡng trên `4.9` | **Pass** |
| **TC_LAB2_B4_XHL_15** | BVA (Exception) | `-0.1` và `10.1` | Ngoại lệ | Ném `IllegalArgumentException("Diem trung binh khong hop le")` | **Pass** |

---

## 📌 PHẦN III. TEST CASES TỰ ĐỘNG HÓA GIAO DIỆN SELENIUM POM & TESTNG (TUẦN 3 & 4 / Y4)

*Kiến trúc chuẩn Page Object Model (tách biệt hoàn toàn `pages/` và `tests/`), 100% `WebDriverWait` (không dùng `Thread.sleep()`), điều phối bằng `testng.xml`.*

### 3.1. Phân hệ Xác thực Data-Driven (`LoginTest` — `LoginPage` & `RegisterPage`)

| Test Case ID | Method & Page Object | Group | Kỹ thuật | Dữ liệu đầu vào (Input Data) | Các bước thực hiện Selenium | Kết quả mong đợi (Assert) | Trạng thái |
| :---: | :--- | :---: | :---: | :--- | :--- | :--- | :---: |
| **TC_UI_AUTH_01** | `testLoginDataDriven` (1)<br>`LoginPage` | `smoke` | `@DataProvider("loginAccounts")` | `user = "admin@gmail.com"`<br>`pass = "123456"`<br>`expected = true` | 1. Mở `http://127.0.0.1:8080`<br>2. Click `#btn-open-auth`<br>3. Gọi `loginPage.login(user, pass)` | URL chứa `#home-page`; `isLoggedIn() == true`; Header hiển thị `"Nguyễn Văn Admin"` | **Pass** |
| **TC_UI_AUTH_02** | `testLoginDataDriven` (2)<br>`LoginPage` | `smoke` | `@DataProvider("loginAccounts")` | `user = "admin"`<br>`pass = "123456"`<br>`expected = true` | 1. Mở trang Đăng Nhập<br>2. Gọi `loginPage.login("admin", "123456")` | URL chuyển về `#home-page`; Header hiển thị trạng thái đã đăng nhập | **Pass** |
| **TC_UI_AUTH_03** | `testLoginDataDriven` (3)<br>`LoginPage` | `smoke` | `@DataProvider("loginAccounts")` | `user = "admin@gmail.com"`<br>`pass = "wrongPass"`<br>`expected = false` | 1. Mở trang Đăng Nhập<br>2. Nhập sai mật khẩu và Submit | Hiển thị `#login-error-msg` chứa `"Tài khoản hoặc mật khẩu không chính xác"`; URL giữ nguyên `#auth-page` | **Pass** |
| **TC_UI_AUTH_04** | `testLoginDataDriven` (4)<br>`LoginPage` | `smoke` | `@DataProvider("loginAccounts")` | `user = "lockedUser"`<br>`pass = "123456"`<br>`expected = false` | 1. Mở trang Đăng Nhập<br>2. Nhập tài khoản không hợp lệ và Submit | Hiển thị thông báo lỗi xác thực; giữ nguyên trang `#auth-page` | **Pass** |
| **TC_UI_AUTH_05** | `testRegisterNewAccountSuccessUI`<br>`RegisterPage` | `regression` | POM / EP | • Tên: `"Tạ Minh Hoàng"`<br>• Email: `"hoang.testng@fpt.edu.vn"`<br>• SĐT: `"0987654321"`<br>• Pass: `"Pass@1234"` | 1. Click `#btn-open-auth` $\rightarrow$ tab `#tab-register`<br>2. Gọi `registerPage.register(...)` | URL chuyển về `#home-page`; Header hiển thị `"Hi, Tạ Minh Hoàng"` | **Pass** |
| **TC_UI_AUTH_06** | `testLoginErrorValidationUI`<br>`LoginPage` | `regression` | Validation / Demo Fail | `user = "invalid_user@gmail.com"`<br>`pass = "wrong123"` | 1. Mở trang Đăng Nhập<br>2. Đăng nhập sai & kiểm tra thông báo lỗi | Hiển thị đúng thông báo lỗi xác thực (khi bật `-DsimulateFailure=true` sẽ kích hoạt chụp ảnh lỗi) | **Pass** |

---

### 3.2. Phân hệ Quản lý Sản phẩm CRUD (`CrudTest` — `ProductPage`)

| Test Case ID | Method & Page Object | Group | Phụ thuộc (`dependsOnMethods`) | Dữ liệu đầu vào (Input Data) | Các bước thực hiện Selenium | Kết quả mong đợi (Assert) | Trạng thái |
| :---: | :--- | :---: | :---: | :--- | :--- | :--- | :---: |
| **TC_UI_CRUD_01** | `testDisplayProductList`<br>`ProductPage` | `smoke` | *(Không — Priority 1)* | Dữ liệu kho xe mặc định | 1. Click `#nav-manage-products`<br>2. Đếm số dòng `#product-table-body tr` | Bảng hiển thị $\ge 8$ xe mô tô; có xe `"BMW S1000RR 2024"` | **Pass** |
| **TC_UI_CRUD_02** | `testCreateProductSuccess`<br>`ProductPage` | `smoke` | *(Không — Priority 2)* | • Tên: `"Ducati Panigale V4 R 2025"`<br>• Hãng: `Ducati`, Dòng: `Sportbike`<br>• Giá: `1350000000`, CC: `998 cc`, Năm: `2025` | 1. Điền form `#form-product`<br>2. Click `#btn-save-product`<br>3. Đọc `#product-alert-msg` & bảng dữ liệu | Thông báo chứa `"Thêm sản phẩm"` + `"thành công"`; số dòng bảng tăng +1; tên xe mới xuất hiện trong bảng | **Pass** |
| **TC_UI_CRUD_03** | `testUpdateProduct`<br>`ProductPage` | `regression` | `testCreateProductSuccess` | • Đổi tên thành: `"Ducati Panigale V4 R Special"`<br>• Đổi giá: `1490000000` | 1. Click nút **Sửa** của dòng `"Ducati Panigale V4 R 2025"`<br>2. Cập nhật tên, giá & bấm Lưu | Thông báo chứa `"Cập nhật sản phẩm"` + `"thành công"`; tên mới hiển thị trong bảng | **Pass** |
| **TC_UI_CRUD_04** | `testDeleteProduct`<br>`ProductPage` | `regression` | `testCreateProductSuccess`, `testUpdateProduct` | Tên xe cần xóa: `"Ducati Panigale V4 R Special"` | 1. Click nút **Xóa** trên dòng xe vừa sửa<br>2. Kiểm tra thông báo & đếm lại bảng | Thông báo chứa `"Xóa sản phẩm"` + `"thành công"`; số dòng giảm -1; xe biến mất khỏi bảng | **Pass** |

---

### 3.3. Phân hệ Listener & Chụp ảnh màn hình tự động (`TestListener`)

| Test Case ID | Thành phần | Sự kiện TestNG | Kịch bản kiểm chứng | Lệnh thực thi | Kết quả mong đợi & Bằng chứng | Trạng thái |
| :---: | :--- | :---: | :--- | :--- | :--- | :---: |
| **TC_UI_LISTENER_01** | `TestListener` + `DriverManager` | `onTestFailure()` | Tự động chụp ảnh màn hình trình duyệt Chrome khi kịch bản test bị Fail | `mvn test -DsimulateFailure=true` | Tự động tạo thư mục `screenshots/` và lưu file ảnh PNG thực tế (`screenshots/testLoginErrorValidationUI_20261202_140343_571.png`) | **Pass** |
| **TC_UI_LISTENER_02** | `testng.xml` + `pom.xml` | Group Filter & Headless | Chạy lọc riêng nhóm `smoke` ở chế độ không giao diện chuẩn bị cho CI/CD | `mvn test -Dgroups=smoke -Dheadless=true` | Chỉ chạy đúng 6 ca `smoke` (4 Login + 2 CRUD), bỏ qua `regression`, đạt 6/6 Pass | **Pass** |

---

## 📌 PHẦN IV. KỊCH BẢN KIỂM THỬ GIAO DIỆN MỞ RỘNG (UI FUNCTIONAL SPECS)

### 4.1. Phân hệ Tìm kiếm, Lọc & Chi tiết Xe (`#catalog-page`, `#detail-page`)

| Test Case ID | Màn hình | Loại | Kịch bản kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi trên DOM |
| :---: | :--- | :---: | :--- | :--- | :--- | :--- |
| **TC_UI_CAT_01** | Catalog | Positive | Tìm kiếm xe mô tô theo từ khóa có kết quả | `"BMW"` | 1. Mở `#catalog-page`<br>2. Nhập `"BMW"` vào `#filter-search` | Tất cả card tại `#catalog-grid` đều chứa chữ `"BMW"` |
| **TC_UI_CAT_02** | Catalog | Negative | Tìm kiếm với từ khóa không tồn tại | `"Xe Dap Dien Martin"` | 1. Nhập từ khóa lạ vào `#filter-search` | Hiển thị `"Không tìm thấy xe phù hợp."` tại `#catalog-grid` |
| **TC_UI_CAT_03** | Catalog | Positive | Lọc kết hợp: Hãng `Kawasaki` VÀ Dòng `Sportbike` | Category: `Sportbike`<br>Brand: `Kawasaki` | 1. Chọn `#filter-category` = `Sportbike`<br>2. Chọn `#filter-brand` = `Kawasaki` | Hiển thị chính xác mẫu xe `"Kawasaki Ninja ZX-10R"` |
| **TC_UI_CAT_04** | Catalog | Positive | Sắp xếp giá từ Thấp đến Cao (`asc`) | Select `#filter-sort` = `"asc"` | 1. Chọn sắp xếp tăng dần<br>2. Đọc giá sản phẩm liên tiếp | Giá sản phẩm trước $\le$ giá sản phẩm sau |
| **TC_UI_CAT_05** | Detail | Positive | Nhấp card xe mở trang Chi tiết thông số kỹ thuật | Card xe ID = 1 | 1. Bấm card xe `BMW S1000RR 2024` | Mở `#detail-page`, hiển thị ảnh lớn, giá, CC, ODO, năm SX, hộp số |

---

### 4.2. Phân hệ Yêu thích & Giỏ hàng (`#wishlist-page`, `#cart-page`)

| Test Case ID | Màn hình | Loại | Kịch bản kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi trên DOM |
| :---: | :--- | :---: | :--- | :--- | :--- | :--- |
| **TC_UI_WISH_01** | Wishlist | Positive | Thả tim thêm xe vào danh sách Yêu thích | Sản phẩm ID = 1 | 1. Bấm icon trái tim trên card xe | Tim đổi sang đỏ đặc; badge `#wishlist-badge` tăng lên `1` |
| **TC_UI_WISH_02** | Wishlist | Positive | Xóa tất cả danh sách Yêu thích | Đang ở `#wishlist-page` | 1. Bấm `#clear-wishlist-btn` | Hiển thị `#wishlist-empty-msg`; `#wishlist-badge` về `0` |
| **TC_UI_CART_01** | Cart | Positive | Thêm xe vào giỏ và tăng số lượng (`+`) | Sản phẩm ID = 1 | 1. Bấm nút giỏ hàng trên card<br>2. Mở `#cart-page`, bấm `+` | Badge `#cart-badge` cập nhật; số lượng tăng lên `2`, `#summary-subtotal` nhân đôi |
| **TC_UI_CART_02** | Cart | Boundary (BVA) | Giảm số lượng về `0` (`-`) tự động xóa sản phẩm | Sản phẩm có `qty = 1` | 1. Tại dòng xe có `qty = 1`, bấm `-` | Xe bị gỡ khỏi DOM; hiện `#cart-empty-msg`; badge về `0` |
| **TC_UI_CART_03** | Cart | Positive | Áp dụng mã giảm giá hợp lệ `MOTO10` | `"MOTO10"` | 1. Nhập `"MOTO10"` vào `#coupon-input`<br>2. Bấm `"Áp Dụng"` | `#coupon-msg` báo xanh giảm 10%; `#summary-total` giảm đúng 10% |
| **TC_UI_CART_04** | Cart | Negative | Áp dụng mã giảm giá không hợp lệ | `"SAIMA123"` | 1. Nhập `"SAIMA123"` vào `#coupon-input`<br>2. Bấm `"Áp Dụng"` | `#coupon-msg` báo đỏ `"Mã giảm giá không hợp lệ!"`; giảm giá giữ `-0 VNĐ` |

---

### 4.3. Phân hệ Thanh toán VietQR, Mini Game 3x3 & Giao diện (`#checkout-modal`, `#game-page`)

| Test Case ID | Màn hình | Loại | Kịch bản kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi trên DOM |
| :---: | :--- | :---: | :--- | :--- | :--- | :--- |
| **TC_UI_QR_01** | Checkout Modal | Positive | Mở modal thanh toán VietQR VietinBank | Giỏ hàng có sản phẩm | 1. Bấm `"Đặt Hàng & Thanh Toán QR"` | `#checkout-modal` hiển thị; `#vietqr-image` trỏ `img.vietqr.io` (BIN `970415`); `#qr-memo` dạng `MOTOxxxx` |
| **TC_UI_QR_02** | Checkout Modal | Positive | Đồng hồ đếm ngược 15 phút giữ đơn | Đang mở modal QR | 1. Quan sát `#qr-timer` sau 2 giây | Thời gian đếm lùi đều đặn dạng `14:59`, `14:58`... |
| **TC_UI_QR_03** | Checkout Modal | Positive | Xác nhận chuyển khoản thành công | Đang mở modal QR | 1. Bấm `"Đã Chuyển Khoản Thành Công"` | Đóng modal, làm sạch giỏ hàng, hiện Toast đặt hàng thành công |
| **TC_UI_GAME_01** | Mini Game | Positive | Nhấp trúng Táo 🍎 được cộng 10 điểm | Đang ở `#game-page` | 1. Click ô chứa 🍎 trên ma trận 3x3 | `#game-score` tăng `+10`; hiện Toast `"+10 điểm! 🍎"` |
| **TC_UI_GAME_02** | Mini Game | Negative / BVA | Nhấp trúng Bom 💣 bị trừ 20 điểm | Đang ở `#game-page` | 1. Click ô chứa 💣 trên ma trận 3x3 | Điểm trừ `-20`; ô đổi thành 💥; hiện Toast `"-20 điểm! 💥"` |
| **TC_UI_THEME_01** | Header | Positive | Chuyển đổi chế độ Dark Mode / Light Mode | Mọi trang | 1. Bấm nút `#theme-toggle` trên Header | Thẻ `<html>` toggle class `dark`; icon đổi giữa trăng và mặt trời |
