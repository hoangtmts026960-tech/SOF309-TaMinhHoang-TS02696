# BẢNG KỊCH BẢN KIỂM THỬ CHI TIẾT (TEST CASES)
## DỰ ÁN: MOTO STORE - SHOWROOM MÔ TÔ PHÂN KHỐI LỚN CAO CẤP

- **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7)
- **Sinh viên thực hiện:** Tạ Minh Hoàng | **MSSV:** TS02696 | **Lớp:** SD21307
- **Kỹ thuật thiết kế:** Phân vùng tương đương (EP), Phân tích giá trị biên (BVA), Parameterized Test, Exception Test, Data-Driven (`@DataProvider`), Groups & Dependencies (`dependsOnMethods`), `ITestListener` Screenshot.

---

## BẢNG TỔNG HỢP CÁC PHẦN KIỂM THỬ

| Phần | Nội dung kiểm thử | Công cụ | Số lượng lượt chạy | Kết quả |
| :---: | :--- | :---: | :---: | :---: |
| **Phần 1** | Kiểm thử Controller Backend (Tuần 2 - Y3) | JUnit 5 | 55 tests | Pass 100% |
| **Phần 2** | Kiểm thử Thực hành Nền tảng (Lab 2 - Bài 1, 2, 3, 4) | JUnit 4 | 27 tests | Pass 100% (1 `@Ignore`) |
| **Phần 3** | Kiểm thử Tự động Giao diện POM & Suite (Tuần 3 & 4 - Y4) | Selenium 4 + TestNG | 10 tests | Pass 100% |
| **Phần 4** | Kiểm thử Giao diện Chức năng Mở rộng (Catalog, Cart, VietQR, Game) | UI Functional | 17 cases | Đã đặc tả |

---

## PHẦN 1. JUNIT 5 - KIỂM THỬ CONTROLLER BACKEND (TUẦN 2 - Y3)

### 1.1. Chức năng Đăng nhập (`AuthControllerTest`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_AUTH_01** | Đăng nhập thành công tài khoản Admin mặc định | `user = "admin@gmail.com"`, `pass = "123456"` | Gọi `authController.authenticate(user, pass)` | Trả về `true`, xác thực thành công | **Pass** |
| **TC_AUTH_02** | Đăng nhập thất bại khi sai mật khẩu | `user = "admin@gmail.com"`, `pass = "mat_khau_sai_123"` | Gọi `authController.authenticate(user, pass)` | Trả về `false`, từ chối đăng nhập | **Pass** |
| **TC_AUTH_03** | Đăng nhập thất bại khi tài khoản chưa đăng ký | `user = "chuadangky@domain.com"`, `pass = "123456"` | Gọi `authController.authenticate(user, pass)` | Trả về `false`, từ chối đăng nhập | **Pass** |
| **TC_AUTH_04** | Kiểm tra hiệu năng Timeout khi đăng nhập | `user = "admin@gmail.com"`, `pass = "123456"` | Gắn `@Timeout(2, SECONDS)` và gọi `authenticate()` | Hoàn tất dưới 2 giây, không bị treo | **Pass** |

---

