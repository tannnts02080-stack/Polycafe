# POLY CAFE - HỆ THỐNG QUẢN LÝ QUÁN CÀ PHÊ (Fullstack)

Dự án quản lý quán Cà Phê kết hợp giữa Backend API (Spring Boot) và Frontend (Vue.js). Bao gồm các tính năng từ phía khách hàng (Xem thực đơn, Đặt hàng, Áp dụng Voucher) cho đến phía nhân viên/Admin (POS Bán hàng, Màn hình nhà bếp KDS, Quản lý Sản phẩm, Lương, Ca làm, Thống kê).

## 🚀 Công Nghệ Sử Dụng
- **Backend (`polycafe-api`):** Spring Boot 3, Spring Data JPA, JWT Authentication.
- **Frontend (`polycafe-vue`):** Vue 3 (Composition API), Pinia, Vue Router, TailwindCSS, Chart.js.
- **Database:** Microsoft SQL Server.

## 🗄️ Cấu Trúc Database (SQL Server)
Tất cả các bảng như `users`, `products`, `orders`, `order_details`, `vouchers`, `shifts`, `salary_transactions` đều được đóng gói sẵn trong file SQL.

### Cách khôi phục Database vào SQL Server:
1. Mở **SQL Server Management Studio (SSMS)**.
2. Mở file **`polycafe_backup.sql`** có sẵn trong thư mục gốc của project này.
3. Bôi đen toàn bộ lệnh (`Ctrl + A`) và nhấn **Execute (F5)** để tạo Database `PolyCafeDB` kèm theo toàn bộ bảng và dữ liệu mẫu.

## 🔧 Hướng dẫn Chạy Dự Án

### 1. Khởi động Backend API (Spring Boot)
- Mở thư mục `polycafe-api` bằng **Eclipse** (Import as Maven Project).
- Kiểm tra file `src/main/resources/application.properties` để xem username/password SQL Server (Mặc định sa / 123456).
- Chạy file `ApiApplication.java` (Run as -> Java Application). API sẽ chạy ở cổng `8080`.

### 2. Khởi động Frontend (Vue.js)
- Mở Terminal (CMD/PowerShell), trỏ vào thư mục `polycafe-vue`:
  ```bash
  cd polycafe-vue
  npm install
  npm run dev
  ```
- Mở trình duyệt truy cập vào App Vue.

## 👥 Tài khoản Test Hệ Thống
Đã có sẵn trong Database các tài khoản sau (Mật khẩu chung: `123`):
- **Admin**: `admin@test.com` (Toàn quyền hệ thống, xem biểu đồ, quản lý nhân viên).
- **Staff**: `staff@test.com` (Bán hàng POS, xem màn hình nhà bếp KDS, kiểm tra ca làm).
- **User**: `user@test.com` (Khách hàng xem Menu, thêm giỏ hàng, đặt món).
