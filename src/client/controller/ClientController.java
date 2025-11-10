package client.controller;

import client.network.Client;
import client.view.component.PlayerInfo;
import shared.model.User;
import shared.model.PlayerStatus;
import shared.protocol.Protocol;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller chính của client, xử lý logic nghiệp vụ
 */
public class ClientController {
    private Client client;
    private ViewController viewController;
    private User currentUser;
    private List<PlayerInfo> playerList;
    private boolean inGame;
    private String gameOpponent;
    private boolean isPlayer1; // true nếu mình là player1, false nếu là player2
    
    public ClientController() {
        this.client = new Client(this);
        this.viewController = new ViewController(this);
        this.playerList = new ArrayList<>();
        this.inGame = false;
    }
    
    /**
     * Khởi động client
     */
    public void start() {
        if (client.connect()) {
            viewController.showLoginView();
        } else {
            JOptionPane.showMessageDialog(null, 
                "Không thể kết nối đến server. Vui lòng kiểm tra kết nối mạng.", 
                "Lỗi kết nối", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    /**
     * Xử lý tin nhắn từ server
     */
    public void handleServerMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String[] parts = Protocol.parseCommand(message);
            if (parts.length == 0) return;
            
            String command = parts[0];
            
            try {
                switch (command) {
                    case Protocol.LOGIN_SUCCESS:
                        handleLoginSuccess(parts);
                        break;
                    case Protocol.LOGIN_FAIL:
                        handleLoginFail(parts);
                        break;
                    case Protocol.REGISTER_SUCCESS:
                        handleRegisterSuccess(parts);
                        break;
                    case Protocol.REGISTER_FAIL:
                        handleRegisterFail(parts);
                        break;
                    case Protocol.UPDATE_PLAYER_LIST:
                        handleUpdatePlayerList(parts);
                        break;
                    case Protocol.INVITATION_RECEIVED:
                        handleInvitationReceived(parts);
                        break;
                    case Protocol.INVITE_ACCEPTED:
                        handleInviteAccepted(parts);
                        break;
                    case Protocol.INVITE_REJECTED:
                        handleInviteRejected(parts);
                        break;
                    case Protocol.GAME_START:
                        handleGameStart(parts);
                        break;
                    case Protocol.ROUND_COLORS:
                        handleRoundColors(parts);
                        break;
                    case Protocol.ROUND_RESULT:
                        handleRoundResult(parts);
                        break;
                    case Protocol.GAME_OVER:
                        handleGameOver(parts);
                        break;
                    case Protocol.MATCH_ABORTED:
                        handleMatchAborted(parts);
                        break;
                    case Protocol.LEADERBOARD_DATA:
                        handleLeaderboardData(parts);
                        break;
                    case Protocol.MATCH_HISTORY_DATA:
                        handleMatchHistoryData(parts);
                        break;
                    case Protocol.REMATCH_REQUEST:
                        handleRematchRequest(parts);
                        break;
                    case Protocol.REMATCH_RESPONSE:
                        handleRematchResponse(parts);
                        break;
                    case Protocol.ERROR:
                        handleError(parts);
                        break;
                    default:
                        System.out.println("Lệnh không xác định: " + command);
                }
            } catch (Exception e) {
                System.err.println("Lỗi xử lý tin nhắn: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    /**
     * Xử lý khi mất kết nối
     */
    public void handleConnectionLost() {
        SwingUtilities.invokeLater(() -> {
            // Nếu đang trong game, đánh dấu là không còn trong game nữa
            inGame = false;
            gameOpponent = null;
            
            JOptionPane.showMessageDialog(null, 
                "Mất kết nối đến server. Ứng dụng sẽ đóng.", 
                "Mất kết nối", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        });
    }
    
    // ========== XỬ LÝ ĐĂNG NHẬP/ĐĂNG KÝ ==========
    
    private void handleLoginSuccess(String[] parts) {
        if (parts.length >= 2) {
            String message = parts[1];
            JOptionPane.showMessageDialog(null, message, "Đăng nhập thành công", JOptionPane.INFORMATION_MESSAGE);
            viewController.showLobbyView();
        }
    }
    
    private void handleLoginFail(String[] parts) {
        if (parts.length >= 2) {
            String message = parts[1];
            JOptionPane.showMessageDialog(null, message, "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleRegisterSuccess(String[] parts) {
        if (parts.length >= 2) {
            String message = parts[1];
            JOptionPane.showMessageDialog(null, message, "Đăng ký thành công", JOptionPane.INFORMATION_MESSAGE);
            viewController.showLoginView();
        }
    }
    
    private void handleRegisterFail(String[] parts) {
        if (parts.length >= 2) {
            String message = parts[1];
            JOptionPane.showMessageDialog(null, message, "Đăng ký thất bại", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ========== XỬ LÝ DANH SÁCH NGƯỜI CHƠI ==========
    
    private void handleUpdatePlayerList(String[] parts) {
        if (parts.length >= 2) {
            String playerListData = parts[1];
            System.out.println("Client nhận được danh sách người chơi: " + playerListData);
            updatePlayerList(playerListData);
            viewController.updatePlayerList(playerList);
        }
    }
    
    private void updatePlayerList(String playerListData) {
        playerList.clear();
        
        if (playerListData.isEmpty()) return;
        
        String[] players = playerListData.split(";");
        for (String playerData : players) {
            String[] playerInfo = playerData.split(",");
            if (playerInfo.length >= 3) {
                String username = playerInfo[0];
                int rankingScore = Integer.parseInt(playerInfo[1]);
                String statusStr = playerInfo[2];
                
                PlayerStatus status = PlayerStatus.OFFLINE;
                for (PlayerStatus s : PlayerStatus.values()) {
                    if (s.getDisplayName().equals(statusStr)) {
                        status = s;
                        break;
                    }
                }
                
                PlayerInfo playerInfo1 = new PlayerInfo(username, rankingScore, status);
                System.out.println("Thêm người chơi: " + playerInfo1);
                playerList.add(playerInfo1);
            }
        }
    }
    
    // ========== XỬ LÝ THÁCH ĐẤU ==========
    
    private void handleInvitationReceived(String[] parts) {
        if (parts.length >= 2) {
            String challengerUsername = parts[1];
            
            int choice = JOptionPane.showConfirmDialog(null, 
                challengerUsername + " muốn thách đấu bạn. Bạn có đồng ý?", 
                "Lời mời thách đấu", 
                JOptionPane.YES_NO_OPTION);
            
            if (choice == JOptionPane.YES_OPTION) {
                client.sendAcceptInvite(challengerUsername);
            } else {
                client.sendRejectInvite(challengerUsername);
            }
        }
    }
    
    private void handleInviteAccepted(String[] parts) {
        JOptionPane.showMessageDialog(null, 
            "Lời mời thách đấu đã được chấp nhận!", 
            "Thách đấu", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void handleInviteRejected(String[] parts) {
        String message = parts.length >= 2 ? parts[1] : "Lời mời thách đấu bị từ chối";
        JOptionPane.showMessageDialog(null, message, "Thách đấu", JOptionPane.WARNING_MESSAGE);
    }
    
    // ========== XỬ LÝ TRẬN ĐẤU ==========
    
    private void handleGameStart(String[] parts) {
        if (parts.length >= 3) {
            String player1 = parts[1];
            String player2 = parts[2];
            
            inGame = true;
            // Xác định mình là player nào
            isPlayer1 = currentUser.getUsername().equals(player1);
            gameOpponent = isPlayer1 ? player2 : player1;
            // Đảm bảo đóng mọi dialog kết thúc trận nếu còn
            viewController.closeGameOverDialog();

            viewController.showGameView();
        }
    }
    
    private void handleRoundColors(String[] parts) {
        // Bỏ qua nếu không còn trong game (đã thoát trận)
        if (!inGame) {
            System.out.println("Bỏ qua ROUND_COLORS vì đã thoát trận");
            return;
        }
        
        if (parts.length >= 4) {
            String color1 = parts[1];
            String color2 = parts[2];
            String color3 = parts[3];
            
            viewController.startNewRound(color1, color2, color3);
        }
    }
    
    private void handleRoundResult(String[] parts) {
        // Bỏ qua nếu không còn trong game (đã thoát trận)
        if (!inGame) {
            System.out.println("Bỏ qua ROUND_RESULT vì đã thoát trận");
            return;
        }
        
        if (parts.length >= 8) {
            int roundNumber = Integer.parseInt(parts[1]);
            float player1Score = Float.parseFloat(parts[2]);
            float player2Score = Float.parseFloat(parts[3]);
            String player1Colors = parts[4];
            String player2Colors = parts[5];
            long player1Time = Long.parseLong(parts[6]);
            long player2Time = Long.parseLong(parts[7]);
            
            // Đảo chiều dữ liệu dựa vào thông tin từ GAME_START
            float myScore, opponentScore;
            String myColors, opponentColors;
            long myTime, opponentTime;
            
            if (isPlayer1) {
                // Mình là player1: Bạn = player1, Đối thủ = player2
                myScore = player1Score;
                opponentScore = player2Score;
                myColors = player1Colors;
                opponentColors = player2Colors;
                myTime = player1Time;
                opponentTime = player2Time;
            } else {
                // Mình là player2: Bạn = player2, Đối thủ = player1 (đảo ngược)
                myScore = player2Score;
                opponentScore = player1Score;
                myColors = player2Colors;
                opponentColors = player1Colors;
                myTime = player2Time;
                opponentTime = player1Time;
            }
            
            viewController.showRoundResult(roundNumber, myScore, opponentScore, 
                                         myColors, opponentColors, myTime, opponentTime);
            // Gửi ACK sẽ được thực hiện từ GameView sau khi popup đóng
        }
    }
    
    private void handleGameOver(String[] parts) {
        // Bỏ qua nếu không còn trong game (đã thoát trận)
        if (!inGame) {
            System.out.println("Bỏ qua GAME_OVER vì đã thoát trận");
            return;
        }
        
        if (parts.length >= 5) {
            float player1FinalScore = Float.parseFloat(parts[1]);
            float player2FinalScore = Float.parseFloat(parts[2]);
            String winner = parts[3];
            String result = parts[4];
            
            // Đảo chiều điểm số dựa vào isPlayer1
            float myFinalScore, opponentFinalScore;
            if (isPlayer1) {
                myFinalScore = player1FinalScore;
                opponentFinalScore = player2FinalScore;
            } else {
                myFinalScore = player2FinalScore;
                opponentFinalScore = player1FinalScore;
            }
            
            // Xác định winner từ góc nhìn của mình
            String myWinner;
            if (winner.equals("Hòa")) {
                myWinner = "Hòa";
            } else if (winner.equals(currentUser.getUsername())) {
                myWinner = currentUser.getUsername(); // Mình thắng
            } else {
                myWinner = gameOpponent; // Đối thủ thắng
            }
            
            inGame = false;
            gameOpponent = null;
            isPlayer1 = false;
            
            // Đóng dialog cũ nếu còn (tránh hiển thị 2 popup)
            viewController.closeGameOverDialog();
            
            // Hiển thị dialog kết thúc trận đấu (chỉ 1 lần)
            viewController.showGameOver(myFinalScore, opponentFinalScore, myWinner, result);
        }
    }
    
    private void handleMatchAborted(String[] parts) {
        if (parts.length >= 2) {
            String quitterUsername = parts[1];
            
            // Đảm bảo reset trạng thái
            inGame = false;
            gameOpponent = null;
            isPlayer1 = false;
            
            // Kiểm tra xem có phải mình là người thoát không
            String currentUsername = currentUser != null ? currentUser.getUsername() : "";
            String message;
            if (currentUsername.equals(quitterUsername)) {
                // Mình là người thoát - có thể đã chuyển view rồi trong quitMatch()
                message = "Bạn đã thoát trận đấu.";
            } else {
                // Đối thủ là người thoát
                message = quitterUsername + " đã thoát trận, bạn đã thắng!";
            }
            
            // Chỉ hiển thị thông báo nếu chưa ở lobby (tránh hiển thị 2 lần)
            // Nếu đã ở lobby (do quitMatch() đã chuyển), vẫn hiển thị thông báo để thông báo kết quả
            JOptionPane.showMessageDialog(null, 
                message, 
                "Trận đấu kết thúc", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Đảm bảo chuyển về lobby (nếu chưa chuyển)
            viewController.showLobbyView();
        }
    }
    
    // ========== XỬ LÝ BẢNG XẾP HẠNG ==========
    
    private void handleLeaderboardData(String[] parts) {
        if (parts.length >= 2) {
            String leaderboardData = parts[1];
            viewController.showLeaderboard(leaderboardData);
        }
    }
    
    // ========== XỬ LÝ LỊCH SỬ TRẬN ĐẤU ==========
    
    private void handleMatchHistoryData(String[] parts) {
        if (parts.length >= 2) {
            String historyData = parts[1];
            viewController.showHistory(historyData);
        }
    }
    
    // ========== XỬ LÝ TÁI ĐẤU ==========
    
    private void handleRematchRequest(String[] parts) {
        if (parts.length >= 2) {
            String requesterUsername = parts[1];
            // Đóng hộp thoại kết thúc trận nếu đang mở để tránh chồng chéo
            viewController.closeGameOverDialog();
            // Popup xác nhận tái đấu (không auto-gửi leave nếu tắt bằng X)
            int choice = JOptionPane.showConfirmDialog(null,
                requesterUsername + " muốn tái đấu. Bạn có đồng ý?",
                "Yêu cầu tái đấu",
                JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                client.sendRematch();
            } else if (choice == JOptionPane.NO_OPTION) {
                client.sendLeaveRematch();
            } // CANCEL/X: không gửi gì, chờ timeout server đưa về sảnh
        }
    }
    
    private void handleRematchResponse(String[] parts) {
        if (parts.length >= 3) {
            String responderUsername = parts[1];
            boolean accepted = Boolean.parseBoolean(parts[2]);
            
            if (accepted) {
                // Tắt dialog kết thúc trận (nếu còn)
                viewController.closeGameOverDialog();
                JOptionPane.showMessageDialog(null,
                    responderUsername + " đã đồng ý tái đấu!",
                    "Tái đấu",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Chỉ báo từ chối khi thực sự nhận Leave từ phía kia; nếu user tắt bằng X sẽ không gửi, server tự timeout
                JOptionPane.showMessageDialog(null,
                    responderUsername + " đã từ chối tái đấu. Về sảnh chờ.",
                    "Tái đấu",
                    JOptionPane.WARNING_MESSAGE);
                viewController.showLobbyView();
            }
        }
    }
    
    // ========== XỬ LÝ LỖI ==========
    
    private void handleError(String[] parts) {
        if (parts.length >= 2) {
            String errorMessage = parts[1];
            JOptionPane.showMessageDialog(null, errorMessage, "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ========== CÁC PHƯƠNG THỨC GỬI LỆNH ==========
    
    public void login(String username, String password) {
        currentUser = new User(username, password);
        client.sendLogin(username, password);
    }
    
    public void register(String username, String password) {
        client.sendRegister(username, password);
    }
    
    public void logout() {
        client.sendLogout();
        currentUser = null;
        inGame = false;
        gameOpponent = null;
        viewController.showLoginView();
    }
    
    public void invitePlayer(String targetUsername) {
        client.sendInvite(targetUsername);
    }
    
    public void quitMatch() {
        client.sendQuitMatch();
        inGame = false;
        gameOpponent = null;
        isPlayer1 = false;
        
        // Đóng tất cả dialog đang mở trong GameView
        if (viewController != null && viewController.getGameView() != null) {
            viewController.getGameView().closeAllDialogs();
        }
        
        // Chuyển về sảnh chờ ngay lập tức vì đã quyết định thoát
        viewController.showLobbyView();
        // Server sẽ gửi MATCH_ABORTED sau, nhưng chúng ta đã chuyển view rồi
    }
    
    public void submitAnswer(String color1, String color2, String color3, long timeTaken) {
        client.sendSubmitAnswer(color1, color2, color3, timeTaken);
    }
    
    public void requestRematch() {
        client.sendRematch();
    }
    
    public void leaveRematch() {
        client.sendLeaveRematch();
        // Chỉ về sảnh nếu hiện không ở trong game
        if (!inGame) {
            viewController.showLobbyView();
            currentUser.setStatus(PlayerStatus.ONLINE);
        }
    }
    
    public void getLeaderboard() {
        client.sendGetLeaderboard();
    }
    
    public void getMatchHistory() {
        client.sendGetMatchHistory();
    }
    
    // ========== TIỆN ÍCH GỬI ACK ==========
    
    public void sendRoundResultAck(int roundNumber) {
        // Chỉ gửi ACK nếu vẫn còn trong game
        if (inGame) {
            client.sendRoundResultAck(roundNumber);
        } else {
            System.out.println("Bỏ qua gửi ROUND_RESULT_ACK vì đã thoát trận");
        }
    }
    
    // ========== GETTERS ==========
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public List<PlayerInfo> getPlayerList() {
        return playerList;
    }
    
    public boolean isInGame() {
        return inGame;
    }
    
    public String getGameOpponent() {
        return gameOpponent;
    }
    
    public ViewController getViewController() {
        return viewController;
    }
}
