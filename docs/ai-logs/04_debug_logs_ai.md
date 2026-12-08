# Nhật ký AI: Phân Tích Lỗi & Debug Thực Tế Cùng AI (Y6 - Tuần 5)

## 1. Ngữ cảnh & Mục tiêu
* **Dự án:** MOTO STORE - Showroom Siêu Xe Mô Tô Phân Khối Lớn Cao Cấp
* **Sinh viên thực hiện:** Tạ Minh Hoàng (MSSV: TS02696 - Lớp: SD21307)
* **Mục tiêu (Bước 5.3 - Y6):** Ghi nhận đầy đủ các lỗi thực tế (Stack Trace / Exception) gặp phải trong quá trình xây dựng và vận hành khung kiểm thử tự động Selenium + TestNG + Maven, cách gửi log lỗi cho AI phân tích nguyên nhân gốc (Root Cause Analysis) và cách sinh viên tự kiểm chứng, khắc phục triệt để.

---

## 2. Case Debug 1: `TimeoutException` không tìm thấy nút `By.id("btn-open-auth")`

### 2.1. Log lỗi thực tế (Stack Trace)
```text
com.poly.sof309.ui.tests.LoginTest.testLoginDataDriven[admin@gmail.com, 123456, true](1) <<< FAILURE!
org.openqa.selenium.TimeoutException:
Expected condition failed: waiting for element to be clickable: By.id: btn-open-auth
(tried for 10 second(s) with 500 milliseconds interval)
    at com.poly.sof309.ui.pages.LoginPage.openLoginPage(LoginPage.java:35)
    at com.poly.sof309.ui.tests.LoginTest.testLoginDataDriven(LoginTest.java:66)
```

### 2.2. Câu lệnh gửi AI (Prompt)
> "Khi chạy `mvn test`, kịch bản `LoginTest.testLoginDataDriven` bị văng lỗi `TimeoutException: waiting for element to be clickable: By.id: btn-open-auth`. Tôi mở ảnh `TestListener` tự động chụp trong `screenshots/` thì thấy trang chủ MOTO STORE đã hiện nhưng góc trên bên phải chưa có nút Đăng Nhập. Hãy phân tích nguyên nhân gốc và đề xuất cách sửa triệt để."

### 2.3. Phân tích của AI & Cách khắc phục thực tế
* **Nguyên nhân gốc (Root Cause):** Trong `src/main/resources/static/index.html`, hàm `renderAuthSection()` (tạo nút `#btn-open-auth`) được đặt bên trong `window.onload = function() { ... }`. Sự kiện `window.onload` bắt buộc chờ tải xong 100% ảnh Unsplash và CDN ngoài Internet mới chạy. Khi mạng tải ảnh chậm quá 10 giây, DOM không có nút `#btn-open-auth` khiến `WebDriverWait` hết thời gian.
* **Giải pháp đã áp dụng (`commit ec3ab86`):**
  1. Đổi `window.onload` sang `document.addEventListener('DOMContentLoaded', ...)` trong `src/main/resources/static/index.html`.
  2. Chuyển script Tailwind CDN sang `async` và stylesheet FontAwesome/Google Fonts sang không chặn render (`media="print" onload="this.media='all'"`).
* **Kết quả sau sửa:** Nút `#btn-open-auth` xuất hiện dưới `5ms` ngay cả khi mạng chậm; toàn bộ 10 bài test Selenium hoàn tất chỉ trong `10.95s` (Pass 10/10).

---

## 3. Case Debug 2: `TimeoutException: Timed out receiving message from renderer` khi mở `localhost:8080`

### 3.1. Log lỗi thực tế (Stack Trace)
```text
org.openqa.selenium.TimeoutException: timeout: Timed out receiving message from renderer: 29.965
  (Session info: chrome=158.0.8127.88)
Driver info: org.openqa.selenium.chrome.ChromeDriver
Command: [e054c359b4cf16f5ba6de26a17674fae, get {url=http://localhost:8080}]
```

