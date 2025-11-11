# Tài liệu luồng xử lý và các trường hợp trong Game Đoán Màu Online

Tài liệu này mô tả chi tiết kiến trúc, luồng xử lý chính, trạng thái, giao thức, các trường hợp biên và cách xử lý lỗi trong dự án.

---

## 1) Kiến trúc tổng quan

- Mô hình Client–Server qua TCP Socket.
- Ngôn ngữ: Java 8+; UI: Swing; DB: MySQL.
- Tầng dùng chung (`shared/`): Model và Protocol (chuỗi lệnh phân tách bằng `::`).  
- Server:
  - `server/main/Server`: lắng nghe kết nối, quản lý danh sách client.
  - `server/network/ClientHandler`: đọc/ghi socket cho mỗi client, định tuyến lệnh, cập nhật danh sách người chơi.
  - `server/game/GameSession`: điều phối một trận 1v1 (vòng, thời gian, kết quả, tái đấu).
  - `data/*`: DAO và triển khai DAO cho `users`, `matches`, `rounds`.
- Client:
  - `client/network/Client`: kết nối socket, đọc/ghi lệnh.
  - `client/controller/*`: điều phối UI, xử lý lệnh từ server, quản lý trạng thái cục bộ.
  - `client/view/*`: các màn hình UI (Login/Register/Lobby/Game/Leaderboard/History).

---

## 2) Trạng thái người chơi và trận đấu

- Trạng thái người chơi (`PlayerStatus`):
  - `ONLINE`: đã đăng nhập, đang rảnh.
  - `PLAYING`: đang trong trận.
  - `OFFLINE`: ngắt kết nối hoặc đăng xuất.
- Trạng thái trận đấu (`MatchStatus`):
  - `IN_PROGRESS`: đang diễn ra.
  - `COMPLETED`: kết thúc bình thường.
  - `ABORTED`: một bên thoát giữa chừng.

---

## 3) Giao thức (Protocol)

- Định dạng: `COMMAND::arg1::arg2::...`.
- Nhóm lệnh chính:
  - Auth: `REGISTER`, `REGISTER_SUCCESS/FAIL`, `LOGIN`, `LOGIN_SUCCESS/FAIL`, `LOGOUT`.
  - Danh sách người chơi: `UPDATE_PLAYER_LIST`.
  - Thách đấu: `INVITE`, `INVITATION_RECEIVED`, `ACCEPT_INVITE`, `REJECT_INVITE`, `INVITE_ACCEPTED/REJECTED`.
  - Trận đấu: `GAME_START`, `ROUND_COLORS`, `SUBMIT_ANSWER`, `ROUND_RESULT`, `ROUND_RESULT_ACK`, `GAME_OVER`.
  - Thoát trận: `QUIT_MATCH`, `MATCH_ABORTED`.
  - Tái đấu: `REMATCH` (yêu cầu/đồng ý), `LEAVE_REMATCH` (từ chối), `REMATCH_REQUEST` (gửi popup cho bên kia), `REMATCH_RESPONSE` (accepted/rejected).
  - Bảng xếp hạng: `GET_LEADERBOARD`, `LEADERBOARD_DATA`.
  - Lỗi: `ERROR`, `INVALID_COMMAND`.

---

## 4) Luồng chức năng chính

### 4.1 Đăng ký / Đăng nhập
1) Client gửi `REGISTER::username::password` (mật khẩu sẽ hash SHA-256 trước khi lưu).  
2) Server kiểm tra tồn tại, tạo user, trả `REGISTER_SUCCESS/FAIL`.
3) Client gửi `LOGIN::username::password` (hash cùng cách với DB).  
4) Server xác thực, set `ONLINE`, trả `LOGIN_SUCCESS` và broadcast `UPDATE_PLAYER_LIST` cho mọi client.

### 4.2 Sảnh chờ và thách đấu
1) Client ở lobby nhận `UPDATE_PLAYER_LIST` định kỳ theo sự kiện (login/logout/bắt đầu/kết thúc trận).
2) A chọn B → gửi `INVITE::B`.
3) Server gửi `INVITATION_RECEIVED::A` cho B.
4) B chọn chấp nhận → `ACCEPT_INVITE::A` (hoặc từ chối → `REJECT_INVITE::A`).
5) Server tạo `GameSession(A,B)` nếu chấp nhận, set cả hai `PLAYING`, gửi `GAME_START::A::B`.

### 4.3 Luồng trận đấu 5 vòng
Mỗi vòng gồm 2 pha: ghi nhớ (5s) → trả lời (10s).

