# Melody — Music Web

Melody là website nghe nhạc cơ bản được xây dựng bằng Java Spring Boot. Hệ thống cho phép người dùng xem, tìm kiếm và phát bài hát, đồng thời cung cấp chức năng quản lý dữ liệu bài hát.

## Chức năng

### Người nghe

- Xem trang chủ.
- Xem danh sách bài hát.
- Tìm kiếm bài hát theo tên.
- Xem tên bài hát, ca sĩ, album và thể loại.
- Phát và tạm dừng bài hát.
- Tua bài hát.
- Điều chỉnh âm lượng.
- Chuyển bài trước và bài tiếp theo.
- Tự động chuyển bài khi bài hiện tại kết thúc.

### Quản lý bài hát

- Xem danh sách bài hát.
- Thêm bài hát.
- Sửa thông tin bài hát.
- Xóa bài hát.
- Nhập đường dẫn ảnh bìa.
- Nhập đường dẫn file MP3.
- Kiểm tra dữ liệu đầu vào.

## Công nghệ sử dụng

- Java 21
- Spring Boot
- Spring MVC
- Thymeleaf
- Spring Data JPA
- Hibernate
- Microsoft SQL Server
- HTML
- CSS
- JavaScript
- Maven
- Git và GitHub

## Cấu trúc dữ liệu bài hát

Mỗi bài hát bao gồm:

- ID
- Tên bài hát
- Tên ca sĩ
- Album
- Thể loại
- Đường dẫn ảnh bìa
- Đường dẫn file MP3
- Ngày tạo

## Yêu cầu cài đặt

- Java JDK 21
- SQL Server 2022
- SQL Server Management Studio 2022
- Visual Studio Code
- Git

## Tạo cơ sở dữ liệu

Mở SQL Server Management Studio và chạy file:

```text
database/melody_db.sql
```

Sau đó tạo tài khoản SQL Server phù hợp hoặc sử dụng tài khoản đã được cấu hình trên máy.

## Cấu hình môi trường

Trước khi chạy dự án bằng PowerShell, thiết lập:

```powershell
$env:DB_URL="jdbc:sqlserver://localhost:1433;databaseName=melody_db;encrypt=true;trustServerCertificate=true"
$env:DB_USERNAME="melody_user"
$env:DB_PASSWORD="your_password"
```

Thay `your_password` bằng mật khẩu SQL Server trên máy.

## Chạy dự án

Tại thư mục gốc, chạy:

```powershell
.\mvnw.cmd spring-boot:run
```

Sau đó truy cập:

```text
http://localhost:8080
```

## Các đường dẫn chính

| Chức năng         | Đường dẫn          |
| ----------------- | ------------------ |
| Trang chủ         | `/`                |
| Danh sách bài hát | `/songs`           |
| Quản lý bài hát   | `/admin/songs`     |
| Thêm bài hát      | `/admin/songs/new` |

## Lưu file nhạc và ảnh

File MP3 được đặt tại:

```text
src/main/resources/static/audio
```

Ví dụ đường dẫn lưu trong database:

```text
/audio/waiting-for-you.mp3
```

Ảnh bìa được đặt tại:

```text
src/main/resources/static/images
```

Ví dụ:

```text
/images/default-cover.svg
```

## Build dự án

```powershell
.\mvnw.cmd clean package
```

File JAR sẽ nằm trong thư mục:

```text
target
```

## Phạm vi chưa triển khai

Phiên bản hiện tại chưa có:

- Đăng ký và đăng nhập.
- Phân quyền Admin/User.
- Playlist cá nhân.
- Yêu thích bài hát.
- Bình luận.
- Thanh toán.
- Đề xuất nhạc bằng AI.
- Upload file trực tiếp lên máy chủ.

## Người thực hiện

Phúc
