package client.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * View bảng xếp hạng
 */
public class LeaderboardView extends JFrame {
    private JTable leaderboardTable;
    private DefaultTableModel tableModel;
    private JButton closeButton;
    
    public LeaderboardView() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        // Bảng xếp hạng
        String[] columnNames = {"Hạng", "Tên người chơi", "Điểm xếp hạng", "Số trận", "Tỷ lệ thắng (%)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        leaderboardTable = new JTable(tableModel);
        leaderboardTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        leaderboardTable.setRowHeight(25);
        leaderboardTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        leaderboardTable.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Nút đóng
        closeButton = new JButton("Đóng");
        closeButton.setFont(new Font("Arial", Font.BOLD, 14));
        closeButton.setPreferredSize(new Dimension(100, 35));
    }
    
    private void setupLayout() {
        setTitle("Bảng xếp hạng - Game Đoán Màu Online");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        // Panel header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(240, 248, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("Bảng xếp hạng");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(25, 25, 112));
        headerPanel.add(titleLabel);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        // Panel bảng
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(25, 25, 112), 2),
            "Top người chơi",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            new Color(25, 25, 112)
        ));
        
        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        
        // Panel nút
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(240, 248, 255));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });
    }
    
    /**
     * Cập nhật dữ liệu bảng xếp hạng
     */
    public void updateLeaderboard(String leaderboardData) {
        // Xóa dữ liệu cũ
        tableModel.setRowCount(0);
        
        if (leaderboardData.isEmpty()) {
            return;
        }
        
        // Phân tích dữ liệu
        String[] players = leaderboardData.split(";");
        for (int i = 0; i < players.length; i++) {
            String[] playerInfo = players[i].split(",");
            if (playerInfo.length >= 4) {
                String username = playerInfo[0];
                int rankingScore = Integer.parseInt(playerInfo[1]);
                int totalMatches = Integer.parseInt(playerInfo[2]);
                double winRate = Double.parseDouble(playerInfo[3]);
                
                Object[] row = {
                    i + 1, // Hạng
                    username,
                    rankingScore,
                    totalMatches,
                    String.format("%.1f", winRate)
                };
                tableModel.addRow(row);
            }
        }
    }
}
