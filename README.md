# Game Đoán Màu Online

Game client-server "Đoán Màu Online" được viết bằng Java với giao diện Swing và cơ sở dữ liệu MySQL.

## Yêu cầu hệ thống

- Java 8 trở lên
- MySQL Server
- IntelliJ IDEA (khuyến nghị)

## Cài đặt

### 1. Cài đặt MySQL

1. Cài đặt MySQL Server
2. Tạo database mới:
   ```sql
   CREATE DATABASE game_doan_mau;
   ```
3. Chạy script `database.sql` để tạo bảng và dữ liệu mẫu

### 2. Cấu hình dự án

1. Mở dự án trong IntelliJ IDEA
2. Thêm MySQL Connector/J vào classpath:
   - File → Project Structure → Libraries
   - Add JARs or directories
   - Chọn file mysql-connector-java-8.0.33.jar

### 3. Cấu hình kết nối database

Trong file `src/data/impl/DatabaseConnector.java`, cập nhật thông tin kết nối:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/game_doan_mau";
private static final String DB_USERNAME = "root";
private static final String DB_PASSWORD = "your_password";
```

## Chạy ứng dụng

### 1. Khởi động Server

```bash
cd src/server/main
java Server.java
```

Hoặc chạy trong IntelliJ IDEA:
- Mở file `src/server/main/Server.java`
- Click chuột phải → Run 'Server.main()'

### 2. Khởi động Client

```bash
cd src/client/main
java ClientMain.java
```

Hoặc chạy trong IntelliJ IDEA:
- Mở file `src/client/main/ClientMain.java`
- Click chuột phải → Run 'ClientMain.main()'

## Hướng dẫn sử dụng

### 1. Đăng ký/Đăng nhập

- Mở client, giao diện đăng nhập sẽ hiện ra
- Nếu chưa có tài khoản, click "Đến trang Đăng ký"
- Điền thông tin và đăng ký/đăng nhập

### 2. Sảnh chờ

- Sau khi đăng nhập, bạn sẽ vào sảnh chờ
- Danh sách người chơi hiển thị với trạng thái (Online/Offline/Đang chơi)
- Chọn một người chơi online và click "Thách đấu"

### 3. Trận đấu

- Mỗi trận đấu có 5 vòng
- Mỗi vòng có 2 giai đoạn:
  - **Ghi nhớ (5 giây)**: Xem 3 màu sắc cần nhớ
  - **Trả lời (10 giây)**: Chọn 3 màu sắc đúng theo thứ tự
- Điểm được tính dựa trên độ chính xác và tốc độ

### 4. Kết thúc trận đấu

- Sau 5 vòng, hiển thị kết quả cuối cùng
- Có thể chọn "Tái đấu" hoặc "Về sảnh chính"
- Điểm xếp hạng được cập nhật:
  - Thắng: +10 điểm
  - Thua: -5 điểm (tối thiểu 0)
  - Hòa: +5 điểm mỗi người

### 5. Bảng xếp hạng

- Click "Bảng xếp hạng" để xem top người chơi
- Sắp xếp theo điểm xếp hạng, số trận, tỷ lệ thắng

## Cấu trúc dự án

```
src/
├── client/
│   ├── main/           # ClientMain.java
│   ├── view/           # Các giao diện
│   ├── controller/     # ClientController, ViewController
│   └── network/        # Client.java
├── server/
│   ├── main/           # Server.java
│   ├── game/           # GameSession.java
│   └── network/        # ClientHandler.java
├── shared/
│   ├── model/          # User, Match, Round, PlayerStatus
│   └── protocol/       # Protocol.java
└── data/
    ├── dao/            # Interfaces DAO
    └── impl/           # Implementations DAO
```

## Tính năng

- ✅ Đăng ký/Đăng nhập với mã hóa mật khẩu SHA-256
- ✅ Sảnh chờ với danh sách người chơi real-time
- ✅ Thách đấu và chấp nhận/từ chối lời mời
- ✅ Trận đấu 5 vòng với giao diện đẹp
- ✅ Tính điểm dựa trên độ chính xác và tốc độ
- ✅ Tái đấu sau khi kết thúc trận
- ✅ Xử lý thoát trận đấu
- ✅ Bảng xếp hạng
- ✅ Lưu trữ lịch sử trận đấu trong database
- ✅ Giao diện thân thiện với người dùng

## Xử lý lỗi

- Mất kết nối: Client tự động đóng
- Thoát trận đấu: Người chơi còn lại được thắng
- Timeout: Tự động gửi kết quả khi hết thời gian
- Lỗi database: Hiển thị thông báo lỗi

## Lưu ý

- Đảm bảo MySQL đang chạy trước khi khởi động server
- Có thể chạy nhiều client cùng lúc để test
- Database sẽ tự động tạo dữ liệu mẫu khi chạy script
- Port mặc định: 12345 (có thể thay đổi trong Server.java)
