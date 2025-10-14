package client.controller;

import client.view.*;
import client.view.component.PlayerInfo;

import javax.swing.*;
import java.util.List;

/**
 * Controller quản lý các view và chuyển đổi giữa chúng
 */
public class ViewController {
    private ClientController clientController;
    private JFrame mainFrame;
    
    // Các view
    private LoginView loginView;
    private RegisterView registerView;
    private LobbyView lobbyView;
    private GameView gameView;
    private LeaderboardView leaderboardView;
    
    public ViewController(ClientController clientController) {
        this.clientController = clientController;
        this.mainFrame = new JFrame("Game Đoán Màu Online");
        this.mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.mainFrame.setSize(800, 600);
        this.mainFrame.setLocationRelativeTo(null);
        this.mainFrame.setResizable(false);
        
        initializeViews();
    }
    
    /**
     * Khởi tạo các view
     */
    private void initializeViews() {
        this.loginView = new LoginView(clientController);
        this.registerView = new RegisterView(clientController);
        this.lobbyView = new LobbyView(clientController);
        this.gameView = new GameView(clientController);
        this.leaderboardView = new LeaderboardView();
    }
    
    /**
     * Hiển thị view đăng nhập
     */
    public void showLoginView() {
        mainFrame.setContentPane(loginView);
        mainFrame.setTitle("Đăng nhập - Game Đoán Màu Online");
        mainFrame.revalidate();
        mainFrame.repaint();
        mainFrame.setVisible(true);
    }
    
    /**
     * Hiển thị view đăng ký
     */
    public void showRegisterView() {
        mainFrame.setContentPane(registerView);
        mainFrame.setTitle("Đăng ký - Game Đoán Màu Online");
        mainFrame.revalidate();
        mainFrame.repaint();
    }
    
    /**
     * Hiển thị view sảnh chờ
     */
    public void showLobbyView() {
        mainFrame.setContentPane(lobbyView);
        mainFrame.setTitle("Sảnh chờ - Game Đoán Màu Online");
        mainFrame.revalidate();
        mainFrame.repaint();
    }
    
    /**
     * Hiển thị view trận đấu
     */
    public void showGameView() {
        mainFrame.setContentPane(gameView);
        mainFrame.setTitle("Trận đấu - Game Đoán Màu Online");
        mainFrame.revalidate();
        mainFrame.repaint();
    }
    
    /**
     * Cập nhật danh sách người chơi trong lobby
     */
    public void updatePlayerList(List<PlayerInfo> playerList) {
        if (lobbyView != null) {
            lobbyView.updatePlayerList(playerList);
        }
    }
    
    /**
     * Bắt đầu vòng chơi mới
     */
    public void startNewRound(String color1, String color2, String color3) {
        if (gameView != null) {
            gameView.startNewRound(color1, color2, color3);
        }
    }
    
    /**
     * Hiển thị kết quả vòng chơi
     */
    public void showRoundResult(int roundNumber, float player1Score, float player2Score, 
                               String player1Colors, String player2Colors, 
                               long player1Time, long player2Time) {
        if (gameView != null) {
            gameView.showRoundResult(roundNumber, player1Score, player2Score, 
                                   player1Colors, player2Colors, player1Time, player2Time);
        }
    }
    
    /**
     * Hiển thị kết thúc trận đấu
     */
    public void showGameOver(float player1FinalScore, float player2FinalScore, 
                           String winner, String result) {
        if (gameView != null) {
            gameView.showGameOver(player1FinalScore, player2FinalScore, winner, result);
        }
    }

    /**
     * Đóng dialog kết thúc trận (nếu đang mở)
     */
    public void closeGameOverDialog() {
        if (gameView != null) {
            gameView.closeGameOverDialog();
        }
    }
    
    /**
     * Hiển thị bảng xếp hạng
     */
    public void showLeaderboard(String leaderboardData) {
        leaderboardView.updateLeaderboard(leaderboardData);
        leaderboardView.setVisible(true);
    }
    
    /**
     * Đóng ứng dụng
     */
    public void closeApplication() {
        mainFrame.dispose();
        System.exit(0);
    }
}
