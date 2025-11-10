package server.game;

import server.main.Server;
import server.network.ClientHandler;
import data.dao.MatchDAO;
import data.dao.RoundDAO;
import data.dao.UserDAO;
import data.impl.MatchDAOImpl;
import data.impl.RoundDAOImpl;
import data.impl.UserDAOImpl;
import shared.model.*;
import shared.protocol.Protocol;

import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Quản lý một trận đấu giữa hai người chơi
 */
public class GameSession {
    private static final int TOTAL_ROUNDS = 5;
    private static final int REMATCH_TIMEOUT_SECONDS = 10;
    
    private ClientHandler player1;
    private ClientHandler player2;
    private Server server;
    
    private Match match;
    private int currentRound;
    private boolean gameInProgress;
    private boolean rematchInProgress;
    
    // Dữ liệu vòng chơi hiện tại
    private String[] currentColors;
    private Map<ClientHandler, PlayerAnswer> playerAnswers;
    private CountDownLatch answerLatch;
    private Timer roundTimer;
    private boolean roundResultProcessed;
    private Set<ClientHandler> roundAcks;
    private int lastResultRound;
    
    // Dữ liệu tái đấu
    private Set<ClientHandler> rematchRequests;
    private CountDownLatch rematchLatch;
    
    private MatchDAO matchDAO;
    private RoundDAO roundDAO;
    private UserDAO userDAO;
    
    public GameSession(ClientHandler player1, ClientHandler player2, Server server) {
        this.player1 = player1;
        this.player2 = player2;
        this.server = server;
        this.currentRound = 0;
        this.gameInProgress = false;
        this.rematchInProgress = false;
        this.playerAnswers = new HashMap<>();
        this.roundAcks = new HashSet<>();
        this.rematchRequests = new HashSet<>();
        
        this.matchDAO = new MatchDAOImpl();
        this.roundDAO = new RoundDAOImpl();
        this.userDAO = new UserDAOImpl();
        
        // Tạo trận đấu trong database
        this.match = new Match(player1.getCurrentUser().getId(), player2.getCurrentUser().getId());
        this.match.setStartTime(new Timestamp(System.currentTimeMillis()));
        int matchId = matchDAO.createMatch(this.match);
        this.match.setId(matchId);
    }
    
    /**
     * Bắt đầu trận đấu
     */
    public void startGame() {
        gameInProgress = true;
        currentRound = 1;
        
        // Gửi thông báo bắt đầu trận đấu
        String gameStartMessage = Protocol.createGameStartCommand(
            player1.getCurrentUser().getUsername(),
            player2.getCurrentUser().getUsername()
        );
        
        player1.sendMessage(gameStartMessage);
        player2.sendMessage(gameStartMessage);
        
        // Bắt đầu vòng đầu tiên
        startNextRound();
    }
    
