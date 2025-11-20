# Biểu đồ tuần tự - Phần Chơi Game

Tài liệu này mô tả biểu đồ tuần tự (Sequence Diagram) cho phần chơi game trong dự án **Game Đoán Màu Online**, mô tả chi tiết luồng tương tác giữa các đối tượng từ lúc bắt đầu trận đến kết thúc.

---

## 1. Biểu đồ tuần tự tổng quan (Mermaid)

### 1.1. Bắt đầu trận đấu và vòng đầu tiên

```mermaid
sequenceDiagram
    autonumber
    actor Player as Player
    participant GV as GameView
    participant CC as ClientController
    participant C as Client
    participant CH as ClientHandler
    participant GS as GameSession
    participant MD as MatchDAO
    
    Note over GS: Trận đấu được tạo khi<br/>chấp nhận lời mời
    
    GS->>MD: 1. createMatch(match)
    MD-->>GS: 2. matchId
    
    GS->>GS: 3. startGame()
    GS->>CH: 4. sendMessage(GAME_START)
    
    CH->>C: 5. GAME_START::player1::player2
    
    C->>CC: 6. handleServerMessage(GAME_START)
    CC->>CC: 7. handleGameStart()
    CC->>GV: 8. showGameView()
    GV->>GV: 9. resetGame()
    
    Note over GS: Bắt đầu vòng 1
    GS->>GS: 10. startNextRound()
    GS->>GS: 11. generateRandomColors()
    GS->>CH: 12. sendMessage(ROUND_COLORS)
    
    CH->>C: 13. ROUND_COLORS::color1::color2::color3
    
    C->>CC: 14. handleServerMessage(ROUND_COLORS)
    CC->>CC: 15. handleRoundColors()
    CC->>GV: 16. startNewRound(color1, color2, color3)
    GV->>Player: 17. Hiển thị pha ghi nhớ (5s)
    GV->>GV: 18. Chuyển sang pha trả lời (10s)
```

### 1.2. Vòng chơi: Gửi câu trả lời và xử lý kết quả

```mermaid
sequenceDiagram
    autonumber
    actor Player as Player
    participant GV as GameView
    participant CC as ClientController
    participant C as Client
    participant CH as ClientHandler
    participant GS as GameSession
    participant RD as RoundDAO
    
    Note over Player: Người chơi chọn 3 màu<br/>trong 10 giây
    
    Player->>GV: 1. Chọn màu color1, color2, color3
    GV->>GV: 2. Ghi nhận thời gian (timeTaken)
    GV->>C: 3. sendSubmitAnswer(color1, color2, color3, timeTaken)
    
    C->>CH: 4. SUBMIT_ANSWER::color1::color2::color3::timeTaken
    
    CH->>GS: 5. submitPlayerAnswer(player, color1, color2, color3, timeTaken)
    
    Note over GS: Chờ cả 2 câu trả lời<br/>hoặc timeout 15s
    
    GS->>GS: 6. answerLatch.countDown()
    
    alt Cả hai đã trả lời
        GS->>GS: 7. answerLatch.getCount() == 0
        GS->>GS: 8. roundTimer.cancel()
        GS->>GS: 9. processRoundResults()
    else Timeout 15 giây
        GS->>GS: 7. handleRoundTimeout()
        GS->>GS: 8. Tạo PlayerAnswer rỗng cho người chưa trả lời
        GS->>GS: 9. processRoundResults()
    end
    
    GS->>GS: 10. calculateScore(answer1, currentColors)
    GS->>GS: 11. calculateScore(answer2, currentColors)
    GS->>GS: 12. Chuẩn hóa điểm (1.0, 0.5, 0.0)
    
    GS->>RD: 13. createRound(round)
    RD-->>GS: 14. success
    
    GS->>GS: 15. match.calculatePlayerScore(player1Id)
    GS->>GS: 16. match.calculatePlayerScore(player2Id)
    
    GS->>CH: 17. sendMessage(ROUND_RESULT)
    
    CH->>C: 18. ROUND_RESULT::round::score1::score2::ans1::ans2::time1::time2
    
    C->>CC: 19. handleServerMessage(ROUND_RESULT)
    CC->>CC: 20. handleRoundResult()
    CC->>GV: 21. showRoundResult(round, myScore, opponentScore, ...)
    GV->>Player: 22. Hiển thị popup kết quả vòng
    
    Note over Player: Người chơi xem kết quả<br/>(tự đóng sau 3s hoặc bấm OK)
    
    Player->>GV: 23. Đóng popup (OK hoặc tự động)
    GV->>C: 24. sendRoundResultAck(roundNumber)
    C->>CH: 25. ROUND_RESULT_ACK::roundNumber
    
    CH->>GS: 26. submitRoundAck(player, roundNumber)
    
    Note over GS: Chờ 2 ACK hoặc timeout 3s
    
    alt Cả hai đã gửi ACK
        GS->>GS: 27. roundAcks.size() == 2
        GS->>GS: 28. currentRound++
        GS->>GS: 29. startNextRound() (vòng tiếp theo)
    else Timeout 3 giây
        GS->>GS: 27. proceedNextRoundIfReady(forceByTimeout=true)
        GS->>GS: 28. currentRound++
        GS->>GS: 29. startNextRound() (vòng tiếp theo)
    end
```