### 1.2. Chức năng Đăng ký & Validation Giá trị biên (`AuthControllerTest`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_REG_01** | Username để trống (BVA - `@ParameterizedTest`) | `username = ""`, `password = "password123"` | Chạy `@CsvSource` gọi `validateRegister()` | Trả về `false` (Username không được trống) | **Pass** |
| **TC_REG_02** | Username dưới 5 ký tự (BVA - Min-1) | `username = "user"`, `password = "password123"` | Chạy `@CsvSource` gọi `validateRegister()` | Trả về `false` (Username phải từ 5-20 ký tự) | **Pass** |
| **TC_REG_03** | Mật khẩu dưới 8 ký tự (BVA) | `username = "validUser"`, `password = "123"` | Chạy `@CsvSource` gọi `validateRegister()` | Trả về `false` (Mật khẩu phải từ 8 ký tự) | **Pass** |
| **TC_REG_04** | Username và mật khẩu hợp lệ (EP) | `username = "validUser"`, `password = "Pass@1234"` | Chạy `@CsvSource` gọi `validateRegister()` | Trả về `true` (Đăng ký hợp lệ) | **Pass** |
| **TC_REG_05** | Mật khẩu 7 ký tự (Biên dưới Min-1) | `password = "1234567"` (7 ký tự) | Gọi `register()` qua `@ParameterizedTest` | Trả về `false` | **Pass** |
| **TC_REG_06** | Mật khẩu 8 ký tự (Biên dưới Min) | `password = "12345678"` (8 ký tự) | Gọi `register()` qua `@ParameterizedTest` | Trả về `true` | **Pass** |
| **TC_REG_07** | Mật khẩu 32 ký tự (Biên trên Max) | `password` độ dài 32 ký tự | Gọi `register()` qua `@ParameterizedTest` | Trả về `true` | **Pass** |
| **TC_REG_08** | Mật khẩu 33 ký tự (Biên trên Max+1) | `password` độ dài 33 ký tự | Gọi `register()` qua `@ParameterizedTest` | Trả về `false` | **Pass** |
| **TC_REG_09** | Email đúng định dạng chuẩn RFC (EP) | `"hoangtm@fpt.edu.vn"`, `"user.name+tag@gmail.com"` | Gọi `register()` qua `@ParameterizedTest` | Trả về `true` | **Pass** |
| **TC_REG_10** | Email sai định dạng (EP) | `"hoangfpt.edu.vn"`, `"hoang@"`, `"@domain.com"`, `""` | Gọi `register()` qua `@ParameterizedTest` | Trả về `false` cho mọi định dạng sai | **Pass** |
| **TC_REG_11** | Số điện thoại hợp lệ 10 số đầu VN (EP/BVA) | `"0901234567"`, `"0381234567"`, `"0771234567"`, `"0851234567"`, `"0561234567"` | Gọi `register()` qua `@ParameterizedTest` | Trả về `true` | **Pass** |
| **TC_REG_12** | Số điện thoại sai độ dài hoặc sai đầu số (BVA) | `"090123456"` (9 số), `"09012345678"` (11 số), `"0123456789"`, `"090abc1234"` | Gọi `register()` qua `@ParameterizedTest` | Trả về `false` | **Pass** |
| **TC_REG_13** | Đăng ký tài khoản đã tồn tại (Exception) | `username = "admin"` | Dùng `assertThrows(DuplicateUserException.class)` gọi `registerExistingAccount("admin")` | Ném ngoại lệ `DuplicateUserException` | **Pass** |
| **TC_REG_14** | Họ tên rỗng hoặc dưới 2 ký tự (Exception) | `name = ""` hoặc `name = "A"` | Dùng `assertThrows(IllegalArgumentException.class)` gọi `register()` | Ném ngoại lệ `IllegalArgumentException` | **Pass** |

---

