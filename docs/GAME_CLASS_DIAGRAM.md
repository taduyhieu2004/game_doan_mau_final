# Biểu đồ lớp - Phần Chơi Game

Tài liệu này mô tả biểu đồ lớp (Class Diagram) cho phần chơi game trong dự án **Game Đoán Màu Online**, chia làm 2 phía: **Client** và **Server**.

---

## 1. Biểu đồ tổng quan (Mermaid)

```mermaid
classDiagram
    %% ========== CLIENT PHÍA ==========
    class GameView {
        -ClientController clientController
        -int currentRound
        -String[] targetColors
        -List~String~ selectedColors
        -boolean isMemorizingPhase
        -boolean isAnsweringPhase
        +startNewRound(String, String, String)
        +showRoundResult(int, float, float, String, String, long, long)
        +showGameOver(float, float, String, String)
        +cleanup()
    }
    
    class ClientController {
        -Client client
        -ViewController viewController
        -User currentUser
        -boolean inGame
        -String gameOpponent
        +handleServerMessage(String)
        +startNewRound(String, String, String)
        +quitMatch()
    }
    
    class ViewController {
        -ClientController clientController
        -JFrame mainFrame
        -GameView gameView
        +showGameView()
        +startNewRound(String, String, String)
        +showRoundResult(int, float, float, String, String, long, long)
    }
    
    class Client {
        -Socket socket
        -ClientController controller
        +sendSubmitAnswer(String, String, String, long)
        +sendRoundResultAck(int)
        +sendQuitMatch()
        +sendRematch()
    }
    
    class Protocol {
        <<utility>>
        +String DELIMITER
        +String GAME_START
        +String ROUND_COLORS
        +String SUBMIT_ANSWER
        +String ROUND_RESULT
        +String GAME_OVER
        +createGameStartCommand(String, String) String
        +createRoundColorsCommand(String, String, String) String
        +createSubmitAnswerCommand(String, String, String, long) String
        +parseCommand(String) String[]
    }
    
    class Particle {
        -float x, y
        -float vx, vy
        -Color color
        +update(int, int)
    }
    
    %% ========== SERVER PHÍA ==========
    class GameSession {
        -ClientHandler player1
        -ClientHandler player2
        -Match match
        -int currentRound
        -boolean gameInProgress
        -String[] currentColors
        -Map~ClientHandler, PlayerAnswer~ playerAnswers
        +startGame()
        +submitPlayerAnswer(ClientHandler, String, String, String, long)
        +submitRoundAck(ClientHandler, int)
        +handlePlayerQuit(ClientHandler)
        +handleRematchRequest(ClientHandler)
        -processRoundResults()
        -calculateScore(PlayerAnswer, String[])
        -endGame()
    }
    
    class ClientHandler {
        -Socket clientSocket
        -User currentUser
        -GameSession currentGameSession
        -boolean isLoggedIn
        +handleMessage(String)
        +sendMessage(String)
        +getCurrentUser() User
        +setCurrentGameSession(GameSession)
    }
    
    class Server {
        -List~ClientHandler~ connectedClients
        -ExecutorService clientThreadPool
        +findClientByUsername(String) ClientHandler
        +broadcastToAll(String)
    }
    
    class Match {
        -int id
        -int player1Id
        -int player2Id
        -Float player1FinalScore
        -Float player2FinalScore
        -Integer winnerId
        -MatchStatus status
        -List~Round~ rounds
        +calculatePlayerScore(int) float
    }
    
    class Round {
        -int id
        -int matchId
        -int roundNumber
        -float player1RoundScore
        -float player2RoundScore
        -String ansPlayer1
        -String ansPlayer2
        -String ansCorrect
        -Long timeAnsPlayer1
        -Long timeAnsPlayer2
    }
    
    class User {
        -int id
        -String username
        -int rankingScore
        -int totalMatches
        -int wins
        -PlayerStatus status
        +getWinRate() double
    }
    
    class PlayerStatus {
        <<enumeration>>
        ONLINE
        OFFLINE
        PLAYING
    }
    
    class MatchStatus {
        <<enumeration>>
        IN_PROGRESS
        COMPLETED
        ABORTED
    }
    
    class MatchDAO {
        <<interface>>
        +createMatch(Match) int
        +findById(int) Match
        +updateMatch(Match) boolean
        +getMatchesByPlayerId(int) List~Match~
    }
    
    class RoundDAO {
        <<interface>>
        +createRound(Round) boolean
        +getRoundsByMatchId(int) List~Round~
    }
    
    class PlayerAnswer {
        -String color1
        -String color2
        -String color3
        -long timeTaken
        +getColors() String[]
        +isEmpty() boolean
    }
    
    %% ========== QUAN HỆ CLIENT ==========
    GameView --> ClientController : uses
    ClientController --> ViewController : uses
    ClientController --> Client : uses
    ViewController --> GameView : manages
    Client --> ClientController : notifies
    ClientController --> Protocol : uses
    Client --> Protocol : uses
    GameView *-- Particle : contains
    
    %% ========== QUAN HỆ SERVER ==========
    GameSession --> ClientHandler : manages 2 players
    GameSession --> Server : uses
    GameSession --> Match : contains
    GameSession --> Round : creates
    GameSession --> PlayerAnswer : uses
    GameSession --> Protocol : uses
    GameSession --> MatchDAO : uses
    GameSession --> RoundDAO : uses
    ClientHandler --> GameSession : references
    ClientHandler --> User : references
    ClientHandler --> Protocol : uses
    Server --> ClientHandler : manages
    Match --> Round : contains
    Match --> MatchStatus : uses
    User --> PlayerStatus : uses
    GameSession *-- PlayerAnswer : contains
```

