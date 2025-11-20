package client.controller;

import client.view.*;
import client.view.component.PlayerInfo;
import client.view.util.MusicPlayer;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
    private HistoryView historyView;
    
    // Music player chung cho toàn bộ ứng dụng
    private MusicPlayer musicPlayer;
    
    public ViewController(ClientController clientController) {
        this.clientController = clientController;
        this.mainFrame = new JFrame("Game Đoán Màu Online");
        this.mainFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.mainFrame.setSize(800, 600);
        this.mainFrame.setLocationRelativeTo(null);
        this.mainFrame.setResizable(false);
        
        // Thêm WindowListener để xử lý khi đóng cửa sổ
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClosing();
            }
        });
        
        // Khởi tạo music player
        musicPlayer = new MusicPlayer();
        
        initializeViews();
    }
    
    /**
     * Xử lý khi người dùng đóng cửa sổ
     */
    private void handleWindowClosing() {
        // Nếu đang trong game, gửi lệnh QUIT_MATCH trước khi đóng
        if (clientController.isInGame()) {
            int choice = JOptionPane.showConfirmDialog(mainFrame,
                "Bạn đang trong trận đấu. Bạn có chắc chắn muốn thoát?",
                "Xác nhận thoát",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (choice == JOptionPane.YES_OPTION) {
                // Gửi lệnh thoát trận
                clientController.quitMatch();
                // Đợi một chút để đảm bảo lệnh được gửi
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // Đóng ứng dụng
                closeApplication();
            }
            // Nếu chọn NO, không làm gì (cửa sổ sẽ không đóng)
        } else {
            // Không trong game, đóng bình thường
            closeApplication();
        }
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
        this.historyView = new HistoryView();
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
        // Cleanup GameView nếu đang hiển thị (nhưng không dừng nhạc)
        if (gameView != null) {
            gameView.cleanup();
        }
        
        // Phát nhạc nền khi vào sảnh chờ (nếu chưa phát)
        if (musicPlayer != null && !musicPlayer.isPlaying()) {
            musicPlayer.playBackgroundMusic();
        }
        
        mainFrame.setContentPane(lobbyView);
        mainFrame.setTitle("Sảnh chờ - Game Đoán Màu Online");
        mainFrame.revalidate();
        mainFrame.repaint();
    }
    
    /**
     * Hiển thị view trận đấu
     */
    public void showGameView() {
        // Reset game state khi bắt đầu game mới
        if (gameView != null) {
            gameView.resetGame();
        }
        mainFrame.setContentPane(gameView);
        mainFrame.setTitle("Trận đấu - Game Đoán Màu Online");
        mainFrame.revalidate();
        mainFrame.repaint();
    }
    
    /**
     * Lấy GameView (để đóng dialog)
     */
    public GameView getGameView() {
        return gameView;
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
        // Chỉ bắt đầu vòng mới nếu vẫn còn trong game
        if (gameView != null && clientController.isInGame()) {
            gameView.startNewRound(color1, color2, color3);
        } else {
            System.out.println("Bỏ qua startNewRound vì đã thoát trận");
        }
    }
    
    /**
     * Hiển thị kết quả vòng chơi
     */
    public void showRoundResult(int roundNumber, float player1Score, float player2Score, 
                               String player1Colors, String player2Colors, 
                               long player1Time, long player2Time) {
        // Chỉ hiển thị nếu vẫn còn trong game
        if (gameView != null && clientController.isInGame()) {
            gameView.showRoundResult(roundNumber, player1Score, player2Score, 
                                   player1Colors, player2Colors, player1Time, player2Time);
        } else {
            System.out.println("Bỏ qua hiển thị ROUND_RESULT vì đã thoát trận");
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
     * Hiển thị lịch sử trận đấu
     */
    public void showHistory(String historyData) {
        historyView.updateHistory(historyData);
        historyView.setVisible(true);
    }
    
    /**
     * Đóng ứng dụng
     */
    public void closeApplication() {
        // Cleanup tất cả resources
        if (gameView != null) {
            gameView.cleanup();
        }
        // Dừng nhạc khi đóng ứng dụng
        if (musicPlayer != null) {
            musicPlayer.stopBackgroundMusic();
        }
        mainFrame.dispose();
        System.exit(0);
    }
    
    /**
     * Lấy music player (để GameView có thể sử dụng)
     */
    public MusicPlayer getMusicPlayer() {
        return musicPlayer;
    }
}
