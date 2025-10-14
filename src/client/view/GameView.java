package client.view;

import client.controller.ClientController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * View trận đấu
 */
public class GameView extends JPanel {
    private ClientController clientController;
    
    // Các thành phần giao diện
    private JLabel roundLabel;
    private JLabel timerLabel;
    private JLabel instructionLabel;
    private JPanel colorDisplayPanel;
    private JPanel colorSelectionPanel;
    private JButton[] colorButtons;
    private JButton quitButton;
    private JLabel scoreLabel;
    private JDialog gameOverDialog;
    private boolean closingByAction;
    
    // Dữ liệu trận đấu
    private int currentRound;
    private String[] targetColors;
    private List<String> selectedColors;
    private long roundStartTime;
    private Timer gameTimer;
    private int timeRemaining;
    private boolean isMemorizingPhase;
    private boolean isAnsweringPhase;
    
    // Màu sắc có sẵn
    private final String[] AVAILABLE_COLORS = {
        "Đỏ", "Xanh lá", "Xanh dương", "Vàng", "Tím", "Cam", "Hồng", "Nâu"
    };
    
    // Màu sắc tương ứng
    private final Color[] COLOR_VALUES = {
        Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW,
        Color.MAGENTA, Color.ORANGE, Color.PINK, new Color(139, 69, 19)
    };
    