---

## 2. Mô tả chi tiết các lớp

### 2.1. Phía Client

#### **GameView** (extends JPanel)
- **Vai trò**: Giao diện người dùng cho trận đấu
- **Trách nhiệm chính**:
  - Hiển thị vòng chơi hiện tại (ghi nhớ 5s, trả lời 10s)
  - Quản lý animation và particle effects
  - Xử lý input từ người chơi (chọn màu)
  - Hiển thị kết quả vòng và kết thúc trận
- **Thuộc tính quan trọng**:
  - `currentRound`: Vòng hiện tại (1-5)
  - `targetColors`: 3 màu cần nhớ
  - `selectedColors`: Màu người chơi đã chọn
  - `isMemorizingPhase`, `isAnsweringPhase`: Trạng thái vòng chơi

#### **ClientController**
- **Vai trò**: Controller trung tâm phía client
- **Trách nhiệm chính**:
  - Nhận và xử lý lệnh từ server
  - Điều phối ViewController để cập nhật UI
  - Quản lý trạng thái game (inGame, gameOpponent)
- **Phương thức liên quan game**:
  - `handleGameStart()`: Bắt đầu trận đấu
  - `handleRoundColors()`: Nhận màu sắc vòng mới
  - `handleRoundResult()`: Xử lý kết quả vòng
  - `handleGameOver()`: Xử lý kết thúc trận

#### **ViewController**
- **Vai trò**: Quản lý chuyển đổi giữa các view
- **Trách nhiệm**: Chuyển đổi giữa LoginView, LobbyView, GameView, etc.

#### **Client** (Network Layer)
- **Vai trò**: Kết nối socket với server
- **Phương thức game**:
  - `sendSubmitAnswer()`: Gửi câu trả lời
  - `sendRoundResultAck()`: Xác nhận đã xem kết quả
  - `sendQuitMatch()`: Thoát trận
  - `sendRematch()`: Yêu cầu tái đấu

---

### 2.2. Phía Server

#### **GameSession**
- **Vai trò**: Quản lý logic trận đấu 1v1
- **Trách nhiệm chính**:
  - Quản lý 5 vòng chơi
  - Tạo màu ngẫu nhiên cho mỗi vòng
  - Thu thập và xử lý câu trả lời từ 2 người chơi
  - Tính điểm dựa trên độ chính xác và thời gian
  - Quản lý timeout (15s cho vòng, 3s cho ACK)
  - Xử lý tái đấu (rematch)
- **Thuộc tính quan trọng**:
  - `player1`, `player2`: Hai ClientHandler
  - `match`: Đối tượng Match lưu trận đấu
  - `currentRound`: Vòng hiện tại
  - `playerAnswers`: Map lưu câu trả lời từng người chơi
  - `answerLatch`: CountDownLatch chờ 2 câu trả lời
