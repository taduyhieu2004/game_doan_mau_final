package client.view;

import client.controller.ClientController;
import client.view.component.PlayerInfo;
import client.view.util.UIHelper;
import shared.model.PlayerStatus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;

/**
 * View sảnh chờ với giao diện đẹp
 */
public class LobbyView extends JPanel {
    private ClientController clientController;

    private JLabel welcomeLabel;
    private JTable playerTable;
    private DefaultTableModel tableModel;
    private JButton inviteButton;
    private JButton leaderboardButton;
    private JButton historyButton;
    private JButton logoutButton;
    private JLabel statusLabel;

    private Image backgroundImage;

    public LobbyView(ClientController clientController) {
        this.clientController = clientController;
        
        // Load ảnh nền từ đường dẫn tuyệt đối
        try {
            String imagePath = "C:\\Users\\DELL\\Downloads\\ltm\\src\\background.jpg";
            File imageFile = new File(imagePath);
            if (imageFile.exists() && imageFile.isFile()) {
                backgroundImage = new ImageIcon(imagePath).getImage();
            } else {
                System.out.println("Không tìm thấy file ảnh nền tại: " + imagePath);
                backgroundImage = null;
            }
        } catch (Exception e) {
            System.out.println("Không thể load ảnh nền: " + e.getMessage());
            backgroundImage = null;
        }

        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            g2d.dispose();
        }
    }

    private void initializeComponents() {
        // Label chào mừng với style đẹp
        welcomeLabel = new JLabel();
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setForeground(new Color(25, 25, 112));

        // Bảng danh sách người chơi với style đẹp
        String[] columnNames = {"Tên người chơi", "Điểm xếp hạng", "Trạng thái"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        playerTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                // Cột trạng thái (cột 2) - hiển thị nút màu
                if (column == 2) {
                    Object value = getValueAt(row, column);
                    final String status = value != null ? value.toString() : "";

                    JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
                    statusPanel.setOpaque(false);

                    // Xác định màu dựa trên trạng thái
                    final Color statusColor;
                    if (status.equals(PlayerStatus.ONLINE.getDisplayName())) {
                        statusColor = new Color(46, 204, 113); // Xanh lá
                    } else if (status.equals(PlayerStatus.PLAYING.getDisplayName())) {
                        statusColor = new Color(241, 196, 15); // Vàng
                    } else {
                        statusColor = new Color(231, 76, 60); // Đỏ
                    }

                    JLabel statusButton = new JLabel() {
                        @Override
                        protected void paintComponent(Graphics g) {
                            Graphics2D g2d = (Graphics2D) g.create();
                            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                            // Vẽ nút tròn với màu tương ứng
                            int size = Math.min(getWidth() - 10, getHeight() - 6);
                            int x = (getWidth() - size) / 2;
                            int y = (getHeight() - size) / 2;

                            g2d.setColor(statusColor);
                            g2d.fillOval(x, y, size, size);

                            // Border nhẹ
                            g2d.setColor(statusColor.darker());
                            g2d.setStroke(new BasicStroke(1.5f));
                            g2d.drawOval(x, y, size, size);

                            g2d.dispose();
                        }
                    };

                    statusButton.setPreferredSize(new Dimension(20, 20));
                    statusButton.setOpaque(false);
                    statusPanel.add(statusButton);

                    // Set background cho panel dựa trên selection
                    if (isRowSelected(row)) {
                        statusPanel.setBackground(new Color(100, 149, 245, 120));
                    } else {
                        if (row % 2 == 0) {
                            statusPanel.setBackground(new Color(245, 245, 245, 120));
                        } else {
                            statusPanel.setBackground(new Color(255, 255, 255, 120));
                        }
                    }
                    statusPanel.setOpaque(true);

                    return statusPanel;
                }

                // Các cột khác - render bình thường
                Component c = super.prepareRenderer(renderer, row, column);
                // Đảm bảo component không trong suốt để text hiển thị
                if (c instanceof JComponent) {
                    ((JComponent) c).setOpaque(true);
                }
                if (isRowSelected(row)) {
                    // màu xanh chọn nhưng mờ
                    c.setBackground(new Color(100, 149, 237, 120)); // alpha 120
                    c.setForeground(Color.WHITE);
                } else {
                    if (row % 2 == 0) {
                        // hàng chẵn mờ
                        c.setBackground(new Color(245, 245, 255, 120));
                    } else {
                        // hàng lẻ mờ
                        c.setBackground(new Color(255, 255, 255, 120));
                    }
                    c.setForeground(Color.BLACK);
                }

                return c;
            }
        };
        playerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        playerTable.setRowHeight(35);
        playerTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        playerTable.setSelectionBackground(new Color(100, 149, 237));
        playerTable.setSelectionForeground(Color.WHITE);
        playerTable.setGridColor(new Color(200, 200, 220));
        playerTable.setOpaque(false);
        playerTable.setBackground(new Color(0,0,0,0)); // transparent

        // Style header với custom renderer để đảm bảo text hiển thị
        JTableHeader header = playerTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setOpaque(true); // Đảm bảo header không trong suốt
        header.setReorderingAllowed(false); // Tắt reordering để tránh lỗi render
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(70, 130, 180));
                c.setForeground(Color.WHITE);
                if (c instanceof JComponent) {
                    ((JComponent) c).setOpaque(true);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                }
                return c;
            }
        });

        // Nút với style đẹp (bỏ emoji để tránh lỗi hiển thị trên Windows)
        inviteButton = UIHelper.createStyledButton(
            "Thách đấu",
            new Color(255, 140, 0),
            new Color(255, 165, 0),
            Color.WHITE,
            160, 40
        );
        inviteButton.setEnabled(false);

        leaderboardButton = UIHelper.createStyledButton(
            "Bảng xếp hạng",
            new Color(70, 130, 180),
            new Color(100, 149, 237),
            Color.WHITE,
            180, 40
        );
        historyButton = UIHelper.createStyledButton(
            "Xem lịch sử",
            new Color(75, 0, 130),
            new Color(138, 43, 226),
            Color.WHITE,
            160, 40
        );

        logoutButton = UIHelper.createStyledButton(
            "Đăng xuất",
            new Color(220, 20, 60),
            new Color(255, 69, 0),
            Color.WHITE,
            140, 40
        );

        // Label trạng thái
        statusLabel = new JLabel("Chọn một người chơi để thách đấu");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        statusLabel.setForeground(new Color(70, 70, 70));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setOpaque(false);

        // Panel header với glassmorphism
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));

        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        // Panel nút
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(historyButton);
        buttonPanel.add(leaderboardButton);
        buttonPanel.add(logoutButton);

        headerPanel.add(buttonPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));

        // Panel bảng người chơi với glassmorphism
        JPanel tablePanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintRoundedGradient(g2d, 0, 0, getWidth(), getHeight(), 20,
                    new Color(255, 255, 255, 120), // alpha thấp => mờ
                    new Color(255, 255, 255, 100)   // alpha thấp => mờ
                );

                g2d.dispose();
            }
        };
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(playerTable);
        scrollPane.setPreferredSize(new Dimension(700, 350));
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false); // Đảm bảo viewport có nền để text hiển thị
        scrollPane.getViewport().setBackground(Color.WHITE);
        // Đảm bảo header được hiển thị
        JTableHeader header = playerTable.getTableHeader();
        header.setVisible(true);
        header.repaint();
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Title cho bảng
        JLabel tableTitle = new JLabel("Danh sách người chơi");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(new Color(25, 25, 112));
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tablePanel.add(tableTitle, BorderLayout.NORTH);

        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // Panel điều khiển
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setOpaque(false);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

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

        // Nút xem lịch sử
        historyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clientController.getMatchHistory();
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

        // Sắp xếp: online lên đầu, còn lại giữ nguyên thứ tự
        playerList.sort((p1, p2) -> {
            // Online lên trước
            boolean p1Online = p1.getStatus() == PlayerStatus.ONLINE;
            boolean p2Online = p2.getStatus() == PlayerStatus.ONLINE;

            if (p1Online && !p2Online) return -1;  // p1 trước
            if (!p1Online && p2Online) return 1;   // p2 trước
            return 0; // giữ nguyên thứ tự
        });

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