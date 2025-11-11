package server.network;

import server.main.Server;
import server.game.GameSession;
import data.dao.UserDAO;
import data.dao.MatchDAO;
import data.dao.RoundDAO;
import data.impl.UserDAOImpl;
import data.impl.MatchDAOImpl;
import data.impl.RoundDAOImpl;
import shared.model.Match;
import shared.model.User;
import shared.model.PlayerStatus;
import shared.protocol.Protocol;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Xử lý kết nối từ một client
 */
public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private Server server;
    private BufferedReader reader;
    private PrintWriter writer;
    private User currentUser;
    private GameSession currentGameSession;
    private boolean isLoggedIn;
    private boolean isRunning;
    
    private UserDAO userDAO;
    private MatchDAO matchDAO;
    
    public ClientHandler(Socket clientSocket, Server server) {
        this.clientSocket = clientSocket;
        this.server = server;
        this.isLoggedIn = false;
        this.isRunning = true;
        this.userDAO = new UserDAOImpl();
        this.matchDAO = new MatchDAOImpl();
        
        try {
            this.reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            this.writer = new PrintWriter(clientSocket.getOutputStream(), true);
        } catch (IOException e) {
            System.err.println("Lỗi khởi tạo ClientHandler: " + e.getMessage());
        }
    }
    
    @Override
    public void run() {
        try {
            String message;
            while (isRunning && (message = reader.readLine()) != null) {
                handleMessage(message);
            }
        } catch (IOException e) {
            if (isRunning) {
                System.err.println("Lỗi đọc tin nhắn từ client: " + e.getMessage());
                handleClientDisconnect();
            }
        } finally {
            disconnect();
        }
    }
    
    /**
     * Xử lý tin nhắn từ client
     */
    private void handleMessage(String message) {
        System.out.println("Nhận tin nhắn từ " + getClientInfo() + ": " + message);
        
        String[] parts = Protocol.parseCommand(message);
        if (parts.length == 0) return;
        
        String command = parts[0];
        
        try {
            switch (command) {
                case Protocol.REGISTER:
                    handleRegister(parts);
                    break;
                case Protocol.LOGIN:
                    handleLogin(parts);
                    break;
                case Protocol.LOGOUT:
                    handleLogout();
                    break;
                case Protocol.INVITE:
                    handleInvite(parts);
                    break;
                case Protocol.ACCEPT_INVITE:
                    handleAcceptInvite(parts);
                    break;
                case Protocol.REJECT_INVITE:
                    handleRejectInvite(parts);
                    break;
                case Protocol.SUBMIT_ANSWER:
                    handleSubmitAnswer(parts);
                    break;
                case Protocol.ROUND_RESULT_ACK:
                    handleRoundResultAck(parts);
                    break;
                case Protocol.QUIT_MATCH:
                    handleQuitMatch();
                    break;
                case Protocol.REMATCH:
                    handleRematch();
                    break;
                case Protocol.LEAVE_REMATCH:
                    handleLeaveRematch();
                    break;
                case Protocol.GET_LEADERBOARD:
                    handleGetLeaderboard();
                    break;
                case Protocol.GET_MATCH_HISTORY:
                    handleGetMatchHistory();
                    break;
                default:
                    sendMessage(Protocol.createErrorCommand("Lệnh không hợp lệ: " + command));
            }
        } catch (Exception e) {
            System.err.println("Lỗi xử lý lệnh " + command + ": " + e.getMessage());
            sendMessage(Protocol.createErrorCommand("Lỗi xử lý lệnh: " + e.getMessage()));
        }
    }
    
    /**
     * Xử lý đăng ký
     */
    private void handleRegister(String[] parts) {
        if (parts.length != 3) {
            sendMessage(Protocol.REGISTER_FAIL + Protocol.DELIMITER + "Thiếu thông tin đăng ký");
            return;
        }
        
        String username = parts[1];
        String password = parts[2];
        
        if (userDAO.usernameExists(username)) {
            sendMessage(Protocol.REGISTER_FAIL + Protocol.DELIMITER + "Tên đăng nhập đã tồn tại");
            return;
        }
        
        String hashedPassword = hashPassword(password);
        User newUser = new User(username, hashedPassword);
        
        if (userDAO.createUser(newUser)) {
            sendMessage(Protocol.REGISTER_SUCCESS + Protocol.DELIMITER + "Đăng ký thành công");
        } else {
            sendMessage(Protocol.REGISTER_FAIL + Protocol.DELIMITER + "Lỗi tạo tài khoản");
        }
    }
    
    /**
     * Xử lý đăng nhập
     */
    private void handleLogin(String[] parts) {
        if (parts.length != 3) {
            sendMessage(Protocol.LOGIN_FAIL + Protocol.DELIMITER + "Thiếu thông tin đăng nhập");
            return;
        }
        
        String username = parts[1];
        String password = parts[2];
        
        // Kiểm tra xem user đã đăng nhập ở nơi khác chưa
        ClientHandler existingClient = server.findClientByUsername(username);
        if (existingClient != null) {
            sendMessage(Protocol.LOGIN_FAIL + Protocol.DELIMITER + "Tài khoản đã đăng nhập ở nơi khác");
            return;
        }
        
        String hashedPassword = hashPassword(password);
        User user = userDAO.authenticate(username, hashedPassword);
        
        if (user != null) {
            this.currentUser = user;
            this.currentUser.setStatus(PlayerStatus.ONLINE);
            this.isLoggedIn = true;
            
            System.out.println("User " + username + " đã đăng nhập thành công, trạng thái: " + this.currentUser.getStatus());
            
            sendMessage(Protocol.LOGIN_SUCCESS + Protocol.DELIMITER + "Đăng nhập thành công");
            
            // Delay nhỏ để đảm bảo client đã được thêm vào danh sách
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            broadcastPlayerListUpdate();
        } else {
            sendMessage(Protocol.LOGIN_FAIL + Protocol.DELIMITER + "Tên đăng nhập hoặc mật khẩu không đúng");
        }
    }
    
    /**
     * Xử lý đăng xuất
     */
    private void handleLogout() {
        if (currentUser != null) {
            // Nếu đang trong trận đấu, xử lý thoát trận
            if (currentGameSession != null) {
                handleQuitMatch();
            }
            
            currentUser.setStatus(PlayerStatus.OFFLINE);
            currentUser = null;
            isLoggedIn = false;
            
            broadcastPlayerListUpdate();
        }
    }
    
    /**
     * Xử lý thách đấu
     */
    private void handleInvite(String[] parts) {
        if (parts.length != 2) {
            sendMessage(Protocol.createErrorCommand("Thiếu thông tin thách đấu"));
            return;
        }
        
        String targetUsername = parts[1];
        ClientHandler targetClient = server.findClientByUsername(targetUsername);
        
        if (targetClient == null || !targetClient.isLoggedIn()) {
            sendMessage(Protocol.INVITE_REJECTED + Protocol.DELIMITER + "Người chơi không online");
            return;
        }
        
        if (targetClient.getCurrentUser().getStatus() != PlayerStatus.ONLINE) {
            sendMessage(Protocol.INVITE_REJECTED + Protocol.DELIMITER + "Người chơi đang bận");
            return;
        }
        
        // Gửi lời mời đến người được thách đấu
        targetClient.sendMessage(Protocol.createInvitationReceivedCommand(currentUser.getUsername()));
    }
    
    /**
     * Xử lý chấp nhận lời mời
     */
    private void handleAcceptInvite(String[] parts) {
        if (parts.length != 2) {
            sendMessage(Protocol.createErrorCommand("Thiếu thông tin chấp nhận lời mời"));
            return;
        }
        
        String challengerUsername = parts[1];
        ClientHandler challengerClient = server.findClientByUsername(challengerUsername);
        
        if (challengerClient == null || !challengerClient.isLoggedIn()) {
            sendMessage(Protocol.createErrorCommand("Người thách đấu không còn online"));
            return;
        }
        
        // Tạo trận đấu mới
        GameSession gameSession = new GameSession(challengerClient, this, server);
        challengerClient.setCurrentGameSession(gameSession);
        this.currentGameSession = gameSession;
        
        // Cập nhật trạng thái người chơi
        challengerClient.getCurrentUser().setStatus(PlayerStatus.PLAYING);
        this.currentUser.setStatus(PlayerStatus.PLAYING);
        
        // Bắt đầu trận đấu
        gameSession.startGame();
        
        // Cập nhật danh sách người chơi
        broadcastPlayerListUpdate();
    }
    
    /**
     * Xử lý từ chối lời mời
     */
    private void handleRejectInvite(String[] parts) {
        if (parts.length != 2) {
            sendMessage(Protocol.createErrorCommand("Thiếu thông tin từ chối lời mời"));
            return;
        }
        
        String challengerUsername = parts[1];
        ClientHandler challengerClient = server.findClientByUsername(challengerUsername);
        
        if (challengerClient != null && challengerClient.isLoggedIn()) {
            challengerClient.sendMessage(Protocol.INVITE_REJECTED + Protocol.DELIMITER + "Lời mời bị từ chối");
        }
    }
    
    /**
     * Xử lý gửi kết quả vòng chơi
     */
    private void handleSubmitAnswer(String[] parts) {
        if (currentGameSession == null) {

            return;
        }
        
        if (parts.length != 5) {
            sendMessage(Protocol.createErrorCommand("Thiếu thông tin kết quả"));
            return;
        }
        
        String color1 = parts[1];
        String color2 = parts[2];
        String color3 = parts[3];
        long timeTaken = Long.parseLong(parts[4]);
        
        currentGameSession.submitPlayerAnswer(this, color1, color2, color3, timeTaken);
    }

    /**
     * Xử lý ACK kết quả vòng từ client
     */
    private void handleRoundResultAck(String[] parts) {
        if (currentGameSession == null) return;
        if (parts.length != 2) return;
        try {
            int roundNumber = Integer.parseInt(parts[1]);
            currentGameSession.submitRoundAck(this, roundNumber);
        } catch (NumberFormatException ignored) {}
    }
    
    /**
     * Xử lý thoát trận đấu
     */
    private void handleQuitMatch() {
        if (currentGameSession != null) {
            currentGameSession.handlePlayerQuit(this);
            currentGameSession = null;
        }
    }
    
    /**
     * Xử lý tái đấu
     */
    private void handleRematch() {
        if (currentGameSession != null) {
            currentGameSession.handleRematchRequest(this);
        }
    }
    
    /**
     * Xử lý từ chối tái đấu
     */
    private void handleLeaveRematch() {
        if (currentGameSession != null) {
            currentGameSession.handleLeaveRematch(this);
        } else {
            // Không còn session (trận đã kết thúc), đưa về sảnh
            if (currentUser != null) {
                currentUser.setStatus(PlayerStatus.ONLINE);
                sendMessage(Protocol.createUpdatePlayerListCommand(""));
            }
        }
    }
    
    /**
     * Xử lý yêu cầu bảng xếp hạng
     */
    private void handleGetLeaderboard() {
        List<User> leaderboard = userDAO.getLeaderboard();

        StringBuilder leaderboardData = new StringBuilder();
        
        for (int i = 0; i < leaderboard.size(); i++) {
            User user = leaderboard.get(i);
            if (i > 0) leaderboardData.append(";");
            leaderboardData.append(user.getUsername())
                          .append(",").append(user.getRankingScore())
                          .append(",").append(user.getTotalMatches())
                          .append(",").append(String.format("%.1f", user.getWinRate()));
        }
        
        sendMessage(Protocol.createLeaderboardDataCommand(leaderboardData.toString()));
    }
    
    /**
     * Xử lý yêu cầu lịch sử trận đấu
     */
    private void handleGetMatchHistory() {
        if (currentUser == null) {
            sendMessage(Protocol.createErrorCommand("Chưa đăng nhập"));
            return;
        }
        
        List<Match> matches = matchDAO.getMatchesByPlayerId(currentUser.getId());
        StringBuilder historyData = new StringBuilder();
        
        data.dao.RoundDAO roundDAO = new data.impl.RoundDAOImpl();
        
        for (int i = 0; i < matches.size(); i++) {
            Match match = matches.get(i);
            if (i > 0) historyData.append("###"); // Dùng ### để phân tách matches (tránh xung đột với | trong detailData)
            
            // Xác định đối thủ
            User opponent;
            boolean isPlayer1 = match.getPlayer1Id() == currentUser.getId();
            if (isPlayer1) {
                opponent = userDAO.findById(match.getPlayer2Id());
            } else {
                opponent = userDAO.findById(match.getPlayer1Id());
            }
            String opponentName = opponent != null ? opponent.getUsername() : "Unknown";
            
            // Xác định kết quả
            String result;
            Float myScore, opponentScore;
            if (isPlayer1) {
                myScore = match.getPlayer1FinalScore();
                opponentScore = match.getPlayer2FinalScore();
            } else {
                myScore = match.getPlayer2FinalScore();
                opponentScore = match.getPlayer1FinalScore();
            }
            
            if (myScore == null || opponentScore == null) {
                // Trường hợp chưa có điểm cuối (ví dụ thoát trận), suy diễn từ winnerId và status
                Integer winnerId = match.getWinnerId();
                if (winnerId != null) {
                    if (winnerId == currentUser.getId()) {
                        result = "Thắng";
                    } else {
                        result = "Thua";
                    }
                } else {
                    // Không có winnerId -> thực sự chưa kết thúc
                    result = "Chưa kết thúc";
                }
            } else if (myScore > opponentScore) {
                result = "Thắng";
            } else if (myScore < opponentScore) {
                result = "Thua";
            } else {
                result = "Hòa";
            }
            
            // Format thời gian
            String timeStr = match.getStartTime() != null ? 
                match.getStartTime().toString().substring(0, 19) : "N/A";
            
            // Lấy chi tiết các vòng
            List<shared.model.Round> rounds = roundDAO.getRoundsByMatchId(match.getId());
            StringBuilder detailData = new StringBuilder();
            System.out.println("Match " + match.getId() + " has " + rounds.size() + " rounds, isPlayer1=" + isPlayer1);
            for (int j = 0; j < rounds.size(); j++) {
                shared.model.Round round = rounds.get(j);
                if (j > 0) detailData.append("|");
                
                // Đảo chiều dữ liệu theo player hiện tại
                // Nếu là player1: ans1 = player1, ans2 = player2
                // Nếu là player2: ans1 = player2, ans2 = player1 (đảo ngược)
                String ans1, ans2;
                long time1, time2;
                float score1, score2;
                
                if (isPlayer1) {
                    // Player 1: Bạn = player1, Đối thủ = player2
                    ans1 = round.getAnsPlayer1() != null ? round.getAnsPlayer1() : "";
                    ans2 = round.getAnsPlayer2() != null ? round.getAnsPlayer2() : "";
                    time1 = round.getTimeAnsPlayer1() != null ? round.getTimeAnsPlayer1() : 0;
                    time2 = round.getTimeAnsPlayer2() != null ? round.getTimeAnsPlayer2() : 0;
                    score1 = round.getPlayer1RoundScore();
                    score2 = round.getPlayer2RoundScore();
                } else {
                    // Player 2: Bạn = player2, Đối thủ = player1 (đảo ngược)
                    ans1 = round.getAnsPlayer2() != null ? round.getAnsPlayer2() : "";
                    ans2 = round.getAnsPlayer1() != null ? round.getAnsPlayer1() : "";
                    time1 = round.getTimeAnsPlayer2() != null ? round.getTimeAnsPlayer2() : 0;
                    time2 = round.getTimeAnsPlayer1() != null ? round.getTimeAnsPlayer1() : 0;
                    score1 = round.getPlayer2RoundScore();
                    score2 = round.getPlayer1RoundScore();
                }
                
                String correct = round.getAnsCorrect() != null ? round.getAnsCorrect() : "";
                
                detailData.append(round.getRoundNumber())
                          .append(":").append(ans1 != null ? ans1 : "")  // Bạn
                          .append(":").append(ans2 != null ? ans2 : "")  // Đối thủ
                          .append(":").append(correct != null ? correct : "")
                          .append(":").append(time1)  // Thời gian của bạn
                          .append(":").append(time2)  // Thời gian của đối thủ
                          .append(":").append(score1)  // Điểm của bạn
                          .append(":").append(score2); // Điểm của đối thủ
            }
            
            String detailDataString = detailData.toString();
            String encodedOpponent = URLEncoder.encode(opponentName, StandardCharsets.UTF_8);
            String encodedResult = URLEncoder.encode(result, StandardCharsets.UTF_8);
            String encodedTime = URLEncoder.encode(timeStr, StandardCharsets.UTF_8);
            String encodedDetail = URLEncoder.encode(detailDataString, StandardCharsets.UTF_8);
            
            // Format: matchId:opponent:result:myScore:opponentScore:time:detailData
            historyData.append(match.getId())
                      .append(":").append(encodedOpponent)
                      .append(":").append(encodedResult)
                      .append(":").append(myScore != null ? String.format("%.1f", myScore) : "0.0")
                      .append(":").append(opponentScore != null ? String.format("%.1f", opponentScore) : "0.0")
                      .append(":").append(encodedTime)
                      .append(":").append(encodedDetail);
            
            System.out.println("Match " + match.getId() + " history entry (isPlayer1=" + isPlayer1 + "): " + detailData);
        }
        
        sendMessage(Protocol.createMatchHistoryDataCommand(historyData.toString()));
    }
    
    /**
     * Xử lý khi client ngắt kết nối
     */
    private void handleClientDisconnect() {
        if (currentUser != null) {
            // Nếu đang trong trận đấu, xử lý thoát trận
            if (currentGameSession != null) {
                currentGameSession.handlePlayerQuit(this);
            }
            
            // Chỉ set OFFLINE khi thực sự ngắt kết nối, không phải thoát phòng
            currentUser.setStatus(PlayerStatus.OFFLINE);
            broadcastPlayerListUpdate();
        }
    }
    
    /**
     * Broadcast cập nhật danh sách người chơi
     */
    private synchronized void broadcastPlayerListUpdate() {
        List<ClientHandler> connectedClients = server.getConnectedClients();
        StringBuilder playerListData = new StringBuilder();
        
        // Lấy danh sách tất cả user từ database
        List<User> allUsers = userDAO.getAllUsers();
        
        // Tạo map để tra cứu trạng thái online nhanh
        Map<String, PlayerStatus> onlineStatusMap = new HashMap<>();
        System.out.println("Số lượng connected clients: " + connectedClients.size());
        for (ClientHandler client : connectedClients) {
            System.out.println("Client: " + client.getClientInfo() + ", isLoggedIn: " + client.isLoggedIn());
            if (client.isLoggedIn() && client.getCurrentUser() != null) {
                System.out.println("Thêm vào onlineStatusMap: " + client.getCurrentUser().getUsername() + " - " + client.getCurrentUser().getStatus());
                onlineStatusMap.put(client.getCurrentUser().getUsername(), client.getCurrentUser().getStatus());
            }
        }
        
        System.out.println("onlineStatusMap size: " + onlineStatusMap.size());
        for (int i = 0; i < allUsers.size(); i++) {
            User user = allUsers.get(i);
            if (i > 0) playerListData.append(";");
            
            // Sử dụng trạng thái từ memory nếu user đang online, ngược lại dùng OFFLINE
            PlayerStatus status = onlineStatusMap.getOrDefault(user.getUsername(), PlayerStatus.OFFLINE);
            System.out.println("User " + user.getUsername() + " có trạng thái: " + status.getDisplayName());
            
            playerListData.append(user.getUsername())
                         .append(",").append(user.getRankingScore())
                         .append(",").append(status.getDisplayName());
        }
        
        String updateMessage = Protocol.createUpdatePlayerListCommand(playerListData.toString());
        System.out.println("Broadcasting player list update: " + updateMessage);
        server.broadcastToAll(updateMessage);
    }
    
    /**
     * Hash mật khẩu bằng SHA-256
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Lỗi hash mật khẩu: " + e.getMessage());
            return password; // Fallback
        }
    }
    
    /**
     * Gửi tin nhắn đến client
     */
    public void sendMessage(String message) {
        if (writer != null) {
            writer.println(message);
            System.out.println("Gửi tin nhắn đến " + getClientInfo() + ": " + message);
        }
    }
    
    /**
     * Ngắt kết nối
     */
    public void disconnect() {
        isRunning = false;
        
        if (currentUser != null) {
            handleClientDisconnect();
        }
        
        server.removeClient(this);
        
        try {
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {
            System.err.println("Lỗi đóng kết nối: " + e.getMessage());
        }
        
        System.out.println("Client đã ngắt kết nối: " + getClientInfo());
    }
    
    /**
     * Lấy thông tin client
     */
    public String getClientInfo() {
        if (currentUser != null) {
            return currentUser.getUsername() + " (" + clientSocket.getInetAddress() + ")";
        }
        return clientSocket.getInetAddress().toString();
    }
    
    // Getters và Setters
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
    
    public GameSession getCurrentGameSession() {
        return currentGameSession;
    }
    
    public void setCurrentGameSession(GameSession gameSession) {
        this.currentGameSession = gameSession;
    }
}