- **Phương thức chính**:
  - `startGame()`: Khởi động trận đấu
  - `startNextRound()`: Bắt đầu vòng mới
  - `submitPlayerAnswer()`: Nhận câu trả lời
  - `processRoundResults()`: Tính điểm và gửi kết quả
  - `calculateScore()`: Tính điểm dựa trên đáp án và thời gian
  - `endGame()`: Kết thúc trận, cập nhật DB

#### **ClientHandler** (implements Runnable)
- **Vai trò**: Xử lý kết nối từ một client
- **Trách nhiệm**:
  - Đọc/ghi socket
  - Parse lệnh từ Protocol
  - Định tuyến lệnh đến GameSession hoặc DAO
  - Quản lý trạng thái đăng nhập

#### **Server**
- **Vai trò**: Server chính lắng nghe kết nối
- **Trách nhiệm**:
  - Quản lý danh sách ClientHandler
  - Tìm client theo username
  - Broadcast tin nhắn đến tất cả client

---

#### **Protocol**
- **Vai trò**: Định nghĩa giao thức giao tiếp (dùng chung cho Client và Server)
- **Lệnh liên quan game**:
  - `GAME_START`: Bắt đầu trận
  - `ROUND_COLORS`: Gửi màu sắc vòng
  - `SUBMIT_ANSWER`: Gửi câu trả lời
  - `ROUND_RESULT`: Kết quả vòng
  - `ROUND_RESULT_ACK`: Xác nhận đã xem
  - `GAME_OVER`: Kết thúc trận
  - `QUIT_MATCH`: Thoát trận
  - `REMATCH`: Yêu cầu tái đấu

#### **Match**
- **Vai trò**: Model đại diện trận đấu
- **Thuộc tính**:
  - `player1Id`, `player2Id`: ID hai người chơi
  - `player1FinalScore`, `player2FinalScore`: Điểm cuối
  - `winnerId`: ID người thắng
  - `status`: Trạng thái (IN_PROGRESS, COMPLETED, ABORTED)
  - `rounds`: Danh sách 5 vòng
- **Phương thức**: `calculatePlayerScore()`: Tính tổng điểm một người chơi

#### **Round**
- **Vai trò**: Model đại diện một vòng chơi
- **Thuộc tính**:
  - `roundNumber`: Số thứ tự vòng (1-5)
  - `player1RoundScore`, `player2RoundScore`: Điểm vòng
  - `ansPlayer1`, `ansPlayer2`: Câu trả lời của mỗi người
  - `ansCorrect`: Câu trả lời đúng
  - `timeAnsPlayer1`, `timeAnsPlayer2`: Thời gian trả lời

#### **User**
- **Vai trò**: Model người chơi
- **Thuộc tính**: `rankingScore`, `totalMatches`, `wins`, `status`

#### **PlayerStatus** (Enum)
- `ONLINE`, `OFFLINE`, `PLAYING`

#### **MatchStatus** (Enum)
- `IN_PROGRESS`, `COMPLETED`, `ABORTED`

#### **MatchDAO** (Interface)
- **Vai trò**: Interface truy cập dữ liệu trận đấu
- **Phương thức**:
  - `createMatch()`: Tạo trận mới
  - `updateMatch()`: Cập nhật kết quả
  - `getMatchesByPlayerId()`: Lấy lịch sử trận

#### **RoundDAO** (Interface)
- **Vai trò**: Interface truy cập dữ liệu vòng chơi
- **Phương thức**:
  - `createRound()`: Lưu vòng chơi
  - `getRoundsByMatchId()`: Lấy tất cả vòng của trận

#### **PlayerAnswer** (Inner Class của GameSession)

- **Vai trò**: Lưu trữ câu trả lời tạm thời trong bộ nhớ
- **Thuộc tính**: `color1`, `color2`, `color3`, `timeTaken`
- **Sử dụng**: Lưu câu trả lời trước khi tính điểm và lưu vào Round

#### **Particle** (Inner Class của GameView)
- **Vai trò**: Hiệu ứng animation background
- **Thuộc tính**: Vị trí (x, y), vận tốc (vx, vy), màu sắc
- **Sử dụng**: Tạo hiệu ứng visual cho GameView

---

## 3. Luồng tương tác giữa các lớp

### 3.1. Bắt đầu trận đấu
```
ClientController → Client → Server (ClientHandler) → GameSession.startGame()
                                                      ↓
                                              Protocol.GAME_START
                                                      ↓
ClientController.handleGameStart() → ViewController.showGameView()
```