    public GameView(ClientController clientController) {
        this.clientController = clientController;
        this.currentRound = 0;
        this.selectedColors = new ArrayList<>();
        this.isMemorizingPhase = false;
        this.isAnsweringPhase = false;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        // Label vòng chơi
        roundLabel = new JLabel("Vòng 1/5");
        roundLabel.setFont(new Font("Arial", Font.BOLD, 20));
        roundLabel.setForeground(new Color(25, 25, 112));
        
        // Label thời gian
        timerLabel = new JLabel("00:00");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        timerLabel.setForeground(Color.RED);
        
        // Label hướng dẫn
        instructionLabel = new JLabel("Chuẩn bị...");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        instructionLabel.setForeground(Color.BLACK);
        
        // Panel hiển thị màu sắc cần nhớ
        colorDisplayPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        colorDisplayPanel.setBackground(Color.WHITE);
        colorDisplayPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(25, 25, 112), 2),
            "Màu sắc cần nhớ",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            new Color(25, 25, 112)
        ));
        
        // Panel chọn màu sắc
        colorSelectionPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        colorSelectionPanel.setBackground(Color.WHITE);
        colorSelectionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(25, 25, 112), 2),
            "Chọn 3 màu sắc",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            new Color(25, 25, 112)
        ));
        
        // Tạo nút màu sắc
        colorButtons = new JButton[AVAILABLE_COLORS.length];
        for (int i = 0; i < AVAILABLE_COLORS.length; i++) {
            colorButtons[i] = new JButton(AVAILABLE_COLORS[i]);
            colorButtons[i].setBackground(COLOR_VALUES[i]);
            colorButtons[i].setForeground(Color.WHITE);
            colorButtons[i].setFont(new Font("Arial", Font.BOLD, 12));
            colorButtons[i].setPreferredSize(new Dimension(80, 40));
            colorButtons[i].setEnabled(false);
        }
        
        // Nút thoát trận
        quitButton = new JButton("Thoát trận");
        quitButton.setFont(new Font("Arial", Font.BOLD, 14));
        quitButton.setPreferredSize(new Dimension(120, 35));
        quitButton.setBackground(new Color(220, 20, 60));
        quitButton.setForeground(Color.WHITE);
        
        // Label điểm số
        scoreLabel = new JLabel("Điểm: 0 - 0");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
        scoreLabel.setForeground(new Color(25, 25, 112));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        // Panel header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 248, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(new Color(240, 248, 255));
        leftPanel.add(roundLabel);
        leftPanel.add(scoreLabel);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(new Color(240, 248, 255));
        rightPanel.add(timerLabel);
        rightPanel.add(quitButton);
        
        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel hướng dẫn
        JPanel instructionPanel = new JPanel();
        instructionPanel.setBackground(new Color(240, 248, 255));
        instructionPanel.add(instructionLabel);
        
        mainPanel.add(instructionPanel, BorderLayout.NORTH);
        
        // Panel hiển thị màu sắc
        mainPanel.add(colorDisplayPanel, BorderLayout.CENTER);
        
        // Panel chọn màu sắc
        for (JButton button : colorButtons) {
            colorSelectionPanel.add(button);
        }
        mainPanel.add(colorSelectionPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        // Nút thoát trận
        quitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int choice = JOptionPane.showConfirmDialog(GameView.this,
                    "Bạn có chắc chắn muốn thoát trận đấu?",
                    "Xác nhận thoát trận",
                    JOptionPane.YES_NO_OPTION);
                
                if (choice == JOptionPane.YES_OPTION) {
                    clientController.quitMatch();
                }
            }
        });
        
        // Nút màu sắc
        for (int i = 0; i < colorButtons.length; i++) {
            final int index = i;
            colorButtons[i].addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    selectColor(AVAILABLE_COLORS[index]);
                }
            });
        }
    }
    
    /**
     * Bắt đầu vòng chơi mới
     */
    public void startNewRound(String color1, String color2, String color3) {
        currentRound++;
        targetColors = new String[]{color1, color2, color3};
        selectedColors.clear();
        
        // Dừng timer cũ nếu có
        if (gameTimer != null) {
            gameTimer.stop();
        }
        
        roundLabel.setText("Vòng " + currentRound + "/5");
        instructionLabel.setText("Ghi nhớ 3 màu sắc trong 5 giây!");
        
        // Hiển thị màu sắc cần nhớ
        showTargetColors();
        
        // Bắt đầu giai đoạn ghi nhớ (5 giây)
        isMemorizingPhase = true;
        isAnsweringPhase = false;
        timeRemaining = 5;
        timerLabel.setText("00:05"); // Reset hiển thị timer
        startTimer();
        
        // Ẩn panel chọn màu sắc
        colorSelectionPanel.setVisible(false);
    }
    
    /**
     * Hiển thị màu sắc cần nhớ
     */
    private void showTargetColors() {
        colorDisplayPanel.removeAll();
        
        for (String colorName : targetColors) {
            JLabel colorLabel = new JLabel(colorName);
            colorLabel.setFont(new Font("Arial", Font.BOLD, 18));
            colorLabel.setForeground(Color.WHITE);
            colorLabel.setHorizontalAlignment(SwingConstants.CENTER);
            colorLabel.setPreferredSize(new Dimension(100, 60));
            
            // Tìm màu tương ứng
            Color color = Color.GRAY;
            for (int i = 0; i < AVAILABLE_COLORS.length; i++) {
                if (AVAILABLE_COLORS[i].equals(colorName)) {
                    color = COLOR_VALUES[i];
                    break;
                }
            }
            
            colorLabel.setBackground(color);
            colorLabel.setOpaque(true);
            colorLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            
            colorDisplayPanel.add(colorLabel);
        }
        
        colorDisplayPanel.revalidate();
        colorDisplayPanel.repaint();
    }
    
    /**
     * Bắt đầu timer
     */
    private void startTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
        
        gameTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeRemaining--;
                timerLabel.setText(String.format("%02d:%02d", timeRemaining / 60, timeRemaining % 60));
                
                if (timeRemaining <= 0) {
                    gameTimer.stop();
                    if (isMemorizingPhase) {
                        startAnsweringPhase();
                    } else if (isAnsweringPhase) {
                        submitAnswer();
                    }
                }
            }
        });
        
        gameTimer.start();
    }
    
    /**
     * Bắt đầu giai đoạn trả lời
     */
    private void startAnsweringPhase() {
        isMemorizingPhase = false;
        isAnsweringPhase = true;
        
        instructionLabel.setText("Chọn 3 màu sắc đúng theo thứ tự!");
        
        // Ẩn màu sắc cần nhớ
        colorDisplayPanel.removeAll();
        colorDisplayPanel.revalidate();
        colorDisplayPanel.repaint();
        
        // Hiển thị panel chọn màu sắc (hiển thị rõ màu như giai đoạn ghi nhớ)
        colorSelectionPanel.setVisible(true);
        
        // Kích hoạt các nút màu sắc
        for (JButton button : colorButtons) {
            button.setEnabled(true);
        }
        
        // Bắt đầu đếm thời gian trả lời (10 giây)
        timeRemaining = 10;
        timerLabel.setText("00:10"); // Reset hiển thị timer
        startTimer();
    }
    
    /**
     * Chọn màu sắc
     */
    private void selectColor(String colorName) {
        if (selectedColors.size() >= 3) {
            return; // Đã chọn đủ 3 màu
        }
        
        selectedColors.add(colorName);
        
        // Cập nhật hướng dẫn
        instructionLabel.setText("Đã chọn " + selectedColors.size() + "/3 màu sắc");
        
        // Nếu đã chọn đủ 3 màu, tự động gửi kết quả
        if (selectedColors.size() == 3) {
            submitAnswer();
        }
    }
    
    /**
     * Gửi kết quả
     */
    private void submitAnswer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
        
        isAnsweringPhase = false;
        
        // Vô hiệu hóa các nút màu sắc
        for (JButton button : colorButtons) {
            button.setEnabled(false);
        }
        
        // Tính thời gian đã sử dụng
        long timeUsed = 10 - timeRemaining;
        
        // Gửi kết quả đến server
        if (selectedColors.size() == 3) {
            clientController.submitAnswer(
                selectedColors.get(0),
                selectedColors.get(1),
                selectedColors.get(2),
                timeUsed * 1000
            );
        } else {
            // Gửi kết quả rỗng nếu chưa chọn đủ
            clientController.submitAnswer("", "", "", 10000);
        }
        
        instructionLabel.setText("Đã gửi kết quả, chờ kết quả vòng chơi...");
    }
    
    /**
     * Hiển thị kết quả vòng chơi
     */
    public void showRoundResult(int roundNumber, float player1Score, float player2Score,
                               String player1Colors, String player2Colors,
                               long player1Time, long player2Time) {
        if (gameTimer != null) {
            gameTimer.stop();
        }
        
        isAnsweringPhase = false;
        
        // Tạo thông báo kết quả dạng non-modal, auto-đóng sau 3 giây
        StringBuilder resultMessage = new StringBuilder();
        resultMessage.append("Kết quả vòng ").append(roundNumber).append(":\n\n");
        resultMessage.append("Bạn: ").append(String.format("%.1f điểm", player1Score))
                    .append(" (").append(player1Colors).append(")\n");
        resultMessage.append("Đối thủ: ").append(String.format("%.1f điểm", player2Score))
                   .append(" (").append(player2Colors).append(")\n\n");
        if (player1Score > player2Score) {
            resultMessage.append("Bạn thắng vòng này!");
        } else if (player2Score > player1Score) {
            resultMessage.append("Đối thủ thắng vòng này!");
        } else {
            resultMessage.append("Vòng này hòa!");
        }
        final JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Kết quả vòng " + roundNumber, true);
        JTextArea textArea = new JTextArea(resultMessage.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        dialog.getContentPane().add(new JScrollPane(textArea));
        JButton ok = new JButton("OK");
        ok.addActionListener(e -> dialog.dispose());
        JPanel btn = new JPanel();
        btn.add(ok);
        dialog.getContentPane().add(btn, BorderLayout.SOUTH);
        dialog.setSize(420, 260);
        dialog.setLocationRelativeTo(this);

        // Auto close sau 3 giây nếu người dùng không bấm
        Timer autoClose = new Timer(3000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (dialog.isShowing()) dialog.dispose();
            }
        });
        autoClose.setRepeats(false);
        autoClose.start();

        // Hiển thị dialog (modal theo frame chính)
        dialog.setVisible(true);

        // Gửi ACK sau khi dialog đã đóng
        clientController.sendRoundResultAck(roundNumber);
        
        // Cập nhật điểm số tổng cộng (server đã gửi điểm tổng cộng)
        scoreLabel.setText(String.format("Điểm: %.1f - %.1f", player1Score, player2Score));
        
        // Chuẩn bị cho vòng tiếp theo
        selectedColors.clear();
        instructionLabel.setText("Chuẩn bị vòng tiếp theo...");
    }

    // (Không cần wrapper reflection nữa)
    
    /**
     * Hiển thị kết thúc trận đấu
     */
    public void showGameOver(float player1FinalScore, float player2FinalScore,
                           String winner, String result) {
        if (gameTimer != null) {
            gameTimer.stop();
        }
        
        // Tạo thông báo kết thúc trận
        StringBuilder gameOverMessage = new StringBuilder();
        gameOverMessage.append("Trận đấu kết thúc!\n\n");
        gameOverMessage.append("Điểm cuối cùng:\n");
        gameOverMessage.append("Bạn: ").append(String.format("%.1f điểm\n", player1FinalScore));
        gameOverMessage.append("Đối thủ: ").append(String.format("%.1f điểm\n\n", player2FinalScore));
        gameOverMessage.append("Kết quả: ").append(result);
        
        if (winner.equals(clientController.getCurrentUser().getUsername())) {
            gameOverMessage.append("\n\nChúc mừng! Bạn đã thắng!");
        } else if (winner.equals("Hòa")) {
            gameOverMessage.append("\n\nTrận đấu hòa!");
        } else {
            gameOverMessage.append("\n\nBạn đã thua. Chúc may mắn lần sau!");
        }
        
        // Hiển thị lựa chọn Tái đấu / Về sảnh
        if (gameOverDialog != null && gameOverDialog.isShowing()) {
            gameOverDialog.dispose();
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        gameOverDialog = new JDialog(owner, "Kết thúc trận đấu", true);
        gameOverDialog.setLayout(new BorderLayout());
        JTextArea textArea = new JTextArea(gameOverMessage.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        gameOverDialog.add(new JScrollPane(textArea), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton rematchBtn = new JButton("Tái đấu");
        JButton lobbyBtn = new JButton("Về sảnh");
        buttons.add(rematchBtn);
        buttons.add(lobbyBtn);
        gameOverDialog.add(buttons, BorderLayout.SOUTH);
        gameOverDialog.setSize(480, 300);
        gameOverDialog.setLocationRelativeTo(this);
        gameOverDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        closingByAction = false;
        // Không gửi bất kỳ lệnh mạng nào khi đóng bằng X, để controller quyết định
        rematchBtn.addActionListener(e -> {
            closingByAction = true;
            gameOverDialog.dispose();
            clientController.requestRematch();
        });
        lobbyBtn.addActionListener(e -> {
            closingByAction = true;
            gameOverDialog.dispose();
            clientController.leaveRematch();
        });
        gameOverDialog.setVisible(true);
    }

    public void closeGameOverDialog() {
        if (gameOverDialog != null && gameOverDialog.isShowing()) {
            closingByAction = true;
            gameOverDialog.dispose();
        }
    }
}
