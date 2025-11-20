# Kiến trúc tổng quan – Game Đoán Màu Online

Tài liệu cung cấp cái nhìn hệ thống về dự án **Game Đoán Màu Online**: cách tổ chức mã nguồn, vai trò các lớp chính, luồng dữ liệu giữa client–server, cũng như những quyết định thiết kế quan trọng giúp gameplay 1v1 hoạt động ổn định.

---

## 1. Công nghệ & mô hình tổng thể
- Kiến trúc client–server đồng bộ qua **TCP socket**.
- Ngôn ngữ **Java 8+** cho cả client (UI Swing) và server.
- Cơ sở dữ liệu **MySQL** giao tiếp bằng JDBC, quản lý qua tầng DAO.
- Mọi lệnh trao đổi dùng chuỗi ký tự với chuẩn `COMMAND::arg1::arg2...` định nghĩa ở `shared/protocol/Protocol.java`.

---

## 2. Phân lớp chính trong `src/`
```
client/    # UI, controller, kết nối server
server/    # Server socket, ClientHandler, GameSession
shared/    # Model & Protocol dùng chung cho cả 2 phía
data/      # DAO interfaces + triển khai JDBC
```

### Client
- `client/main/ClientMain`: bootstraper Swing, khởi tạo `ClientController`.
- `client/controller/ClientController`: trung tâm logic phía client, nhận lệnh từ server, cập nhật trạng thái cục bộ rồi điều phối `ViewController`.
- `client/controller/ViewController`: tạo một `JFrame` duy nhất, chuyển đổi giữa `LoginView`, `RegisterView`, `LobbyView`, `GameView`, `LeaderboardView`, `HistoryView`. Quản lý nhạc nền qua `MusicPlayer`.
- `client/network/Client`: lớp socket mỏng, phụ trách connect, gửi lệnh (ví dụ `sendInvite`, `sendRoundResultAck`), đọc luồng server trong thread riêng và đẩy về `ClientController`.
- `client/view/*`: các JPanel Swing chuyên trách UI, ví dụ `GameView` xử lý countdown, popup kết quả, gửi ACK khi người chơi đóng dialog.

### Server
- `server/main/Server`: lắng nghe port 12345, quản lý `ExecutorService` cố định và danh sách `ClientHandler` đang kết nối; test DB trước khi mở socket.
- `server/network/ClientHandler`: một thread mỗi client, parse lệnh bằng `Protocol.parseCommand`, gọi DAO hoặc `GameSession` tương ứng; cũng broadcast trạng thái người chơi.
- `server/game/GameSession`: state machine cho một trận 5 vòng, tạo màu ngẫu nhiên, thu thập câu trả lời với `CountDownLatch`, quản lý `Timer` timeout 15 giây/vòng và 3 giây chờ ACK, ghi nhận kết quả vào DB, xử lý rematch với CountDownLatch khác.

### Shared layer
- `shared/model/*`: DTO cho `User`, `Match`, `Round`, `PlayerStatus`, `MatchStatus`. Ví dụ `User` tính `winRate` để render leaderboard.
- `shared/protocol/Protocol`: tập trung mọi hằng số lệnh + helper tạo chuỗi (REGISTER, GAME_START, ROUND_RESULT, REMATCH_RESPONSE, ...). Việc gom chung giúp đảm bảo client & server luôn đồng bộ từ khóa.

### Data layer
- `data/dao/*`: interface `UserDAO`, `MatchDAO`, `RoundDAO`.
- `data/impl/*`: kết nối DB qua singleton `DatabaseConnector` (JDBC `com.mysql.cj.jdbc.Driver`). `UserDAOImpl` xử lý auth, leaderboard, thống kê; `MatchDAOImpl` & `RoundDAOImpl` ghi lịch sử trận, từng vòng với đáp án & thời gian để phục vụ `HistoryView`.

---

## 3. Sơ đồ luồng gọi giữa các package