### 1.3. Kết thúc trận đấu (sau 5 vòng)

```mermaid
sequenceDiagram
    autonumber
    actor Player as Player
    participant GV as GameView
    participant CC as ClientController
    participant C as Client
    participant CH as ClientHandler
    participant GS as GameSession
    participant MD as MatchDAO
    participant UD as UserDAO
    
    Note over GS: Sau vòng 5, currentRound > 5
    
    GS->>GS: 1. endGame()
    GS->>GS: 2. match.calculatePlayerScore(player1Id)
    GS->>GS: 3. match.calculatePlayerScore(player2Id)
    
    GS->>GS: 4. Xác định người thắng
    
    GS->>MD: 5. updateMatch(match)
    MD-->>GS: 6. success
    
    GS->>UD: 7. updateMatchStats(player1Id, won)
    GS->>UD: 8. updateMatchStats(player2Id, won)
    GS->>UD: 9. updateRankingScore(player1Id, newScore)
    GS->>UD: 10. updateRankingScore(player2Id, newScore)
    
    GS->>CH: 11. sendMessage(GAME_OVER)
    
    CH->>C: 12. GAME_OVER::score1::score2::winner::result
    
    C->>CC: 13. handleServerMessage(GAME_OVER)
    CC->>CC: 14. handleGameOver()
    CC->>CC: 15. inGame = false
    CC->>GV: 16. showGameOver(myScore, opponentScore, winner, result)
    
    GV->>Player: 17. Hiển thị dialog kết thúc trận
    
    Note over GS: Trạng thái người chơi<br/>được cập nhật về ONLINE
    GS->>GS: 18. player1.getCurrentUser().setStatus(ONLINE)
    GS->>GS: 19. player2.getCurrentUser().setStatus(ONLINE)
```

---

## 2. Mô tả chi tiết các bước

### 2.1. Bắt đầu trận đấu

1. **GameSession được tạo**: Khi một người chơi chấp nhận lời mời thách đấu, `ClientHandler` tạo `GameSession` mới với 2 `ClientHandler` (player1 và player2).

2. **Tạo Match trong database**: 
   - `GameSession` gọi `MatchDAO.createMatch()` để tạo bản ghi trận đấu
   - Nhận về `matchId` để liên kết các vòng chơi sau này

3. **Gửi GAME_START**:
   - `GameSession.startGame()` gửi lệnh `GAME_START` đến cả 2 client
   - Client nhận lệnh, `ClientController` xử lý và chuyển sang `GameView`

4. **Bắt đầu vòng 1**:
   - `GameSession.startNextRound()` tạo 3 màu ngẫu nhiên
   - Gửi `ROUND_COLORS` đến cả 2 client
   - Client hiển thị pha ghi nhớ (5 giây) rồi chuyển sang pha trả lời (10 giây)

### 2.2. Vòng chơi (lặp lại 5 lần)

#### Bước 1: Người chơi gửi câu trả lời
- Người chơi chọn 3 màu trong `GameView` (10 giây)
- `GameView` ghi nhận thời gian từ lúc bắt đầu pha trả lời
- Gửi `SUBMIT_ANSWER` qua `Client` đến server

#### Bước 2: Server thu thập câu trả lời
- `ClientHandler` nhận lệnh và gọi `GameSession.submitPlayerAnswer()`
- `GameSession` lưu câu trả lời vào `Map<ClientHandler, PlayerAnswer>`
- Sử dụng `CountDownLatch` để chờ cả 2 câu trả lời
- Nếu timeout 15 giây, tự động tạo câu trả lời rỗng cho người chưa trả lời

#### Bước 3: Tính điểm và lưu kết quả
- `GameSession.processRoundResults()`:
  - Tính điểm cho mỗi người chơi dựa trên độ chính xác và thời gian
  - Chuẩn hóa điểm về {1.0, 0.5, 0.0}
  - Tạo đối tượng `Round` với đầy đủ thông tin
  - Gọi `RoundDAO.createRound()` để lưu vào database
  - Tính điểm tổng tích lũy đến hiện tại

