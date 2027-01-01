# QNU Helpdesk

Hệ thống quản lý yêu cầu hỗ trợ và bảo trì thiết bị nội bộ.

Dự án được thực hiện trong khuôn khổ học phần Đồ án 1 tại Trường Đại học Quy Nhơn (QNU).

## 1. Giới thiệu

QNU Helpdesk là ứng dụng web hỗ trợ quản lý thiết bị, tiếp nhận yêu cầu hỗ trợ kỹ thuật, phân công xử lý sự cố và lập kế hoạch bảo trì thiết bị nội bộ.

Hệ thống hướng đến việc chuẩn hóa quy trình hỗ trợ kỹ thuật, theo dõi tiến độ xử lý và lưu trữ lịch sử hoạt động của thiết bị.

## 2. Chức năng chính

### Người sử dụng (USER)

- Đăng nhập và đăng xuất.
- Tra cứu thiết bị.
- Gửi yêu cầu hỗ trợ kỹ thuật.
- Theo dõi trạng thái yêu cầu.
- Xem lịch sử xử lý yêu cầu.

### Nhân viên kỹ thuật (TECHNICIAN)

- Xem các công việc được phân công.
- Tiếp nhận và xử lý yêu cầu hỗ trợ.
- Cập nhật tiến độ và kết quả xử lý.
- Thực hiện công việc bảo trì thiết bị.
- Tra cứu lịch sử thiết bị.

### Người quản lý (MANAGER)

- Quản lý tài khoản người dùng.
- Quản lý danh mục thiết bị.
- Quản lý và phân công yêu cầu hỗ trợ.
- Lập kế hoạch và phân công bảo trì.
- Theo dõi tiến độ thực hiện công việc.
- Xem thống kê và báo cáo.
- Tra cứu lịch sử thiết bị.

## 3. Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Frontend | Angular 22.1.x |
| Ngôn ngữ frontend | TypeScript 6.0.x |
| Giao diện | HTML, SCSS, Bootstrap Icons |
| Backend | Spring Boot 4.1.2 |
| Ngôn ngữ backend | Java 21 LTS |
| Bảo mật | Spring Security, JWT, BCrypt |
| Truy cập dữ liệu | Spring Data JPA, Hibernate |
| Cơ sở dữ liệu | MySQL 8.0 |
| Công cụ xây dựng backend | Maven Wrapper |
| Môi trường frontend | Node.js 24.20.0, npm 11.19.0 |
| Quản lý mã nguồn | Git, GitHub |

## 4. Kiến trúc hệ thống

Hệ thống được xây dựng theo kiến trúc Client–Server, giao tiếp thông qua REST API.

Angular Frontend
       |
       | HTTP / REST API / JSON
       v
Spring Boot Backend
       |
       | Spring Data JPA / Hibernate
       v
MySQL Database

Backend được tổ chức theo kiến trúc phân lớp:

- Controller: Tiếp nhận và phản hồi yêu cầu HTTP.
- Service: Xử lý nghiệp vụ.
- Repository: Truy cập cơ sở dữ liệu.
- Entity: Biểu diễn các thực thể dữ liệu.
- DTO: Truyền dữ liệu giữa các thành phần.
- Config: Cấu hình hệ thống và bảo mật.

## 5. Cấu trúc thư mục

```text
QNU-Helpdesk/
├── backend/
│   ├── .mvn/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/qnu/helpdesk/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   └── service/
│   │   │   └── resources/
│   │   └── test/
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
├── database/
│   └── qnu_helpdesk.sql
├── frontend/
│   ├── public/
│   ├── src/
│   │   └── app/
│   │       ├── guards/
│   │       ├── interceptors/
│   │       ├── models/
│   │       ├── pages/
│   │       └── services/
│   ├── angular.json
│   ├── package.json
│   ├── package-lock.json
│   └── proxy.conf.json
├── .gitignore
└── README.md
```

## 6. Hướng dẫn cài đặt

### 6.1. Yêu cầu môi trường

- Java Development Kit (JDK) 21.
- Node.js 24.
- npm 11.
- MySQL 8.0.
- Git.
- Kết nối Internet để tải các thư viện cần thiết.

### 6.2. Tải mã nguồn

Clone repository từ GitHub hoặc tải mã nguồn dưới dạng ZIP.

Mở Terminal tại thư mục gốc QNU-Helpdesk.

### 6.3. Khởi tạo cơ sở dữ liệu

Sử dụng MySQL Workbench để mở và thực thi file:

database/qnu_helpdesk.sql

File SQL cung cấp cấu trúc cơ sở dữ liệu gồm 5 bảng:

- users
- devices
- requests
- request_logs
- maintenances