1) Server tạo 3 màu ngẫu nhiên, gửi `ROUND_COLORS::c1::c2::c3`.
2) Client hiển thị pha ghi nhớ (5s) → ẩn màu → sang pha trả lời (10s).
3) Client gửi `SUBMIT_ANSWER::a1::a2::a3::timeTakenMs` (nếu hết thời gian hoặc không chọn → gửi `""` và thời gian max).
4) Server chờ cả hai câu trả lời hoặc timeout 15s:
   - Nếu thiếu, server tự tạo kết quả rỗng cho người chưa gửi.
5) Server tính điểm vòng (đúng 3 màu theo thứ tự; điểm phụ thuộc tốc độ, 0.5–1.0; sai = 0), lưu `Round` DB.
6) Server tính điểm tổng đến hiện tại và gửi `ROUND_RESULT::round::totalScore1::totalScore2::ans1::ans2::time1::time2`.
7) Client hiển thị popup kết quả vòng (tự đóng 3s hoặc bấm OK) rồi gửi `ROUND_RESULT_ACK::round`.
8) Server chỉ sang vòng mới khi:
   - Nhận đủ 2 ACK, hoặc
   - Timeout 3s sau khi gửi kết quả vòng.
9) Hết 5 vòng → Server tổng kết, cập nhật `matches` và thống kê `users`, gửi `GAME_OVER::total1::total2::winner::result`.

Ghi chú an toàn vòng:
- Server dùng cờ `roundResultProcessed` và hủy `roundTimer` để tránh xử lý đúp.
- Client dừng mọi timer trước khi bắt đầu vòng mới; reset UI rõ ràng.

### 4.4 Thoát trận (giữa chừng)
1) Client gửi `QUIT_MATCH`.  
2) Server set `ABORTED`, tăng/giảm điểm nhanh (người còn lại +1, người thoát -1), gửi `MATCH_ABORTED::quitter` cho người còn lại, đưa họ về `ONLINE`, xóa session, broadcast `UPDATE_PLAYER_LIST`.
3) Client tự về lobby (nếu chưa về).

### 4.5 Tái đấu (Rematch)
Thiết kế “chủ động” – chỉ mời khi người chơi chọn.
1) Sau `GAME_OVER`, dialog hiển thị 2 nút:
   - “Tái đấu” → gửi `REMATCH` (yêu cầu).  
   - “Về sảnh” → gửi `LEAVE_REMATCH` (từ chối).
2) Server nhận `REMATCH` lần đầu → bật cờ đang chờ, gửi `REMATCH_REQUEST::requester` cho bên còn lại (popup Yes/No).
3) Bên còn lại:
   - YES → gửi `REMATCH` → nếu đây là phản hồi thứ hai, server tạo trận mới ngay; nếu mới là người đầu tiên phản hồi, gửi `REMATCH_RESPONSE accepted` cho bên kia.
   - NO/X → gửi `LEAVE_REMATCH` hoặc không gửi (X) → server chờ timeout, sau đó `returnToLobby()` cho cả hai (và gửi `REMATCH_RESPONSE rejected` nếu cần).
4) Khi trận mới bắt đầu (`GAME_START`), client đóng mọi dialog cũ để không “kẹt popup”.

### 4.6 Bảng xếp hạng
- Client gửi `GET_LEADERBOARD` → Server trả `LEADERBOARD_DATA` (username, điểm, số trận, tỉ lệ thắng).

### 4.7 Lịch sử trận đấu
- Server (triển khai phía DAO/Service): tổng hợp `matches` + `rounds` theo người dùng.  
- Client nhận dữ liệu dạng chuỗi, hiển thị bảng lịch sử. Ở màn chi tiết, mỗi vòng thể hiện:
  - Dải “Câu trả lời đúng” (chip màu).  
  - Thông tin “Bạn” và “Đối thủ”: câu trả lời (chip màu), thời gian, điểm.

---

## 5) Quy tắc điểm số

- Vòng đúng hoàn toàn: điểm = `1.0 - (time / 10000) * 0.5` (tối thiểu 0.5, tối đa 1.0).  
- Vòng sai: 0 điểm.  
- Trận:
  - Thắng: +10 điểm xếp hạng.
  - Thua: -5 điểm (không âm).
  - Hòa: mỗi bên +5.
  - Thoát giữa chừng: người còn lại +1, người thoát -1 (kết thúc `ABORTED`).

---

## 6) Trường hợp biên và xử lý lỗi