### 1.3. Chức năng Giỏ hàng & Mã giảm giá (`CartControllerTest`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_CART_01** | Thêm sản phẩm hợp lệ vào giỏ | `productId = 1L`, `quantity = 1` | Gọi `cartController.addItem(1L, 1)` | Giỏ có 1 sản phẩm ID = 1, số lượng = 1 | **Pass** |
| **TC_CART_02** | Thêm sản phẩm đã có trong giỏ | `productId = 1L`, thêm `qty = 1` rồi `qty = 2` | Gọi `addItem()` 2 lần cho cùng ID | Cộng dồn thành 1 dòng với `quantity = 3` | **Pass** |
| **TC_CART_03** | Thêm số lượng ≤ 0 (BVA - Exception) | `quantity = 0`, `-1`, `-5` | Chạy `@ParameterizedTest` + `assertThrows(InvalidQuantityException.class)` | Ném ngoại lệ `InvalidQuantityException` | **Pass** |
| **TC_CART_04** | Thêm mã sản phẩm không tồn tại (Exception) | `productId = 99999L`, `quantity = 1` | Dùng `assertThrows(ProductNotFoundException.class)` | Ném ngoại lệ `ProductNotFoundException` | **Pass** |
| **TC_CART_05** | Tính tổng tạm tính nhiều mặt hàng | Xe 1 (949tr x 1) + Xe 2 (729tr x 2) | Thêm 2 xe rồi gọi `calculateSubtotal()` | Trả về chính xác `2.407.000.000 VNĐ` | **Pass** |
| **TC_CART_06** | Áp dụng mã giảm giá hợp lệ `MOTO10` | `code = "MOTO10"` (hoặc `"moto10"`), `subtotal = 1 tỷ` | Gọi `applyCoupon(code, subtotal)` | Giảm 10% (`100.000.000 VNĐ`), còn `900.000.000 VNĐ` | **Pass** |
| **TC_CART_07** | Áp dụng mã giảm giá sai (Exception) | `code = "DISCOUNT50"`, `subtotal = 1 tỷ` | Dùng `assertThrows(InvalidCouponException.class)` | Ném ngoại lệ `InvalidCouponException` | **Pass** |
| **TC_CART_08** | Giảm số lượng về biên 0 tự xóa món (BVA) | `productId = 1L`, hiện tại `qty = 1`, `delta = -1` | Gọi `updateQuantity(1L, -1)` | Tự động xóa sản phẩm, giỏ về rỗng (`size = 0`) | **Pass** |
| **TC_CART_09** | Xóa toàn bộ giỏ hàng | Giỏ đang chứa sản phẩm | Gọi `clearCart()` | Giỏ rỗng hoàn toàn, tạm tính = `0 VNĐ` | **Pass** |

---

### 1.4. Chức năng Danh mục, Tìm kiếm & Sắp xếp (`ProductControllerTest`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_PROD_01** | Lọc xe theo phân khúc `Sportbike` | `category = "Sportbike"` | Gọi `filterByCategory("Sportbike")` | 100% xe trả về thuộc phân khúc `Sportbike` | **Pass** |
| **TC_PROD_02** | Lọc xe theo hãng `BMW` | `brand = "BMW"` | Gọi `filterByBrand("BMW")` | 100% xe trả về thuộc hãng `BMW` | **Pass** |
| **TC_PROD_03** | Tìm kiếm không phân biệt hoa thường | `keyword = "bmw s1000rr"` | Gọi `searchByName("bmw s1000rr")` | Trả về đúng 1 xe `BMW S1000RR 2024` | **Pass** |
| **TC_PROD_04** | Tìm kiếm từ khóa không tồn tại | `keyword = "Xe May Dien Khong Co"` | Gọi `searchByName(keyword)` | Trả về danh sách rỗng (`size = 0`) | **Pass** |
| **TC_PROD_05** | Sắp xếp giá tăng dần (`asc`) | `sortOrder = "asc"` | Chạy `@ParameterizedTest` gọi `sortProducts("asc")` | Mảng tăng dần: `price[i] ≤ price[i+1]` | **Pass** |
| **TC_PROD_06** | Sắp xếp giá giảm dần (`desc`) | `sortOrder = "desc"` | Chạy `@ParameterizedTest` gọi `sortProducts("desc")` | Mảng giảm dần: `price[i] ≥ price[i+1]` | **Pass** |
| **TC_PROD_07** | Tìm xe theo ID hợp lệ và không tồn tại | `id = 1L` và `id = 9999L` | Gọi `findById(1L)` và `findById(9999L)` | `1L` có kết quả `BMW S1000RR 2024`; `9999L` trả về rỗng | **Pass** |

---

## PHẦN 2. JUNIT 4 - KIỂM THỬ THỰC HÀNH NỀN TẢNG (LAB 2)

### 2.1. Bài 1 - Hàm toán học `MathFunc` (`MathFuncTest`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_L2_B1_01** | Tính giai thừa số âm (BVA - Exception) | `number = -1` | Gọi `math.factorial(-1)` với `expected = IllegalArgumentException.class` | Ném ngoại lệ `IllegalArgumentException` | **Pass** |
| **TC_L2_B1_02** | Tính giai thừa tại biên 0 | `number = 0` | Gọi `math.factorial(0)` | Trả về `1` | **Pass** |
| **TC_L2_B1_03** | Tính giai thừa số nguyên dương | `number = 5` | Gọi `math.factorial(5)` | Trả về `120` | **Pass** |
| **TC_L2_B1_04** | Phép cộng 2 số nguyên (`@Ignore`) | `num1 = 1, num2 = 1` | Gắn `@Ignore` trên `todo()` gọi `math.plus(1, 1)` | Bỏ qua (Skipped chủ động theo đề Lab 2) | **Skipped** |