### 3.2. Vòng chơi
```
GameSession.startNextRound() → Protocol.ROUND_COLORS
                                      ↓
ClientController.handleRoundColors() → ViewController.startNewRound() → GameView.startNewRound()
                                                                              ↓
GameView (người chơi chọn màu) → Client.sendSubmitAnswer() → Server
                                                                  ↓
GameSession.submitPlayerAnswer() → processRoundResults() → RoundDAO.createRound()
                                                                  ↓
Protocol.ROUND_RESULT → ClientController.handleRoundResult() → GameView.showRoundResult()
                                                                              ↓
GameView (người chơi xem kết quả) → Client.sendRoundResultAck() → GameSession.submitRoundAck()
                                                                              ↓
GameSession.proceedNextRoundIfReady() → startNextRound() (vòng tiếp theo)
```

### 3.3. Kết thúc trận
```
GameSession.endGame() → MatchDAO.updateMatch()
                    → UserDAO.updateRankingScore()
                    → UserDAO.updateMatchStats()
                    ↓
Protocol.GAME_OVER → ClientController.handleGameOver() → GameView.showGameOver()
```

---

## 4. Ghi chú thiết kế

1. **GameSession là trung tâm logic**: Tất cả logic game (tính điểm, quản lý vòng, timeout) nằm ở GameSession
2. **Client chỉ hiển thị**: GameView chỉ chịu trách nhiệm UI, không có logic nghiệp vụ
3. **Protocol là cầu nối**: Tất cả giao tiếp client-server qua Protocol, đảm bảo đồng bộ
4. **DAO pattern**: GameSession sử dụng MatchDAO và RoundDAO để truy cập database, tách biệt logic nghiệp vụ và truy cập dữ liệu
5. **Inner classes**: PlayerAnswer (trong GameSession) và Particle (trong GameView) là helper classes, không cần expose ra ngoài

---

## 5. Danh sách quan hệ để vẽ biểu đồ

**Ký hiệu:**
- **1** = Association (quan hệ sử dụng)
- **2** = Aggregation (quan hệ "có", đối tượng con có thể tồn tại độc lập)
- **3** = Composition (quan hệ "chứa", đối tượng con không thể tồn tại độc lập)

### 5.1. Quan hệ phía Client

```
GameView 1 ClientController
ClientController 1 ViewController
ClientController 1 Client
ViewController 2 GameView
Client 1 ClientController
ClientController 1 Protocol
Client 1 Protocol
GameView 3 Particle
```

### 5.2. Quan hệ phía Server

```
GameSession 1 ClientHandler
GameSession 1 Server
GameSession 3 Match
GameSession 1 Round
GameSession 3 PlayerAnswer
GameSession 1 Protocol
GameSession 1 MatchDAO
GameSession 1 RoundDAO
ClientHandler 1 GameSession
ClientHandler 1 User
ClientHandler 1 Protocol
Server 2 ClientHandler
Match 3 Round
Match 1 MatchStatus
User 1 PlayerStatus
```

### 5.3. Giải thích các quan hệ đặc biệt

- **Composition (3)**:
  - `GameView 3 Particle`: Particle là inner class của GameView, không thể tồn tại độc lập
  - `GameSession 3 PlayerAnswer`: PlayerAnswer là inner class của GameSession, chỉ tồn tại trong phạm vi GameSession
  - `GameSession 3 Match`: GameSession tạo và quản lý Match, Match được tạo khi GameSession khởi tạo
  - `Match 3 Round`: Match chứa danh sách Round, Round không thể tồn tại nếu không có Match

- **Aggregation (2)**:
  - `ViewController 2 GameView`: ViewController quản lý GameView nhưng GameView có thể tồn tại độc lập
  - `Server 2 ClientHandler`: Server quản lý danh sách ClientHandler nhưng ClientHandler có thể tồn tại độc lập

- **Association (1)**: Tất cả các quan hệ còn lại là association (sử dụng, tham chiếu)

---

## 6. Tài liệu liên quan

- `docs/ARCHITECTURE_OVERVIEW.md`: Kiến trúc tổng quan
- `docs/PROJECT_FLOW.md`: Luồng xử lý chi tiết
- `README.md`: Hướng dẫn cài đặt và sử dụng