#### Bước 4: Gửi kết quả vòng
- `GameSession` gửi `ROUND_RESULT` đến cả 2 client với:
  - Số vòng
  - Điểm tổng của mỗi người chơi
  - Câu trả lời của mỗi người
  - Thời gian trả lời của mỗi người

#### Bước 5: Client hiển thị kết quả
- `ClientController` nhận `ROUND_RESULT` và gọi `GameView.showRoundResult()`
- `GameView` hiển thị popup với kết quả vòng
- Popup tự đóng sau 3 giây hoặc khi người chơi bấm OK

#### Bước 6: Xác nhận đã xem kết quả
- Khi popup đóng, `GameView` gửi `ROUND_RESULT_ACK` đến server
- `GameSession` chờ cả 2 ACK hoặc timeout 3 giây
- Sau khi đủ ACK hoặc timeout, chuyển sang vòng tiếp theo

### 2.3. Kết thúc trận đấu

1. **Sau vòng 5**: `GameSession` phát hiện `currentRound > 5`, gọi `endGame()`

2. **Tính điểm cuối cùng**:
   - Tính tổng điểm của cả 2 người chơi qua 5 vòng
   - Xác định người thắng (hoặc hòa)

3. **Cập nhật database**:
   - `MatchDAO.updateMatch()`: Cập nhật kết quả trận đấu
   - `UserDAO.updateMatchStats()`: Cập nhật số trận và số thắng
   - `UserDAO.updateRankingScore()`: Cập nhật điểm xếp hạng (+10 thắng, -5 thua, +5 hòa)

4. **Gửi GAME_OVER**:
   - `GameSession` gửi `GAME_OVER` đến cả 2 client
   - Client hiển thị dialog kết thúc trận với kết quả cuối cùng

5. **Cập nhật trạng thái**:
   - Trạng thái người chơi được đặt về `ONLINE`
   - `GameSession` vẫn được giữ để có thể tái đấu

---

## 3. Biểu đồ tuần tự dạng text (để vẽ thủ công)

### 3.1. Bắt đầu trận và vòng đầu tiên

```
GameSession → MatchDAO: createMatch(match)
MatchDAO → GameSession: matchId
GameSession → GameSession: startGame()
GameSession → ClientHandler1: sendMessage(GAME_START)
GameSession → ClientHandler2: sendMessage(GAME_START)
ClientHandler1 → Client: GAME_START::player1::player2
ClientHandler2 → Client: GAME_START::player1::player2
Client → ClientController: handleServerMessage(GAME_START)
ClientController → ClientController: handleGameStart()
ClientController → GameView: showGameView()
GameView → GameView: resetGame()

GameSession → GameSession: startNextRound()
GameSession → GameSession: generateRandomColors()
GameSession → ClientHandler1: sendMessage(ROUND_COLORS)
GameSession → ClientHandler2: sendMessage(ROUND_COLORS)
ClientHandler1 → Client: ROUND_COLORS::color1::color2::color3
ClientHandler2 → Client: ROUND_COLORS::color1::color2::color3
Client → ClientController: handleServerMessage(ROUND_COLORS)
ClientController → ClientController: handleRoundColors()
ClientController → GameView: startNewRound(color1, color2, color3)
GameView → GameView: Hiển thị pha ghi nhớ (5s)
GameView → GameView: Chuyển sang pha trả lời (10s)
```

### 3.2. Vòng chơi: Gửi câu trả lời