---

### 2.2. Bài 2 & Bài 3 - Test Suite & Vòng đời Annotations (`JunitTest`, `JunitAnnotationsExample`)

| Mã TC | Tên trường hợp kiểm thử | Lớp kiểm thử | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_L2_B2_01** | In thông điệp cơ bản | `SuiteTest1` | Gọi `junitMessage.printMessage()` với `"Fpoly"` | In và assert khớp chuỗi `"Fpoly"` | **Pass** |
| **TC_L2_B2_02** | In thông điệp chào mừng | `SuiteTest1` | Gọi `junitMessage.printHiMessage()` với `"Fpoly"` | In và assert khớp chuỗi `"Hi!Fpoly"` | **Pass** |
| **TC_L2_B2_03** | Kiểm tra thông điệp Suite 2 | `SuiteTest2` | Gọi `createAndSetName()` với `"Y"` | Assert khớp chuỗi `"Y"` | **Pass** |
| **TC_L2_B2_04** | Chạy gom nhóm Test Suite | `JunitTest` / `SuiteRunner` | Chạy `@RunWith(Suite.class)` gom `SuiteTest1` & `SuiteTest2` | Chạy đủ 3 tests, `Result == true` | **Pass** |
| **TC_L2_B3_01** | Kiểm chứng vòng đời 6 Annotations | `JunitAnnotationsExample` | Chạy `TestRunner` với `@BeforeClass`, `@Before`, `@Test`, `@Ignore`, `@After`, `@AfterClass` | Thực thi đúng thứ tự vòng đời chuẩn JUnit 4 | **Pass** |

---

### 2.3. Bài 4 - Tính Điểm Trung Bình & Xếp Loại Học Lực (`DiemHocSinhTest`, `XetHocLucTest`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_L2_B4_01** | Tính ĐTB hợp lệ (EP) | `Toán = 8.0, Văn = 7.0, Anh = 9.0` | Gọi `tinhDiemTB(8.0, 7.0, 9.0)` | Trả về `7.8` | **Pass** |
| **TC_L2_B4_02** | Tính ĐTB tại biên dưới 0.0 (BVA) | `Toán = 0.0, Văn = 0.0, Anh = 0.0` | Gọi `tinhDiemTB(0.0, 0.0, 0.0)` | Trả về `0.0` | **Pass** |
| **TC_L2_B4_03** | Tính ĐTB tại biên trên 10.0 (BVA) | `Toán = 10.0, Văn = 10.0, Anh = 10.0` | Gọi `tinhDiemTB(10.0, 10.0, 10.0)` | Trả về `10.0` | **Pass** |
| **TC_L2_B4_04** | Tính ĐTB với điểm ngoài `[0, 10]` (Exception) | `Toán = -1.0` hoặc `Văn = 11.0` | Gọi `tinhDiemTB()` với điểm âm / > 10 | Ném `IllegalArgumentException` | **Pass** |
| **TC_L2_B4_05** | Xếp loại Xuất sắc (BVA & EP) | `ĐTB = 9.0`, `9.5`, `10.0` | Gọi `xepLoai(diemTB)` | Trả về `"Xuất sắc"` | **Pass** |
| **TC_L2_B4_06** | Xếp loại Giỏi (BVA & EP) | `ĐTB = 8.0`, `8.5`, `8.9` | Gọi `xepLoai(diemTB)` | Trả về `"Giỏi"` | **Pass** |
| **TC_L2_B4_07** | Xếp loại Khá (BVA & EP) | `ĐTB = 6.5`, `7.0`, `7.9` | Gọi `xepLoai(diemTB)` | Trả về `"Khá"` | **Pass** |
| **TC_L2_B4_08** | Xếp loại Trung bình (BVA & EP) | `ĐTB = 5.0`, `5.5`, `6.4` | Gọi `xepLoai(diemTB)` | Trả về `"Trung bình"` | **Pass** |
| **TC_L2_B4_09** | Xếp loại Yếu (BVA) | `ĐTB = 0.0`, `4.9` | Gọi `xepLoai(diemTB)` | Trả về `"Yếu"` | **Pass** |
| **TC_L2_B4_10** | Xếp loại với ĐTB ngoài `[0, 10]` (Exception) | `ĐTB = -0.1` hoặc `10.1` | Gọi `xepLoai(diemTB)` | Ném `IllegalArgumentException` | **Pass** |