    /**
     * Bắt đầu vòng chơi tiếp theo
     */
    private void startNextRound() {
        // Kiểm tra xem game còn đang chạy không
        if (!gameInProgress) {
            return; // Game đã bị hủy, không tiếp tục
        }
        
        if (currentRound > TOTAL_ROUNDS) {
            endGame();
            return;
        }
        
        // Tạo 3 màu ngẫu nhiên
        currentColors = generateRandomColors();
        playerAnswers.clear();
        roundResultProcessed = false;
        
        // Gửi màu sắc cho cả hai người chơi
        String colorsMessage = Protocol.createRoundColorsCommand(
            currentColors[0], currentColors[1], currentColors[2]
        );
        
        player1.sendMessage(colorsMessage);
        player2.sendMessage(colorsMessage);
        
        // Tạo latch để chờ câu trả lời từ cả hai người chơi
        answerLatch = new CountDownLatch(2);
        
        // Tạo timer để xử lý timeout (15 giây cho mỗi vòng)
        if (roundTimer != null) {
            roundTimer.cancel();
        }
        roundTimer = new Timer();
        roundTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                handleRoundTimeout();
            }
        }, 15000); // 15 giây timeout
    }
    
    /**
     * Xử lý khi hết thời gian vòng chơi
     */
    private void handleRoundTimeout() {
        System.out.println("vao day");
        synchronized (this) {
            // Kiểm tra xem game còn đang chạy không
            if (!gameInProgress) {
                return; // Game đã bị hủy, không xử lý timeout
            }
            
            if (roundResultProcessed) return;
            if (answerLatch.getCount() > 0) {
                // Xử lý những người chơi chưa trả lời
                if (!playerAnswers.containsKey(player1)) {
                    playerAnswers.put(player1, new PlayerAnswer("", "", "", 15000));
                }
                if (!playerAnswers.containsKey(player2)) {
                    playerAnswers.put(player2, new PlayerAnswer("", "", "", 15000));
                }
                
                answerLatch.countDown();
                answerLatch.countDown();
                
                processRoundResults();
            }
        }
    }
    
    /**
     * Xử lý câu trả lời từ người chơi
     */
    public void submitPlayerAnswer(ClientHandler player, String color1, String color2, String color3, long timeTaken) {
        synchronized (this) {
            // Kiểm tra xem game còn đang chạy không
            if (!gameInProgress) {
                return; // Game đã bị hủy, không xử lý câu trả lời
            }
            
            if (playerAnswers.containsKey(player)) {
                return; // Đã nhận câu trả lời từ người chơi này
            }
            
            playerAnswers.put(player, new PlayerAnswer(color1, color2, color3, timeTaken));
            answerLatch.countDown();
            
            // Nếu cả hai người chơi đã trả lời, xử lý kết quả
            if (answerLatch.getCount() == 0) {
                if (roundTimer != null) {
                    roundTimer.cancel();
                }
                processRoundResults();
            }
        }
    }
    
    /**
     * Xử lý kết quả vòng chơi
     */
    private void processRoundResults() {
        // Kiểm tra xem game còn đang chạy không
        if (!gameInProgress) {
            return; // Game đã bị hủy, không xử lý kết quả
        }
        
        if (roundResultProcessed) return;
        roundResultProcessed = true;
        PlayerAnswer answer1 = playerAnswers.get(player1);
        PlayerAnswer answer2 = playerAnswers.get(player2);
        
        // Tính điểm cho từng người chơi
        float score1 = calculateScore(answer1, currentColors);
        float score2 = calculateScore(answer2, currentColors);

        if (score1 == score2 && score2 == 0.0f){
            score1 = 0;
            score2 = 0;
        }
        else if (score1 > score2){
            score1 = 1.0f;
            score2 =0;
        }else if (score1 < score2) {
            score2 = 1.0f;
            score1 =0;
        }else {
            score2 = 0.5f;
            score1 = 0.5f;
        }
        // Lưu vòng chơi vào database với thông tin chi tiết
        Round round = new Round(match.getId(), currentRound, score1, score2);
        
        // Lưu câu trả lời đúng (format: "color1,color2,color3")
        String correctAnswer = String.join(",", currentColors);
        round.setAnsCorrect(correctAnswer);
        
        // Lưu câu trả lời của player 1
        if (answer1 != null && !answer1.isEmpty()) {
            round.setAnsPlayer1(answer1.toString());
            round.setTimeAnsPlayer1(answer1.timeTaken);
        } else {
            round.setAnsPlayer1("");
            round.setTimeAnsPlayer1(15000L); // Timeout
        }
        
        // Lưu câu trả lời của player 2
        if (answer2 != null && !answer2.isEmpty()) {
            round.setAnsPlayer2(answer2.toString());
            round.setTimeAnsPlayer2(answer2.timeTaken);
        } else {
            round.setAnsPlayer2("");
            round.setTimeAnsPlayer2(15000L); // Timeout
        }
        
        match.getRounds().add(round);
        
        // Lưu round vào database
        boolean success = roundDAO.createRound(round);
        if (!success) {
            System.err.println("Lỗi: Không thể lưu round " + currentRound + " vào database!");
            System.err.println("Round data: matchId=" + round.getMatchId() + 
                             ", roundNumber=" + round.getRoundNumber() +
                             ", ansPlayer1=" + round.getAnsPlayer1() +
                             ", ansPlayer2=" + round.getAnsPlayer2() +
                             ", ansCorrect=" + round.getAnsCorrect());
        } else {
            System.out.println("Đã lưu round " + currentRound + " vào database thành công");
        }

        // Tính điểm tổng cộng
        float totalScore1 = match.calculatePlayerScore(player1.getCurrentUser().getId());
        float totalScore2 = match.calculatePlayerScore(player2.getCurrentUser().getId());

        // Gửi kết quả vòng chơi với điểm tổng cộng (chỉ nếu game còn chạy)
        if (gameInProgress) {
            String roundResultMessage = Protocol.createRoundResultCommand(
                currentRound,
                totalScore1,
                totalScore2,
                answer1.toString(),
                answer2.toString(),
                answer1.timeTaken,
                answer2.timeTaken
            );
            
            player1.sendMessage(roundResultMessage);
            player2.sendMessage(roundResultMessage);
        }
        
        // Chuẩn bị chờ ACK từ hai bên hoặc timeout 3 giây (chỉ nếu game còn chạy)
        if (gameInProgress) {
            lastResultRound = currentRound;
            roundAcks.clear();
            Timer nextRoundTimer = new Timer();
            nextRoundTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    proceedNextRoundIfReady(true);
                }
            }, 3000);
        }
    }

    /**
     * Nhận ACK kết quả vòng từ một client
     */
    public synchronized void submitRoundAck(ClientHandler player, int roundNumber) {
        // Kiểm tra xem game còn đang chạy không
        if (!gameInProgress) {
            return; // Game đã bị hủy, không xử lý ACK
        }
        
        if (roundNumber != lastResultRound) return;
        roundAcks.add(player);
        proceedNextRoundIfReady(false);
    }

    private synchronized void proceedNextRoundIfReady(boolean forceByTimeout) {
        // Kiểm tra xem game còn đang chạy không
        if (!gameInProgress) {
            return; // Game đã bị hủy, không tiếp tục vòng tiếp theo
        }
        
        if (currentRound != lastResultRound) return; // đã sang vòng mới
        if (roundAcks.size() == 2 || forceByTimeout) {
            currentRound++;
            startNextRound();
        }
    }
    
    /**
     * Tính điểm cho câu trả lời của người chơi
     */
    private float calculateScore(PlayerAnswer answer, String[] correctColors) {
        if (answer == null || answer.isEmpty()) {
            return 0.0f;
        }

        Set<String> ans = new HashSet<>(Arrays.stream(answer.getColors()).toList());
        // Kiểm tra độ chính xác
        boolean isCorrect = ans.equals(new HashSet<>(Arrays.stream(correctColors).toList()));
        System.out.println(isCorrect);
        if (!isCorrect) {
            return 0.0f;
        }

        // Nếu đúng, điểm phụ thuộc vào thời gian (càng nhanh càng tốt)
        // Thời gian tối đa là 10 giây, điểm tối đa là 1.0
        long maxTime = 10000; // 10 giây
        long actualTime = Math.min(answer.timeTaken, maxTime);

        return 1.0f - (float) actualTime / maxTime * 0.5f; // Điểm từ 0.5 đến 1.0
    }
    
    /**
     * Kết thúc trận đấu
     */
    private void endGame() {
        gameInProgress = false;
        
        // Tính điểm tổng
        float totalScore1 = match.calculatePlayerScore(player1.getCurrentUser().getId());
        float totalScore2 = match.calculatePlayerScore(player2.getCurrentUser().getId());
        
        // Xác định người thắng
        String winner;
        String result;
        Integer winnerId = null;
        
        if (totalScore1 > totalScore2) {
            winner = player1.getCurrentUser().getUsername();
            winnerId = player1.getCurrentUser().getId();
            result = "Thắng";
            updateRankingScores(player1, player2, true);
        } else if (totalScore2 > totalScore1) {
            winner = player2.getCurrentUser().getUsername();
            winnerId = player2.getCurrentUser().getId();
            result = "Thắng";
            updateRankingScores(player2, player1, true);
        } else {
            winner = "Hòa";
            result = "Hòa";
            updateRankingScores(player1, player2, false);
        }
        
        // Cập nhật database
        match.setPlayer1FinalScore(totalScore1);
        match.setPlayer2FinalScore(totalScore2);
        match.setWinnerId(winnerId);
        match.setStatus(MatchStatus.COMPLETED);
        matchDAO.updateMatch(match);
        
        // Cập nhật thống kê người chơi
        userDAO.updateMatchStats(player1.getCurrentUser().getId(), totalScore1 >= totalScore2);
        userDAO.updateMatchStats(player2.getCurrentUser().getId(), totalScore2 >= totalScore1);
        
        // Gửi kết quả cuối cùng
        String gameOverMessage = Protocol.createGameOverCommand(
            totalScore1, totalScore2, winner, result
        );
        
        player1.sendMessage(gameOverMessage);
        player2.sendMessage(gameOverMessage);
        
        // Cập nhật trạng thái người chơi về ONLINE (nhưng chưa xóa game session vì có thể tái đấu)
        // Trạng thái sẽ được cập nhật khi về sảnh chờ (returnToLobby) hoặc khi tái đấu
        // Tuy nhiên, để đảm bảo danh sách người chơi được cập nhật ngay, ta cập nhật trạng thái
        // nhưng không xóa game session để có thể tái đấu
        player1.getCurrentUser().setStatus(PlayerStatus.ONLINE);
        player2.getCurrentUser().setStatus(PlayerStatus.ONLINE);
        
        // Broadcast cập nhật danh sách người chơi để hiển thị trạng thái ONLINE
        server.broadcastToAll(createPlayerListUpdate());
        
        // Không tự động gửi yêu cầu tái đấu; đợi người chơi chủ động gửi
        // Game session vẫn được giữ để có thể tái đấu
    }
    
    /**
     * Cập nhật điểm xếp hạng
     */
    private void updateRankingScores(ClientHandler winner, ClientHandler loser, boolean isWin) {
        if (isWin) {
            // Người thắng +10 điểm, người thua -5 điểm
            int newWinnerScore = winner.getCurrentUser().getRankingScore() + 10;
            int newLoserScore = Math.max(0, loser.getCurrentUser().getRankingScore() - 5);
            
            userDAO.updateRankingScore(winner.getCurrentUser().getId(), newWinnerScore);
            userDAO.updateRankingScore(loser.getCurrentUser().getId(), newLoserScore);
            
            winner.getCurrentUser().setRankingScore(newWinnerScore);
            loser.getCurrentUser().setRankingScore(newLoserScore);
        } else {
            // Hòa: cả hai +5 điểm
            int newScore1 = player1.getCurrentUser().getRankingScore() + 5;
            int newScore2 = player2.getCurrentUser().getRankingScore() + 5;
            
            userDAO.updateRankingScore(player1.getCurrentUser().getId(), newScore1);
            userDAO.updateRankingScore(player2.getCurrentUser().getId(), newScore2);
            
            player1.getCurrentUser().setRankingScore(newScore1);
            player2.getCurrentUser().setRankingScore(newScore2);
        }
    }
    
    /**
     * Bắt đầu quá trình tái đấu
     */
    // Khởi tạo quá trình tái đấu khi có người gửi yêu cầu
    private void startRematchInitiatedBy(ClientHandler requester) {
        rematchInProgress = true;
        rematchRequests.clear();
        rematchLatch = new CountDownLatch(2);
        rematchRequests.add(requester);
        rematchLatch.countDown();
        ClientHandler other = (requester == player1) ? player2 : player1;
        // Gửi yêu cầu cho người còn lại và tắt mọi dialog kết thúc trận phía họ bằng cách báo "đã nhận yêu cầu"
        other.sendMessage(Protocol.createRematchRequestCommand(requester.getCurrentUser().getUsername()));
        // Timeout chờ phản hồi
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                handleRematchTimeout();
            }
        }, REMATCH_TIMEOUT_SECONDS * 1000);
    }
    
    /**
     * Xử lý yêu cầu tái đấu
     */
    public void handleRematchRequest(ClientHandler player) {
        synchronized (this) {
            if (!rematchInProgress) {
                // Người chơi này khởi tạo tái đấu
                startRematchInitiatedBy(player);
                return;
            }
            // Đã có yêu cầu, đây là người còn lại đồng ý
            // Kiểm tra xem người chơi này đã gửi yêu cầu chưa (tránh duplicate)
            if (rematchRequests.contains(player)) {
                return; // Đã xử lý rồi, không xử lý lại
            }
            
            rematchRequests.add(player);
            rematchLatch.countDown();
            
            if (rematchLatch.getCount() == 0) {
                // Cả hai đều đồng ý -> bắt đầu game mới ngay, KHÔNG gửi REMATCH_RESPONSE để tránh popup thứ 2
                startNewGame();
            }
            // Nếu rematchLatch.getCount() > 0, nghĩa là chỉ có một người đồng ý
            // Không cần gửi REMATCH_RESPONSE vì người khởi tạo đã biết (họ đã gửi REMATCH_REQUEST)
            // REMATCH_RESPONSE chỉ được gửi khi người chơi chủ động chọn YES từ popup
        }
    }
    
    /**
     * Xử lý từ chối tái đấu
     */
    public void handleLeaveRematch(ClientHandler player) {
        if (!rematchInProgress) return;
        
        synchronized (this) {
            rematchInProgress = false;
            
            // Gửi phản hồi từ chối cho người chơi còn lại
            ClientHandler otherPlayer = (player == player1) ? player2 : player1;
            String response = Protocol.createRematchResponseCommand(player.getCurrentUser().getUsername(), false);
            otherPlayer.sendMessage(response);
            
            returnToLobby();
        }
    }
    
    /**
     * Xử lý timeout tái đấu
     */
    private void handleRematchTimeout() {
        synchronized (this) {
            if (rematchInProgress) {
                rematchInProgress = false;
                returnToLobby();
            }
        }
    }
    
    /**
     * Bắt đầu trận đấu mới
     */
    private void startNewGame() {
        rematchInProgress = false;
        
        // Tạo trận đấu mới
        Match newMatch = new Match(player1.getCurrentUser().getId(), player2.getCurrentUser().getId());
        newMatch.setStartTime(new Timestamp(System.currentTimeMillis()));
        int matchId = matchDAO.createMatch(newMatch);
        newMatch.setId(matchId);
        
        this.match = newMatch;
        this.currentRound = 1;
        this.gameInProgress = true;
        
        // Bắt đầu trận đấu mới
        startGame();
    }
    
    /**
     * Đưa người chơi về sảnh chờ
     */
    private void returnToLobby() {
        // Cập nhật trạng thái người chơi
        player1.getCurrentUser().setStatus(PlayerStatus.ONLINE);
        player2.getCurrentUser().setStatus(PlayerStatus.ONLINE);
        
        // Xóa game session
        player1.setCurrentGameSession(null);
        player2.setCurrentGameSession(null);
        
        // Cập nhật danh sách người chơi
        server.broadcastToAll(createPlayerListUpdate());
    }
    
    /**
     * Xử lý khi người chơi thoát trận
     */
    public void handlePlayerQuit(ClientHandler quitter) {
        if (!gameInProgress && !rematchInProgress) return;
        
        // Dừng tất cả timer đang chạy
        if (roundTimer != null) {
            roundTimer.cancel();
            roundTimer = null;
        }
        
        gameInProgress = false;
        rematchInProgress = false;
        
        ClientHandler winner = (quitter == player1) ? player2 : player1;
        
        // Cập nhật điểm xếp hạng
        int winnerNewScore = winner.getCurrentUser().getRankingScore() + 10;
        int quitterNewScore = Math.max(0, quitter.getCurrentUser().getRankingScore() - 5);
        
        userDAO.updateRankingScore(winner.getCurrentUser().getId(), winnerNewScore);
        userDAO.updateRankingScore(quitter.getCurrentUser().getId(), quitterNewScore);
        
        winner.getCurrentUser().setRankingScore(winnerNewScore);
        quitter.getCurrentUser().setRankingScore(quitterNewScore);
        
        // Cập nhật thống kê trận đấu (totalMatches và wins)
        userDAO.updateMatchStats(winner.getCurrentUser().getId(), true);  // Winner thắng
        userDAO.updateMatchStats(quitter.getCurrentUser().getId(), false); // Quitter thua
        
        // Cập nhật database
        match.setStatus(MatchStatus.ABORTED);
        match.setWinnerId(winner.getCurrentUser().getId());
        matchDAO.updateMatch(match);
        
        // Thông báo cho cả hai người chơi
        String quitMessage = Protocol.createMatchAbortedCommand(quitter.getCurrentUser().getUsername());
        winner.sendMessage(quitMessage);
        quitter.sendMessage(quitMessage); // Gửi cho cả người thoát để họ cũng về sảnh chờ
        
        // Đưa cả hai người chơi về sảnh chờ với trạng thái ONLINE
        winner.getCurrentUser().setStatus(PlayerStatus.ONLINE);
        winner.setCurrentGameSession(null);
        
        quitter.getCurrentUser().setStatus(PlayerStatus.ONLINE);
        quitter.setCurrentGameSession(null);
        
        // Cập nhật danh sách người chơi
        server.broadcastToAll(createPlayerListUpdate());
    }
    
    /**
     * Tạo màu sắc ngẫu nhiên
     */
    private String[] generateRandomColors() {
        String[] colors = {"Đỏ", "Xanh lá", "Xanh dương", "Vàng", "Tím", "Cam", "Hồng", "Nâu"};
        List<String> colorList = new ArrayList<>(Arrays.asList(colors));
        Collections.shuffle(colorList);
        
        return new String[]{colorList.get(0), colorList.get(1), colorList.get(2)};
    }
    
    /**
     * Tạo cập nhật danh sách người chơi
     */
    private String createPlayerListUpdate() {
        List<User> allUsers = userDAO.getAllUsers();
        StringBuilder playerListData = new StringBuilder();
        
        // Tạo map để tra cứu trạng thái online nhanh
        Map<String, PlayerStatus> onlineStatusMap = new HashMap<>();
        List<ClientHandler> connectedClients = server.getConnectedClients();
        
        for (ClientHandler client : connectedClients) {
            if (client.isLoggedIn() && client.getCurrentUser() != null) {
                onlineStatusMap.put(client.getCurrentUser().getUsername(), client.getCurrentUser().getStatus());
            }
        }
        
        for (int i = 0; i < allUsers.size(); i++) {
            User user = allUsers.get(i);
            if (i > 0) playerListData.append(";");
            
            // Sử dụng trạng thái từ memory nếu user đang online, ngược lại dùng OFFLINE
            PlayerStatus status = onlineStatusMap.getOrDefault(user.getUsername(), PlayerStatus.OFFLINE);
            
            playerListData.append(user.getUsername())
                         .append(",").append(user.getRankingScore())
                         .append(",").append(status.getDisplayName());
        }
        
        return Protocol.createUpdatePlayerListCommand(playerListData.toString());
    }
    
    /**
     * Class lưu trữ câu trả lời của người chơi
     */
    private static class PlayerAnswer {
        String color1, color2, color3;
        long timeTaken;
        
        PlayerAnswer(String color1, String color2, String color3, long timeTaken) {
            this.color1 = color1;
            this.color2 = color2;
            this.color3 = color3;
            this.timeTaken = timeTaken;
        }
        
        String[] getColors() {
            return new String[]{color1, color2, color3};
        }
        
        boolean isEmpty() {
            return color1.isEmpty() && color2.isEmpty() && color3.isEmpty();
        }
        
        @Override
        public String toString() {
            return color1 + "," + color2 + "," + color3;
        }
    }
}