1) Mất kết nối trong trận:
   - `ClientHandler` phát hiện IO lỗi → `handleClientDisconnect()`:
     - Nếu đang có `GameSession`: gọi `handlePlayerQuit()` để kết thúc hợp lệ.
     - Set `OFFLINE`, broadcast `UPDATE_PLAYER_LIST`.
2) Một bên không gửi câu trả lời vòng:
   - Server timeout 15s → tự điền kết quả rỗng, đảm bảo vòng luôn kết thúc.
3) Popup kết quả vòng chưa đóng nhưng server đã gửi vòng mới:
   - Thiết kế ACK 2 phía/timeout 3s đảm bảo không sang vòng khi người chơi chưa “nhìn” kết quả vòng.
4) Tái đấu:
   - Chỉ mời khi người chơi chủ động → tránh tự bật popup hai bên.  
   - Khi đủ 2 bên đồng ý → vào game ngay; đóng mọi dialog cũ (client chủ động đóng khi nhận `GAME_START`).
5) Bấm X trên các dialog tái đấu:
   - Không gửi `LEAVE_REMATCH` tự động; server sẽ timeout đưa về sảnh, tránh “hiểu lầm là từ chối”.
6) Đồng bộ điểm hiển thị:
   - Server gửi điểm tổng ở `ROUND_RESULT`; client hiển thị trực tiếp điểm tổng → không cộng dồn nhầm.
7) Bảo toàn trạng thái UI khi thoát:
   - Client dừng tất cả timer, đóng dialog còn mở (`closeAllDialogs()`), reset label và panel trước khi rời game.

---

## 7) Cấu trúc DB

```
users(id, username, password, ranking_score, total_matches, wins)
matches(id, player1_id, player2_id, player1_final_score, player2_final_score, winner_id, status, start_time)
rounds(id, match_id, round_number, player1_round_score, player2_round_score)
```

Ràng buộc:
- `matches.player1_id/player2_id/winner_id` FK → `users.id`.
- `rounds.match_id` FK → `matches.id` (ON DELETE CASCADE).

---

## 8) Điểm mở rộng/tuỳ biến

- Thêm giới hạn ELO thay vì điểm cố định +10/-5/+5.
- Cho phép tạo phòng nhiều người (spectator) → mở rộng Protocol.
- Lưu chi tiết màu người chơi đã chọn vào `rounds` (hiện đang gửi trong lệnh, có thể thêm bảng phụ nếu muốn lưu).
- Đồng bộ FPS/animation UI cho đồng nhất giữa OS.

---

## 9) Sơ đồ trình tự rút gọn

```
Client A                 Server                      Client B
---------                ------                      --------
LOGIN  ------------->  auth OK
UPDATE_PLAYER_LIST <------------------------------ broadcast
INVITE::B ---------->                          INVITATION_RECEIVED::A
ACCEPT_INVITE::A ---->  create GameSession  <----
GAME_START  <-----------------------------------  GAME_START
ROUND_COLORS <-------------------------------  ROUND_COLORS
SUBMIT_ANSWER -------> aggregate    <--------- SUBMIT_ANSWER
ROUND_RESULT  <-------------------------------  ROUND_RESULT
ROUND_RESULT_ACK ----> wait 2 ACK / timeout <--- ROUND_RESULT_ACK
... 5 rounds ...
GAME_OVER    <-----------------------------------  GAME_OVER

Rematch:
A REMATCH -----> send REMATCH_REQUEST to B ----> [B confirm YES]
B REMATCH -----> start new game for both (no extra popup)
```

---

## 10) Quy ước mã nguồn liên quan

- `GameSession` là “nguồn sự thật” tiến trình trận: timer vòng (`roundTimer`), cờ `roundResultProcessed`, set trạng thái người chơi, phát lệnh.
- `ClientHandler` chỉ là “ống nối” phiên client với `GameSession` và các DAO, đồng thời quản lý login/logout/broadcast danh sách.
- Tránh logic UI ở `ClientController`: chỉ điều phối view, khóa mở dialog ở `GameView`/`HistoryView`.

---

## 11) Hướng dẫn chạy nhanh

1) MySQL: tạo DB `game_doan_mau`, chạy `database.sql`.
2) Sửa thông tin kết nối trong `src/data/impl/DatabaseConnector.java`.
3) Chạy `server/main/Server.main()`.
4) Chạy nhiều client `client/main/ClientMain.main()`.

---

Mọi thắc mắc hoặc góp ý, vui lòng mở issue/trao đổi trong dự án.