---

## PHẦN 3. SELENIUM POM & TESTNG - KIỂM THỬ TỰ ĐỘNG GIAO DIỆN (TUẦN 3 & 4 - Y4)

### 3.1. Luồng Đăng nhập Data-Driven (`LoginTest` - `@DataProvider("loginAccounts")`, `groups = "smoke"`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện (Selenium POM) | Kết quả mong đợi (Assert) | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_UI_LOGIN_01** | Đăng nhập thành công bằng Email Admin | `user = "admin@gmail.com"`, `pass = "123456"` | Gọi `loginPage.openLoginPage()` → `loginPage.login(user, pass)` | URL chứa `#home-page`; Header hiển thị `Hi, Nguyễn Văn Admin` | **Pass** |
| **TC_UI_LOGIN_02** | Đăng nhập thành công bằng Username Admin | `user = "admin"`, `pass = "123456"` | Gọi `loginPage.openLoginPage()` → `loginPage.login("admin", "123456")` | URL chứa `#home-page`; `isLoggedIn() == true` | **Pass** |
| **TC_UI_LOGIN_03** | Đăng nhập thất bại do sai mật khẩu | `user = "admin@gmail.com"`, `pass = "wrongPass"` | Gọi `loginPage.openLoginPage()` → `loginPage.login(user, pass)` | Hiện `#login-error-msg` báo sai tài khoản/mật khẩu; giữ nguyên `#auth-page` | **Pass** |
| **TC_UI_LOGIN_04** | Đăng nhập thất bại với tài khoản khóa/lạ | `user = "lockedUser"`, `pass = "123456"` | Gọi `loginPage.openLoginPage()` → `loginPage.login(user, pass)` | Hiện `#login-error-msg` báo lỗi; giữ nguyên `#auth-page` | **Pass** |

---

### 3.2. Luồng Đăng ký & Kiểm tra thông báo lỗi (`LoginTest` - `groups = "regression"`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện (Selenium POM) | Kết quả mong đợi (Assert) | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_UI_REG_01** | Đăng ký tài khoản mới thành công | Tên: `Tạ Minh Hoàng`, Email: `hoang.testng@fpt.edu.vn`, SĐT: `0987654321`, Pass: `Pass@1234` | Gọi `registerPage.openRegisterPage()` → `registerPage.register(...)` | URL chuyển về `#home-page`; Header hiển thị `Hi, Tạ Minh Hoàng` | **Pass** |
| **TC_UI_ERR_01** | Kiểm tra thông báo lỗi form đăng nhập | `user = "invalid_user@gmail.com"`, `pass = "wrong123"` | Mở form đăng nhập, nhập sai và đọc `loginPage.getErrorMessage()` | Hiển thị đúng `"Tài khoản hoặc mật khẩu không chính xác!"` | **Pass** |

---

### 3.3. Luồng Quản lý Sản phẩm CRUD (`CrudTest` - `ProductPage`, `groups` & `dependsOnMethods`)