File SQL chỉ chứa cấu trúc cơ sở dữ liệu, không chứa dữ liệu tài khoản và dữ liệu nghiệp vụ thực tế.

**Lưu ý:** Chỉ thực thi file SQL trên môi trường cài đặt mới. Sao lưu dữ liệu trước khi sử dụng trên cơ sở dữ liệu đã tồn tại.

### 6.4. Cấu hình backend

File cấu hình:

backend/src/main/resources/application.properties

Cấu hình mặc định:

- Database: qnu_helpdesk.
- MySQL host: localhost.
- MySQL port: 3306.
- MySQL username: root.
- Backend port: 8080.

Các biến môi trường cần thiết:

| Biến môi trường | Mô tả |
|---|---|
| DB_PASSWORD | Mật khẩu kết nối MySQL |
| JWT_SECRET | Khóa bí mật dùng để ký JWT |
| DEMO_PASSWORD | Mật khẩu khởi tạo tài khoản demo trong profile dev |

Ví dụ cấu hình trên Windows PowerShell:

```powershell
$env:DB_PASSWORD = "your_mysql_password"
$env:JWT_SECRET = "your_secure_jwt_secret"
$env:DEMO_PASSWORD = "your_demo_password"
$env:SPRING_PROFILES_ACTIVE = "dev"
```

Thay các giá trị minh họa bằng thông tin phù hợp với môi trường cài đặt. JWT_SECRET cần đáp ứng yêu cầu độ dài và định dạng của cơ chế ký JWT trong mã nguồn.

### 6.5. Khởi chạy backend

Tại thư mục gốc dự án:

cd backend
.\mvnw.cmd spring-boot:run

Địa chỉ backend:

http://localhost:8080

### 6.6. Khởi chạy frontend

Mở một Terminal mới tại thư mục gốc dự án:

```powershell
cd frontend
npm ci
npm start
```

Truy cập ứng dụng tại:

http://localhost:4200

## 7. Tài khoản demo

Khi chạy backend với profile dev, hệ thống tự động khởi tạo các tài khoản sau nếu chưa tồn tại:

| Tên đăng nhập | Vai trò |
|---|---|
| manager | MANAGER |
| technician | TECHNICIAN |
| user | USER |

Mật khẩu khởi tạo được lấy từ biến môi trường DEMO_PASSWORD.

Profile dev chỉ phục vụ quá trình phát triển và trình diễn hệ thống.

## 8. Bảo mật

- Xác thực người dùng bằng JWT.
- Băm mật khẩu bằng BCrypt.
- Phân quyền theo vai trò USER, TECHNICIAN và MANAGER.
- Kiểm soát truy cập API bằng Spring Security.
- Kiểm soát truy cập giao diện bằng Angular Route Guard.
- Đính kèm JWT vào yêu cầu HTTP bằng Interceptor.
- Sử dụng biến môi trường để quản lý thông tin nhạy cảm.

## 9. Kết quả kiểm thử

Kết quả kiểm thử được ghi nhận trong giai đoạn Đồ án 1:

| Nhóm kiểm thử | Tổng số | Pass | Fail |
|---|---:|---:|---:|
| Yêu cầu chức năng | 64 | 62 | 2 |
| Yêu cầu phi chức năng | 14 | 14 | 0 |
| Tổng cộng | 78 | 76 | 2 |

Tỷ lệ kiểm thử thành công: **97,44%**.

Kết quả trên được ghi nhận trong môi trường kiểm thử cục bộ, chưa bao gồm kiểm thử tải và đánh giá bảo mật chuyên sâu.

## 10. Hạn chế và hướng phát triển

Các hạn chế được ghi nhận trong giai đoạn kiểm thử:

- DEF-001: Chưa hỗ trợ thống kê kế hoạch bảo trì theo trạng thái.
- DEF-002: Chưa hỗ trợ tìm kiếm thiết bị theo từ khóa trong biểu mẫu gửi yêu cầu hỗ trợ.

Hướng phát triển:

- Khắc phục các hạn chế được phát hiện trong quá trình kiểm thử.
- Mở rộng chức năng thống kê và báo cáo.
- Bổ sung kiểm thử tự động.
- Thực hiện kiểm thử hiệu năng và bảo mật chuyên sâu.
- Triển khai hệ thống trên môi trường thực tế.
- Tiếp tục hoàn thiện hệ thống trong giai đoạn Đồ án 2.

## 11. Thông tin dự án

- Tên dự án: QNU Helpdesk.
- Đề tài: Xây dựng hệ thống quản lý yêu cầu hỗ trợ và bảo trì thiết bị nội bộ.
- Học phần: Đồ án 1.
- Trường: Đại học Quy Nhơn.
- Năm thực hiện: 2026.
- Mục đích: Học tập và nghiên cứu.