```
GameView → GameView: Người chơi chọn màu
GameView → GameView: Ghi nhận thời gian (timeTaken)
GameView → Client: sendSubmitAnswer(color1, color2, color3, timeTaken)
Client → ClientHandler1: SUBMIT_ANSWER::color1::color2::color3::timeTaken
Client → ClientHandler2: SUBMIT_ANSWER::color1::color2::color3::timeTaken
ClientHandler1 → GameSession: submitPlayerAnswer(player1, color1, color2, color3, timeTaken)
ClientHandler2 → GameSession: submitPlayerAnswer(player2, color1, color2, color3, timeTaken)
GameSession → GameSession: answerLatch.countDown() (2 lần)

[Chờ cả 2 câu trả lời hoặc timeout 15s]

GameSession → GameSession: answerLatch.getCount() == 0 (hoặc timeout)
GameSession → GameSession: roundTimer.cancel()
GameSession → GameSession: processRoundResults()
GameSession → GameSession: calculateScore(answer1, currentColors)
GameSession → GameSession: calculateScore(answer2, currentColors)
GameSession → GameSession: Chuẩn hóa điểm (1.0, 0.5, 0.0)
GameSession → RoundDAO: createRound(round)
RoundDAO → GameSession: success
GameSession → GameSession: match.calculatePlayerScore(player1Id)
GameSession → GameSession: match.calculatePlayerScore(player2Id)
GameSession → ClientHandler1: sendMessage(ROUND_RESULT)
GameSession → ClientHandler2: sendMessage(ROUND_RESULT)
ClientHandler1 → Client: ROUND_RESULT::round::score1::score2::ans1::ans2::time1::time2
ClientHandler2 → Client: ROUND_RESULT::round::score1::score2::ans1::ans2::time1::time2
Client → ClientController: handleServerMessage(ROUND_RESULT)
ClientController → ClientController: handleRoundResult()
ClientController → GameView: showRoundResult(round, myScore, opponentScore, ...)
GameView → GameView: Hiển thị popup kết quả vòng

[Người chơi xem kết quả - tự đóng sau 3s hoặc bấm OK]

GameView → Client: sendRoundResultAck(roundNumber)
Client → ClientHandler1: ROUND_RESULT_ACK::roundNumber
Client → ClientHandler2: ROUND_RESULT_ACK::roundNumber
ClientHandler1 → GameSession: submitRoundAck(player1, roundNumber)
ClientHandler2 → GameSession: submitRoundAck(player2, roundNumber)

[Chờ 2 ACK hoặc timeout 3s]

GameSession → GameSession: roundAcks.size() == 2 (hoặc timeout)
GameSession → GameSession: currentRound++
GameSession → GameSession: startNextRound() (vòng tiếp theo)
```

### 3.3. Kết thúc trận đấu

```
GameSession → GameSession: endGame() [sau vòng 5]
GameSession → GameSession: match.calculatePlayerScore(player1Id)
GameSession → GameSession: match.calculatePlayerScore(player2Id)
GameSession → GameSession: Xác định người thắng
GameSession → MatchDAO: updateMatch(match)
MatchDAO → GameSession: success
GameSession → UserDAO: updateMatchStats(player1Id, won)
GameSession → UserDAO: updateMatchStats(player2Id, won)
GameSession → UserDAO: updateRankingScore(player1Id, newScore)
GameSession → UserDAO: updateRankingScore(player2Id, newScore)
GameSession → ClientHandler1: sendMessage(GAME_OVER)
GameSession → ClientHandler2: sendMessage(GAME_OVER)
ClientHandler1 → Client: GAME_OVER::score1::score2::winner::result
ClientHandler2 → Client: GAME_OVER::score1::score2::winner::result
Client → ClientController: handleServerMessage(GAME_OVER)
ClientController → ClientController: handleGameOver()
ClientController → ClientController: inGame = false
ClientController → GameView: showGameOver(myScore, opponentScore, winner, result)
GameView → GameView: Hiển thị dialog kết thúc trận
GameSession → GameSession: player1.getCurrentUser().setStatus(ONLINE)
GameSession → GameSession: player2.getCurrentUser().setStatus(ONLINE)
```

---

## 4. Ghi chú quan trọng

1. **Đồng bộ hóa**: `GameSession` sử dụng `synchronized` và `CountDownLatch` để đảm bảo xử lý đúng thứ tự

2. **Timeout xử lý**:
   - 15 giây cho mỗi vòng: Nếu người chơi không trả lời, tự động tạo câu trả lời rỗng
   - 3 giây cho ACK: Đảm bảo game không bị "kẹt" nếu một client không gửi ACK

3. **Điểm số**:
   - Điểm vòng được tính dựa trên độ chính xác và thời gian
   - Sau đó được chuẩn hóa về {1.0, 0.5, 0.0} để dễ cộng dồn
   - Điểm tổng được tính tích lũy qua 5 vòng

4. **Lưu trữ dữ liệu**:
   - Mỗi vòng được lưu vào database ngay sau khi tính điểm
   - Trận đấu được cập nhật khi kết thúc
   - Thống kê người chơi được cập nhật sau mỗi trận

---

## 5. Tài liệu liên quan

- `docs/GAME_CLASS_DIAGRAM.md`: Biểu đồ lớp cho phần chơi game
- `docs/ARCHITECTURE_OVERVIEW.md`: Kiến trúc tổng quan
- `docs/PROJECT_FLOW.md`: Luồng xử lý chi tiết