| Mã TC | Tên trường hợp kiểm thử | Group & Phụ thuộc | Dữ liệu đầu vào | Các bước thực hiện (Selenium POM) | Kết quả mong đợi (Assert) | Trạng thái |
| :---: | :--- | :---: | :--- | :--- | :--- | :---: |
| **TC_UI_CRUD_01** | Hiển thị danh sách xe trong kho | `smoke` (Priority 1) | Dữ liệu kho mặc định | Gọi `productPage.openProductManagementPage()` và kiểm tra bảng | Bảng có ≥ 8 xe và có `BMW S1000RR 2024` | **Pass** |
| **TC_UI_CRUD_02** | Thêm mới 1 xe mô tô vào bảng | `smoke` (Priority 2) | `Ducati Panigale V4 R 2025`, `Ducati`, `Sportbike`, `1350000000`, `998 cc`, `2025` | Gọi `productPage.createProduct(...)` | Hiện thông báo `"Thêm sản phẩm ... thành công!"`; bảng tăng +1 dòng | **Pass** |
| **TC_UI_CRUD_03** | Cập nhật thông tin xe vừa thêm | `regression` (`dependsOnMethods = testCreateProductSuccess`) | Đổi tên thành `Ducati Panigale V4 R Special`, giá `1490000000` | Gọi `productPage.updateProduct(...)` | Hiện thông báo `"Cập nhật sản phẩm ... thành công!"`; tên mới hiện trong bảng | **Pass** |
| **TC_UI_CRUD_04** | Xóa xe sau khi thêm và sửa | `regression` (`dependsOnMethods = testCreateProductSuccess, testUpdateProduct`) | Xe `Ducati Panigale V4 R Special` | Gọi `productPage.deleteProductByName(...)` | Hiện thông báo `"Xóa sản phẩm ... thành công!"`; bảng giảm -1 dòng và xe không còn | **Pass** |

---

### 3.4. Luồng TestNG Suite, Group Filter & Tự động chụp ảnh lỗi (`TestListener`, `testng.xml`)

| Mã TC | Tên trường hợp kiểm thử | Lệnh thực thi | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_NG_01** | Chạy tuần tự toàn bộ `testng.xml` | `mvn test` | Surefire gọi `testng.xml` chạy tuần tự `LoginTest` → `CrudTest` | 10/10 Pass (0 Fail, 0 Skip) - BUILD SUCCESS | **Pass** |
| **TC_NG_02** | Chạy lọc riêng nhóm `smoke` (Headless) | `mvn test -Dgroups=smoke -Dheadless=true` | TestNG lọc chỉ chạy 6 ca gắn nhãn `groups = "smoke"` trên Chrome Headless | 6/6 Pass (4 Login + 2 CRUD Smoke) - BUILD SUCCESS | **Pass** |
| **TC_NG_03** | Tự động chụp ảnh màn hình khi test Fail | `mvn test -DsimulateFailure=true` | Kích hoạt lỗi assert trên `LoginTest` để `TestListener.onTestFailure()` chạy | Tự động tạo ảnh PNG trong `screenshots/` (`testLoginErrorValidationUI_20261202_140343_571.png`) | **Pass** |

---

## PHẦN 4. KỊCH BẢN KIỂM THỬ GIAO DIỆN MỞ RỘNG (UI MOTO STORE)

### 4.1. Tìm kiếm, Lọc & Xem chi tiết Xe (`#catalog-page`, `#detail-page`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_UI_CAT_01** | Tìm kiếm xe theo từ khóa hợp lệ | `"BMW"` | Mở `#catalog-page`, nhập `"BMW"` vào `#filter-search` | Tất cả card hiển thị tại `#catalog-grid` đều chứa `"BMW"` | Đã đặc tả |
| **TC_UI_CAT_02** | Tìm kiếm từ khóa không tồn tại | `"Xe Dap Dien Martin"` | Nhập từ khóa lạ vào `#filter-search` | Hiển thị thông báo `"Không tìm thấy xe phù hợp."` | Đã đặc tả |
| **TC_UI_CAT_03** | Lọc kết hợp Hãng và Dòng xe | Hãng `Kawasaki`, Dòng `Sportbike` | Chọn `#filter-category` và `#filter-brand` | Hiển thị đúng xe `Kawasaki Ninja ZX-10R` | Đã đặc tả |
| **TC_UI_CAT_04** | Sắp xếp giá từ Thấp đến Cao | Select `#filter-sort = "asc"` | Chọn `"Giá: Thấp đến Cao"` | Xe đầu tiên có giá ≤ xe thứ hai | Đã đặc tả |
| **TC_UI_CAT_05** | Mở trang Chi tiết thông số xe | Bấm card xe ID = 1 | Click vào card `BMW S1000RR 2024` | Mở `#detail-page`, hiển thị đủ ảnh, giá, CC, ODO, năm SX | Đã đặc tả |

