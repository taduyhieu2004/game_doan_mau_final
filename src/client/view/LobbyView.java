package client.view;

import client.controller.ClientController;
import client.view.component.PlayerInfo;
import shared.model.PlayerStatus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * View sảnh chờ
 */
public class LobbyView extends JPanel {
    private ClientController clientController;
    
    private JLabel welcomeLabel;
    private JTable playerTable;
    private DefaultTableModel tableModel;
    private JButton inviteButton;
    private JButton leaderboardButton;
    private JButton logoutButton;
    private JLabel statusLabel;
    
    public LobbyView(ClientController clientController) {
        this.clientController = clientController;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        // Label chào mừng
        welcomeLabel = new JLabel();
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(25, 25, 112));
        
        // Bảng danh sách người chơi
        String[] columnNames = {"Tên người chơi", "Điểm xếp hạng", "Trạng thái"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        playerTable = new JTable(tableModel);
        playerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        playerTable.setRowHeight(25);
        playerTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        playerTable.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Nút thách đấu
        inviteButton = new JButton("Thách đấu");
        inviteButton.setFont(new Font("Arial", Font.BOLD, 14));
        inviteButton.setPreferredSize(new Dimension(120, 35));
        inviteButton.setEnabled(false);
        
        // Nút bảng xếp hạng
        leaderboardButton = new JButton("Bảng xếp hạng");
        leaderboardButton.setFont(new Font("Arial", Font.BOLD, 14));
        leaderboardButton.setPreferredSize(new Dimension(150, 35));
        
        // Nút đăng xuất
        logoutButton = new JButton("Đăng xuất");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.setPreferredSize(new Dimension(120, 35));
        
        // Label trạng thái
        statusLabel = new JLabel("Chọn một người chơi để thách đấu");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setForeground(Color.GRAY);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        // Panel header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 248, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        
        // Panel nút
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 248, 255));
        buttonPanel.add(leaderboardButton);
        buttonPanel.add(logoutButton);
        
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        // Panel bảng người chơi
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(25, 25, 112), 2),
            "Danh sách người chơi",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            new Color(25, 25, 112)
        ));
        
        JScrollPane scrollPane = new JScrollPane(playerTable);
        scrollPane.setPreferredSize(new Dimension(600, 300));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        
        // Panel điều khiển
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBackground(new Color(240, 248, 255));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        controlPanel.add(statusLabel, BorderLayout.WEST);
        controlPanel.add(inviteButton, BorderLayout.EAST);
        
        mainPanel.add(controlPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        // Xử lý chọn hàng trong bảng
        playerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateInviteButtonState();
            }
        });
        
        // Nút thách đấu
        inviteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performInvite();
            }
        });
        
        // Nút bảng xếp hạng
        leaderboardButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clientController.getLeaderboard();
            }
        });
        
        // Nút đăng xuất
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int choice = JOptionPane.showConfirmDialog(LobbyView.this,
                    "Bạn có chắc chắn muốn đăng xuất?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION);
                
                if (choice == JOptionPane.YES_OPTION) {
                    clientController.logout();
                }
            }
        });
    }
    
    private void updateInviteButtonState() {
        int selectedRow = playerTable.getSelectedRow();
        if (selectedRow == -1) {
            inviteButton.setEnabled(false);
            statusLabel.setText("Chọn một người chơi để thách đấu");
            return;
        }
        
        String selectedUsername = (String) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 2);
        
        // Không thể thách đấu chính mình
        if (selectedUsername.equals(clientController.getCurrentUser().getUsername())) {
            inviteButton.setEnabled(false);
            statusLabel.setText("Không thể thách đấu chính mình");
            return;
        }
        
        // Chỉ có thể thách đấu người đang online
        if (status.equals(PlayerStatus.ONLINE.getDisplayName())) {
            inviteButton.setEnabled(true);
            statusLabel.setText("Có thể thách đấu " + selectedUsername);
        } else {
            inviteButton.setEnabled(false);
            statusLabel.setText("Không thể thách đấu " + selectedUsername + " (đang bận)");
        }
    }
    
    private void performInvite() {
        int selectedRow = playerTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        String targetUsername = (String) tableModel.getValueAt(selectedRow, 0);
        
        int choice = JOptionPane.showConfirmDialog(this,
            "Bạn có muốn thách đấu " + targetUsername + "?",
            "Xác nhận thách đấu",
            JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            clientController.invitePlayer(targetUsername);
            statusLabel.setText("Đã gửi lời mời thách đấu đến " + targetUsername);
        }
    }
    
    /**
     * Cập nhật danh sách người chơi
     */
    public void updatePlayerList(List<PlayerInfo> playerList) {
        System.out.println("LobbyView cập nhật danh sách người chơi, số lượng: " + playerList.size());
        
        // Cập nhật label chào mừng
        if (clientController.getCurrentUser() != null) {
            welcomeLabel.setText("Chào mừng, " + clientController.getCurrentUser().getUsername() + "!");
        }
        
        // Xóa dữ liệu cũ
        tableModel.setRowCount(0);
        
        // Thêm dữ liệu mới
        for (PlayerInfo player : playerList) {
            Object[] row = {
                player.getUsername(),
                player.getRankingScore(),
                player.getStatus().getDisplayName()
            };
            System.out.println("Thêm vào bảng: " + player.getUsername() + " - " + player.getStatus().getDisplayName());
            tableModel.addRow(row);
        }
        
        // Cập nhật trạng thái nút thách đấu
        updateInviteButtonState();
    }
}
