# Biểu đồ tuần tự - Phần Chơi Game (PlantUML)

Tài liệu này chứa code PlantUML cho biểu đồ tuần tự phần chơi game. Bạn có thể copy code vào các công cụ hỗ trợ PlantUML như:
- [PlantUML Online Server](http://www.plantuml.com/plantuml/uml/)
- VS Code với extension PlantUML
- IntelliJ IDEA với PlantUML plugin

---

## 1. Bắt đầu trận đấu và vòng đầu tiên

```plantuml
@startuml
!theme plain
skinparam sequenceMessageAlign center
skinparam roundcorner 10

actor "Player" as Player
participant "GameView" as GV
participant "ClientController" as CC
participant "Client" as C
participant "ClientHandler" as CH
participant "GameSession" as GS
participant "MatchDAO" as MD

note over GS: Trận đấu được tạo khi\nchấp nhận lời mời

GS -> MD: 1. createMatch(match)
MD --> GS: 2. matchId

GS -> GS: 3. startGame()
GS -> CH: 4. sendMessage(GAME_START)

CH -> C: 5. GAME_START::player1::player2

C -> CC: 6. handleServerMessage(GAME_START)
CC -> CC: 7. handleGameStart()
CC -> GV: 8. showGameView()
GV -> GV: 9. resetGame()

note over GS: Bắt đầu vòng 1

GS -> GS: 10. startNextRound()
GS -> GS: 11. generateRandomColors()
GS -> CH: 12. sendMessage(ROUND_COLORS)

CH -> C: 13. ROUND_COLORS::color1::color2::color3

C -> CC: 14. handleServerMessage(ROUND_COLORS)
CC -> CC: 15. handleRoundColors()
CC -> GV: 16. startNewRound(color1, color2, color3)
GV -> Player: 17. Hiển thị pha ghi nhớ (5s)
GV -> GV: 18. Chuyển sang pha trả lời (10s)

@enduml
```

---

## 2. Vòng chơi: Gửi câu trả lời và xử lý kết quả

```plantuml
@startuml
!theme plain
skinparam sequenceMessageAlign center
skinparam roundcorner 10

actor "Player" as Player
participant "GameView" as GV
participant "ClientController" as CC
participant "Client" as C
participant "ClientHandler" as CH
participant "GameSession" as GS
participant "RoundDAO" as RD

note over Player: Người chơi chọn 3 màu\ntrong 10 giây

Player -> GV: 1. Chọn màu color1, color2, color3
GV -> GV: 2. Ghi nhận thời gian (timeTaken)
GV -> C: 3. sendSubmitAnswer(color1, color2, color3, timeTaken)

C -> CH: 4. SUBMIT_ANSWER::color1::color2::color3::timeTaken

CH -> GS: 5. submitPlayerAnswer(player, color1, color2, color3, timeTaken)

note over GS: Chờ cả 2 câu trả lời\nhoặc timeout 15s

GS -> GS: 6. answerLatch.countDown()

alt Cả hai đã trả lời
    GS -> GS: 7. answerLatch.getCount() == 0
    GS -> GS: 8. roundTimer.cancel()
    GS -> GS: 9. processRoundResults()
else Timeout 15 giây
    GS -> GS: 7. handleRoundTimeout()
    GS -> GS: 8. Tạo PlayerAnswer rỗng cho người chưa trả lời
    GS -> GS: 9. processRoundResults()
end

GS -> GS: 10. calculateScore(answer1, currentColors)
GS -> GS: 11. calculateScore(answer2, currentColors)
GS -> GS: 12. Chuẩn hóa điểm (1.0, 0.5, 0.0)

GS -> RD: 13. createRound(round)
RD --> GS: 14. success

GS -> GS: 15. match.calculatePlayerScore(player1Id)
GS -> GS: 16. match.calculatePlayerScore(player2Id)

GS -> CH: 17. sendMessage(ROUND_RESULT)

CH -> C: 18. ROUND_RESULT::round::score1::score2::ans1::ans2::time1::time2

C -> CC: 19. handleServerMessage(ROUND_RESULT)
CC -> CC: 20. handleRoundResult()
CC -> GV: 21. showRoundResult(round, myScore, opponentScore, ...)
GV -> Player: 22. Hiển thị popup kết quả vòng

note over Player: Người chơi xem kết quả\n(tự đóng sau 3s hoặc bấm OK)

Player -> GV: 23. Đóng popup (OK hoặc tự động)
GV -> C: 24. sendRoundResultAck(roundNumber)
C -> CH: 25. ROUND_RESULT_ACK::roundNumber

CH -> GS: 26. submitRoundAck(player, roundNumber)

note over GS: Chờ 2 ACK hoặc timeout 3s

alt Cả hai đã gửi ACK
    GS -> GS: 27. roundAcks.size() == 2
    GS -> GS: 28. currentRound++
    GS -> GS: 29. startNextRound() (vòng tiếp theo)
else Timeout 3 giây
    GS -> GS: 27. proceedNextRoundIfReady(forceByTimeout=true)
    GS -> GS: 28. currentRound++
    GS -> GS: 29. startNextRound() (vòng tiếp theo)
end

@enduml
```

---

## 3. Kết thúc trận đấu (sau 5 vòng)

```plantuml
@startuml
!theme plain
skinparam sequenceMessageAlign center
skinparam roundcorner 10

actor "Player" as Player
participant "GameView" as GV
participant "ClientController" as CC
participant "Client" as C
participant "ClientHandler" as CH
participant "GameSession" as GS
participant "MatchDAO" as MD
participant "UserDAO" as UD

note over GS: Sau vòng 5, currentRound > 5

GS -> GS: 1. endGame()
GS -> GS: 2. match.calculatePlayerScore(player1Id)
GS -> GS: 3. match.calculatePlayerScore(player2Id)

GS -> GS: 4. Xác định người thắng

GS -> MD: 5. updateMatch(match)
MD --> GS: 6. success

GS -> UD: 7. updateMatchStats(player1Id, won)
GS -> UD: 8. updateMatchStats(player2Id, won)
GS -> UD: 9. updateRankingScore(player1Id, newScore)
GS -> UD: 10. updateRankingScore(player2Id, newScore)

GS -> CH: 11. sendMessage(GAME_OVER)

CH -> C: 12. GAME_OVER::score1::score2::winner::result

C -> CC: 13. handleServerMessage(GAME_OVER)
CC -> CC: 14. handleGameOver()
CC -> CC: 15. inGame = false
CC -> GV: 16. showGameOver(myScore, opponentScore, winner, result)

GV -> Player: 17. Hiển thị dialog kết thúc trận

note over GS: Trạng thái người chơi\nđược cập nhật về ONLINE

GS -> GS: 18. player1.getCurrentUser().setStatus(ONLINE)
GS -> GS: 19. player2.getCurrentUser().setStatus(ONLINE)

@enduml
```

---

## 4. Biểu đồ tổng hợp (Tất cả các bước trong một diagram)

```plantuml
@startuml
!theme plain
skinparam sequenceMessageAlign center
skinparam roundcorner 10
autonumber

actor "Player" as Player
participant "GameView" as GV
participant "ClientController" as CC
participant "Client" as C
participant "ClientHandler" as CH
participant "GameSession" as GS
participant "MatchDAO" as MD
participant "RoundDAO" as RD
participant "UserDAO" as UD

== Bắt đầu trận đấu ==

GS -> MD: 1. createMatch(match)
MD --> GS: 2. matchId
GS -> GS: 3. startGame()
GS -> CH: 4. sendMessage(GAME_START)
CH -> C: 5. GAME_START::player1::player2
C -> CC: 6. handleServerMessage(GAME_START)
CC -> CC: 7. handleGameStart()
CC -> GV: 8. showGameView()
GV -> GV: 9. resetGame()

== Vòng chơi (lặp lại 5 lần) ==

GS -> GS: 10. startNextRound()
GS -> GS: 11. generateRandomColors()
GS -> CH: 12. sendMessage(ROUND_COLORS)
CH -> C: 13. ROUND_COLORS::color1::color2::color3
C -> CC: 14. handleServerMessage(ROUND_COLORS)
CC -> CC: 15. handleRoundColors()
CC -> GV: 16. startNewRound(color1, color2, color3)
GV -> Player: 17. Hiển thị pha ghi nhớ (5s)
GV -> GV: 18. Chuyển sang pha trả lời (10s)

Player -> GV: 19. Chọn màu color1, color2, color3
GV -> C: 20. sendSubmitAnswer(color1, color2, color3, timeTaken)
C -> CH: 21. SUBMIT_ANSWER::color1::color2::color3::timeTaken
CH -> GS: 22. submitPlayerAnswer(player, ...)

GS -> GS: 23. processRoundResults()
GS -> GS: 24. calculateScore(answer1, currentColors)
GS -> GS: 25. calculateScore(answer2, currentColors)
GS -> GS: 26. Chuẩn hóa điểm (1.0, 0.5, 0.0)
GS -> RD: 27. createRound(round)
RD --> GS: 28. success
GS -> GS: 29. match.calculatePlayerScore(player1Id)
GS -> GS: 30. match.calculatePlayerScore(player2Id)

GS -> CH: 31. sendMessage(ROUND_RESULT)
CH -> C: 32. ROUND_RESULT::round::score1::score2::...
C -> CC: 33. handleServerMessage(ROUND_RESULT)
CC -> CC: 34. handleRoundResult()
CC -> GV: 35. showRoundResult(...)
GV -> Player: 36. Hiển thị popup kết quả vòng

Player -> GV: 37. Đóng popup (OK hoặc tự động)
GV -> C: 38. sendRoundResultAck(roundNumber)
C -> CH: 39. ROUND_RESULT_ACK::roundNumber
CH -> GS: 40. submitRoundAck(player, roundNumber)

GS -> GS: 41. currentRound++
GS -> GS: 42. startNextRound() (vòng tiếp theo)

== Kết thúc trận đấu ==

GS -> GS: 43. endGame()
GS -> GS: 44. match.calculatePlayerScore(player1Id)
GS -> GS: 45. match.calculatePlayerScore(player2Id)
GS -> GS: 46. Xác định người thắng

GS -> MD: 47. updateMatch(match)
MD --> GS: 48. success
GS -> UD: 49. updateMatchStats(player1Id, won)
GS -> UD: 50. updateMatchStats(player2Id, won)
GS -> UD: 51. updateRankingScore(player1Id, newScore)
GS -> UD: 52. updateRankingScore(player2Id, newScore)

GS -> CH: 53. sendMessage(GAME_OVER)
CH -> C: 54. GAME_OVER::score1::score2::winner::result
C -> CC: 55. handleServerMessage(GAME_OVER)
CC -> CC: 56. handleGameOver()
CC -> CC: 57. inGame = false
CC -> GV: 58. showGameOver(myScore, opponentScore, winner, result)
GV -> Player: 59. Hiển thị dialog kết thúc trận

GS -> GS: 60. player1.getCurrentUser().setStatus(ONLINE)
GS -> GS: 61. player2.getCurrentUser().setStatus(ONLINE)

@enduml
```

---

## 5. Hướng dẫn sử dụng

### 5.1. Sử dụng với PlantUML Online

1. Truy cập: http://www.plantuml.com/plantuml/uml/
2. Copy một trong các đoạn code PlantUML ở trên
3. Paste vào editor
4. Xem kết quả render

### 5.2. Sử dụng với VS Code

1. Cài đặt extension "PlantUML" trong VS Code
2. Tạo file `.puml` hoặc `.plantuml`
3. Copy code PlantUML vào file
4. Nhấn `Alt+D` để preview hoặc `Ctrl+Shift+P` → "PlantUML: Export Current Diagram"

### 5.3. Sử dụng với IntelliJ IDEA

1. Cài đặt plugin "PlantUML integration"
2. Tạo file `.puml`
3. Copy code PlantUML vào file
4. Nhấn `Ctrl+Alt+U` để preview

### 5.4. Export sang hình ảnh

- **PNG**: Thêm `!define PNG` ở đầu file
- **SVG**: Thêm `!define SVG` ở đầu file
- **PDF**: Sử dụng công cụ command line của PlantUML

---

## 6. Ghi chú

- Các biểu đồ được chia thành 3 phần riêng biệt để dễ quản lý
- Biểu đồ tổng hợp (phần 4) chứa tất cả các bước nhưng có thể khó đọc hơn
- Bạn có thể tùy chỉnh theme và style bằng cách thay đổi `!theme` và `skinparam`

---

## 7. Tài liệu liên quan

- `docs/GAME_SEQUENCE_DIAGRAM.md`: Biểu đồ tuần tự dạng Mermaid
- `docs/GAME_CLASS_DIAGRAM.md`: Biểu đồ lớp cho phần chơi game
- `docs/ARCHITECTURE_OVERVIEW.md`: Kiến trúc tổng quan