---

### 4.2. Yêu thích & Giỏ hàng trên giao diện (`#wishlist-page`, `#cart-page`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_UI_WISH_01** | Thêm xe vào danh sách Yêu thích | Sản phẩm ID = 1 | Bấm nút icon trái tim trên card xe | Tim chuyển đỏ đặc; badge `#wishlist-badge` tăng lên `1` | Đã đặc tả |
| **TC_UI_WISH_02** | Xóa tất cả danh sách Yêu thích | Đang ở `#wishlist-page` | Bấm nút `#clear-wishlist-btn` | Hiện `#wishlist-empty-msg`; badge về `0` | Đã đặc tả |
| **TC_UI_CART_01** | Thêm xe vào giỏ và bấm tăng số lượng | Sản phẩm ID = 1 | Bấm icon Giỏ hàng → mở `#cart-page` → bấm `+` | Số lượng tăng lên `2`; `#summary-subtotal` tăng gấp đôi | Đã đặc tả |
| **TC_UI_CART_02** | Giảm số lượng về 0 tự xóa khỏi giỏ (BVA) | Sản phẩm có `qty = 1` | Bấm nút `-` tại dòng sản phẩm | Sản phẩm biến mất; hiện `#cart-empty-msg`; badge về `0` | Đã đặc tả |
| **TC_UI_CART_03** | Áp dụng mã giảm giá hợp lệ `MOTO10` | `"MOTO10"` | Nhập `"MOTO10"` vào `#coupon-input` → bấm `Áp Dụng` | `#coupon-msg` báo xanh giảm 10%; `#summary-total` giảm 10% | Đã đặc tả |
| **TC_UI_CART_04** | Áp dụng mã giảm giá sai | `"SAIMA123"` | Nhập `"SAIMA123"` vào `#coupon-input` → bấm `Áp Dụng` | `#coupon-msg` báo đỏ `"Mã giảm giá không hợp lệ!"` | Đã đặc tả |

---

### 4.3. Thanh toán VietQR, Mini Game 3x3 & Chế độ giao diện (`#checkout-modal`, `#game-page`)

| Mã TC | Tên trường hợp kiểm thử | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC_UI_QR_01** | Mở modal thanh toán VietQR VietinBank | Giỏ có sản phẩm | Bấm `"Đặt Hàng & Thanh Toán QR"` | Mở `#checkout-modal`; ảnh `#vietqr-image` trỏ `img.vietqr.io` (BIN `970415`) | Đã đặc tả |
| **TC_UI_QR_02** | Đồng hồ đếm lùi giữ đơn 15 phút | Đang mở modal QR | Chờ 2 giây, kiểm tra `#qr-timer` | Đồng hồ đếm lùi đều đặn `14:59`, `14:58`... | Đã đặc tả |
| **TC_UI_QR_03** | Xác nhận chuyển khoản thành công | Đang mở modal QR | Bấm `"Đã Chuyển Khoản Thành Công"` | Đóng modal, làm trống giỏ, hiện Toast đặt hàng thành công | Đã đặc tả |
| **TC_UI_GAME_01** | Nhấp trúng Táo trong Mini Game 3x3 | Đang ở `#game-page` | Click ô đang hiện Táo | `#game-score` cộng `+10` điểm; hiện Toast `+10 điểm!` | Đã đặc tả |
| **TC_UI_GAME_02** | Nhấp trúng Bom trong Mini Game 3x3 | Đang ở `#game-page` | Click ô đang hiện Bom | `#game-score` trừ `-20` điểm; hiện Toast `-20 điểm!` | Đã đặc tả |
| **TC_UI_THEME_01** | Chuyển đổi Dark Mode / Light Mode | Mọi màn hình | Bấm nút `#theme-toggle` trên Header | Thẻ `<html>` toggle class `dark`; đổi icon mặt trăng / mặt trời | Đã đặc tả |