Sơ đồ dưới đây mô tả đường đi của một sự kiện UI (ví dụ người chơi bấm “Thách đấu”) cho đến khi dữ liệu được ghi xuống DB và phản hồi quay lại UI.

```
[client.view.*] (JPanel, dialog)
        │ sự kiện (ActionListener)
        ▼
[client.controller.ViewController/ClientController]
        │ xây lệnh, cập nhật state
        ▼
[client.network.Client]
        │ dùng shared.protocol để format chuỗi
        ▼ TCP Socket (Protocol strings)
        ▼
[server.network.ClientHandler]
        │ phân tích lệnh
        ├─► [server.game.GameSession]  (logic trận đấu, timer)
        │        │
        │        ├─ sử dụng [shared.model.*] để trao đổi DTO
        │        └─ gọi [data.dao.* -> data.impl.*] để ghi Match/Round/User
        │
        └─► broadcast lại qua socket (ROUND_RESULT, UPDATE_PLAYER_LIST, ...)

Đường phản hồi đi ngược: `ClientHandler` → socket → `client.network.Client` → `ClientController` → cập nhật `ViewController`/UI.
```

Điểm chính:
- `shared.protocol` đảm nhiệm việc đồng bộ tên lệnh giữa hai phía và được dùng bởi cả `Client` lẫn `ClientHandler/GameSession`.
- `shared.model` nằm giữa server game logic và tầng DAO để tránh phụ thuộc UI vào DTO của DB.
- Tầng `data` chỉ xuất hiện ở server; client không bao giờ gọi trực tiếp DB.

---

## 4. Luồng chức năng chính
1. **Đăng nhập/Đăng ký**
   - Client gửi `REGISTER`/`LOGIN`; mật khẩu được hash SHA-256 tại server (`ClientHandler.handleRegister/login`).
   - Thành công → `LOGIN_SUCCESS` và server broadcast `UPDATE_PLAYER_LIST` để mọi client cập nhật lobby.
2. **Sảnh chờ & thách đấu**
   - `LobbyView` hiển thị danh sách `PlayerInfo` (username, điểm, trạng thái). Người chơi gửi `INVITE::target`.
   - Người được mời nhận popup từ `Protocol.INVITATION_RECEIVED`; đồng ý thì server tạo `GameSession`.
3. **Trận đấu 5 vòng**
   - `GameSession.startGame()` gửi `GAME_START`, sau đó mỗi vòng gọi `startNextRound()`:
     - Sinh 3 màu, gửi `ROUND_COLORS`.
     - Thu câu trả lời qua `submitPlayerAnswer`, dùng `CountDownLatch` để chờ đủ 2 bên hoặc timeout 15s (tự sinh câu trả lời rỗng).
     - `processRoundResults()` tính điểm dựa trên tính đúng + thời gian, lưu `Round` vào DB, gửi `ROUND_RESULT` kèm điểm tổng tích lũy.
     - Chỉ chuyển vòng khi nhận đủ `ROUND_RESULT_ACK` hoặc sau 3s timeout.
   - Sau vòng 5 → `endGame()` tính tổng, cập nhật `matches`, `users`, gửi `GAME_OVER`.
4. **Thoát trận & xử lý mất kết nối**
   - `ClientController.quitMatch()` gửi `QUIT_MATCH`; server gọi `GameSession.handlePlayerQuit` để kết thúc, cập nhật trạng thái còn lại là thắng kỹ thuật (`MATCH_ABORTED`).
5. **Tái đấu**
   - Hệ thống chủ động: người chơi chọn “Tái đấu” → `REMATCH`; `GameSession` gom đủ 2 yêu cầu trong 10s (`REMATCH_TIMEOUT_SECONDS`) rồi tái sử dụng server để tạo trận mới; nếu bị từ chối/timeout, cả hai trả về lobby.