### 3.2. Câu lệnh gửi AI (Prompt)
> "Chạy nhiều test Selenium liên tiếp với `LocalWebServer` (dùng `com.sun.net.httpserver.HttpServer`) trên Windows 11 thì đến phiên Chrome thứ 2-5 bị treo 30 giây báo `Timed out receiving message from renderer`. Kiểm tra `Get-NetTCPConnection` thấy nhiều kết nối `::1:8080 TimeWait`. Hãy hướng dẫn xử lý dứt điểm."

### 3.3. Phân tích của AI & Cách khắc phục thực tế
* **Nguyên nhân gốc:**
  1. `LocalWebServer` dùng `server.setExecutor(null)` (chỉ 1 luồng xử lý) nên các kết nối HTTP/1.1 Keep-Alive cũ từ phiên Chrome trước làm nghẽn yêu cầu mới.
  2. Tên miền `localhost` trên Windows 11 ưu tiên phân giải sang IPv6 `::1` gây trễ khi server bind mặc định.
* **Giải pháp đã áp dụng (`commit 8b7a6f0`):**
  1. Cấu hình `LocalWebServer.java` dùng đa luồng `Executors.newCachedThreadPool()` và bind thẳng địa chỉ IPv4 `127.0.0.1`.
  2. Bổ sung header `Connection: close` trong `WebServerMain.StaticFileHandler`.
  3. Dùng `PageLoadStrategy.EAGER` trong `DriverManager.java`.
* **Kết quả sau sửa:** Mọi phiên Chrome kết nối `http://127.0.0.1:8080` phản hồi tức thì, không còn hiện tượng treo renderer.

---

## 4. Case Debug 3: Surefire bỏ qua `testng.xml` khi chung dự án với JUnit 5

### 4.1. Hiện tượng lỗi
Khi thêm TestNG 7.10.2 vào `pom.xml` đã có sẵn `junit-jupiter`, lệnh `mvn test` in ra:
```text
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
```
và chạy các bài JUnit cũ thay vì chạy `testng.xml`.

### 4.2. Giải pháp đã áp dụng (`commit 8b7a6f0` & `d40d639`)
* Tách 2 Maven Profile sạch trong `pom.xml`:
  * Profile `testng` (`activeByDefault = true`): khai báo tường minh `surefire-testng` + `<suiteXmlFile>testng.xml</suiteXmlFile>` để lệnh `mvn test` và `mvn clean test -Dgroups=smoke` (Tuần 5 CI/CD) chạy chuẩn TestNG.
  * Profile `junit` (`mvn test -Pjunit`): khai báo tường minh `surefire-junit-platform` để chạy toàn bộ 82 test JUnit 5 & Lab 2.
* Bổ sung `<defaultGoal>test</defaultGoal>` trong `<build>` để tránh lỗi `NoGoalSpecifiedException` khi gõ thiếu chữ `test`.

---

## 5. Case Debug 4: Trạng thái phiên SPA không reset giữa các dòng `@DataProvider`

### 5.1. Hiện tượng lỗi
Trong `LoginTest`, sau khi dòng 1 (`admin@gmail.com`) đăng nhập thành công và đổi URL sang `#home-page`, dòng 2 gọi `localStorage.clear()` rồi `driver.get(baseUrl)` nhưng trình duyệt chỉ xóa hash mà không tải lại trang nên biến `currentUser` trong RAM JS vẫn còn giữ phiên cũ.

### 5.2. Giải pháp đã áp dụng
* Trong `LoginTest.resetSession()`, điều hướng tới `driver.get(baseUrl + "/?t=" + System.nanoTime())` để ép trình duyệt tải lại toàn bộ trang sạch sẽ giữa các bộ dữ liệu `@DataProvider`.
* **Kết quả:** Cả 4/4 dòng `@DataProvider("loginAccounts")` chạy độc lập, đạt Pass 100%.
