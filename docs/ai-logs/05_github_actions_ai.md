# Nhật ký AI: Cấu Hình CI/CD Với GitHub Actions & Chrome Headless (Y5 & Y6 - Tuần 5)

## 1. Ngữ cảnh & Mục tiêu
* **Dự án:** MOTO STORE - Showroom Siêu Xe Mô Tô Phân Khối Lớn Cao Cấp
* **Sinh viên thực hiện:** Tạ Minh Hoàng (MSSV: TS02696 - Lớp: SD21307)
* **Mục tiêu Tuần 5 (Y5):**
  * Thiết lập quy trình CI/CD tự động hóa kiểm thử trên **GitHub Actions** chạy mỗi khi `push` hoặc tạo `pull_request` lên nhánh `main`.
  * Chạy Selenium ở chế độ **Chrome Headless (`--headless=new`)** trên máy chủ ảo Ubuntu (`ubuntu-latest`) không có màn hình giao diện.
  * Tự động đóng gói và tải lên báo cáo kiểm thử `target/surefire-reports/` cùng thư mục `screenshots/` dưới tên Artifact **`test-execution-results`**.
  * Đảm bảo tab **Actions** trên GitHub sáng đèn **Xanh lá cây (Success)**.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Dựa trên hướng dẫn Tuần 5 trong `docs/HUONG_DAN_CHI_TIET_6_TUAN.md`, hãy hoàn thiện cấu hình CI/CD cho repository `SOF309-TaMinhHoang-TS02696`:
> 1. Kiểm tra và chuẩn hóa `DriverManager.java` hỗ trợ cờ Chrome Headless (`--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, `--disable-gpu`) khi phát hiện biến môi trường `CI != null`.
> 2. Cập nhật file `.github/workflows/test.yml` với tên `CI Automation Test Suite`, chạy trên `ubuntu-latest`, cài JDK 17 (Temurin + cache Maven), chạy `mvn clean test -Dgroups=smoke` và `mvn test -Pjunit`, sau đó dùng `actions/upload-artifact@v4` upload `target/surefire-reports/` và `screenshots/` với tên `test-execution-results`.
> 3. Chạy thử mô phỏng `CI=true` ở local trước khi push lên GitHub và xác nhận GitHub Actions chạy xanh 100%."

---

## 3. Cấu hình đã triển khai

### 3.1. Cấu hình Headless Chrome trong `DriverManager.java`
```java
boolean isHeadless = System.getenv("CI") != null
        || Boolean.parseBoolean(System.getProperty("headless", "false"));
if (isHeadless) {
    options.addArguments("--headless=new");
    options.addArguments("--no-sandbox");
    options.addArguments("--disable-dev-shm-usage");
    options.addArguments("--disable-gpu");
    options.addArguments("--remote-allow-origins=*");
}
```
* **Ý nghĩa từng cờ trên Linux/Ubuntu Container:**
  * `--headless=new`: Chạy Chrome không giao diện theo kiến trúc mới của Chrome hiện đại.
  * `--no-sandbox`: Bắt buộc trong môi trường container CI để tránh lỗi quyền sandbox của nhân Linux.
  * `--disable-dev-shm-usage`: Tránh lỗi tràn bộ nhớ chia sẻ `/dev/shm` mặc định nhỏ (64MB) trên máy ảo Docker/Ubuntu.
  * `--window-size=1440,900`: Đảm bảo thanh menu desktop (`md:flex`) luôn hiển thị đầy đủ các nút điều hướng.

### 3.2. File Workflow `.github/workflows/test.yml`
```yaml
name: CI Automation Test Suite

on:
  push:
    branches: [ main, master ]
  pull_request:
    branches: [ main, master ]
  workflow_dispatch:

jobs:
  test:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout Code
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: maven

      - name: Verify Chrome on Ubuntu Runner
        run: google-chrome --version

      - name: Run Smoke Tests (TestNG + Selenium Headless Chrome)
        run: mvn clean test -Dgroups=smoke

      - name: Run Unit Tests (JUnit 5 Controllers & Lab 2)
        run: mvn test -Pjunit

      - name: Upload Test Report & Screenshots
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: test-execution-results
          path: |
            target/surefire-reports/
            screenshots/
```

---

## 4. Tinh chỉnh của Sinh viên & Kết quả nghiệm thu
* **Điểm tinh chỉnh quan trọng:**
  1. Giữ bước `Run Smoke Tests` chạy đúng lệnh `mvn clean test -Dgroups=smoke` theo đề cương, đồng thời chạy bổ sung `mvn test -Pjunit` ngay sau đó để cả 82 bài Unit Test JUnit và 6 bài Smoke UI Selenium đều được kiểm tra tự động trong cùng một lần push, và cả hai bộ báo cáo cùng được gom vào `target/surefire-reports/`.
  2. Bổ sung trigger `workflow_dispatch:` để Giảng viên hoặc Sinh viên có thể bấm nút **Run workflow** chạy demo trực tiếp trên giao diện GitHub Actions trong buổi bảo vệ Tuần 7.
  3. Dùng `if: always()` ở bước `Upload Test Report & Screenshots` để kể cả khi có test fail, báo cáo và ảnh chụp lỗi trong `screenshots/` vẫn luôn được đóng gói lên mục **Artifacts** dưới tên `test-execution-results`.
* **Kiểm chứng thực tế:**
  * Chạy giả lập `CI=true` ở local (`mvn clean test -Dgroups=smoke` + `mvn test -Pjunit`): **100% Pass — BUILD SUCCESS**.
  * Đẩy lên GitHub (`main`): Tab **Actions** tự động kích hoạt workflow `CI Automation Test Suite`, chạy xanh (**Success**) và tạo thành công file zip Artifact **`test-execution-results`**.