6. **Bảng xếp hạng & lịch sử**
   - `LeaderboardView`: client gọi `GET_LEADERBOARD`, hiển thị danh sách sắp xếp theo điểm, số trận, tỷ lệ thắng (`UserDAO.getLeaderboard`).
   - `HistoryView`: yêu cầu `GET_MATCH_HISTORY`, server tổng hợp `matches` + `rounds` để client render từng vòng (đáp án đúng, thời gian, điểm).

---

## 5. Sơ đồ giao tiếp rút gọn
```
Client (A)             Server                Client (B)
-----------            ------                -----------
LOGIN -------------> auth → LOGIN_SUCCESS
<------------- UPDATE_PLAYER_LIST (broadcast)
INVITE::B -------> route -----------------> INVITATION_RECEIVED::A
ACCEPT_INVITE ---> create GameSession <--- ACCEPT_INVITE
<------------- GAME_START ------------------------------<
<------------- ROUND_COLORS -------------> show sequence
SUBMIT_ANSWER ---> latch & score  <------ SUBMIT_ANSWER
<------------- ROUND_RESULT --------------<
ROUND_RESULT_ACK -> wait ACK/timeout <- ROUND_RESULT_ACK
... 5 rounds ...
<------------- GAME_OVER -----------------<
REMATCH --------> rematch flow <-------- REMATCH
```

---

## 6. Cơ sở dữ liệu & đồng bộ điểm
- Bảng chính: `users`, `matches`, `rounds` (xem `database.sql`). `Round` lưu cả đáp án đúng, đáp án mỗi bên, thời gian phản hồi → phục vụ thống kê chi tiết.
- `GameSession` vừa ghi dữ liệu vừa giữ trạng thái trong bộ nhớ, đảm bảo server là “single source of truth”.
- Quy tắc điểm:
  - Vòng đúng: `1.0 - (time / 10000) * 0.5` (tối thiểu 0.5).
  - Sai: 0 điểm. Sau xử lý, hệ thống chuẩn hóa về {1, 0.5, 0} để dễ cộng.
  - Trận: thắng +10, thua -5 (không âm), hòa +5 mỗi bên; thoát giữa chừng áp dụng thưởng/phạt nhẹ để tránh abuse.

---

## 7. Quản lý trạng thái & an toàn luồng
- `PlayerStatus` (ONLINE/PLAYING/OFFLINE) lưu ở `User` và phát cho lobby.
- `ClientHandler` luôn kiểm tra `gameInProgress` trước khi xử lý submit/ACK để tránh race khi người chơi thoát giữa vòng.
- Timers:
  - `roundTimer` (15s) xử lý timeout vòng.
  - Timer 3s sau khi gửi `ROUND_RESULT` đảm bảo game không “kẹt” nếu một client không gửi ACK.
  - `rematchLatch` + timeout 10s cho quy trình tái đấu.
- Khi đóng window, `ViewController` hỏi xác nhận, gửi `QUIT_MATCH`, đợi 200ms rồi gọi `closeApplication()` để đảm bảo lệnh tới server.

---

## 8. Mở rộng gợi ý
- Tách dịch vụ leaderboard/history thành REST để dễ tích hợp UI khác.
- Thay điểm cố định bằng thuật toán Elo.
- Cho phép spectator hoặc phòng nhiều người → mở rộng `Protocol` và `GameSession`.
- Ghi log ứng dụng chuẩn SLF4J thay vì `System.out.println` để dễ giám sát production.

---

## 9. Tài liệu liên quan
- `README.md`: hướng dẫn cài đặt, chạy server/client, mô tả tính năng.
- `docs/PROJECT_FLOW.md`: chi tiết luồng xử lý, các trường hợp biên, mô tả giao thức sâu hơn, sơ đồ trình tự ASCII.

Tài liệu hiện tại tổng hợp các thành phần cần biết để tiếp tục phát triển, debug hay onboarding thành viên mới. Hãy tham khảo `docs/PROJECT_FLOW.md` để đào sâu từng luồng cụ thể.

