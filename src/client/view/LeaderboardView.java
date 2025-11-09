package client.view;

import client.view.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * View bảng xếp hạng với giao diện đẹp
 */
public class LeaderboardView extends JFrame {
    private JTable leaderboardTable;
    private DefaultTableModel tableModel;
    private JButton closeButton;
    private JPanel contentPanel;
    
    public LeaderboardView() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    // Không override paint() vì gây vấn đề repaint, sử dụng paintComponent trong contentPanel
    
    private void initializeComponents() {
        // Bảng xếp hạng với style đẹp (bỏ emoji để tránh lỗi hiển thị trên Windows)
        String[] columnNames = {"Hạng", "Tên người chơi", "Điểm xếp hạng", "Số trận", "Tỷ lệ thắng (%)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        leaderboardTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                // Đảm bảo component không trong suốt để text hiển thị
                if (c instanceof JComponent) {
                    ((JComponent) c).setOpaque(true);
                }
                if (row == 0) {
                    // Top 1 với màu vàng
                    c.setBackground(new Color(255, 215, 0));
                    c.setForeground(Color.BLACK);
                } else if (row == 1) {
                    // Top 2 với màu bạc
                    c.setBackground(new Color(192, 192, 192));
                    c.setForeground(Color.BLACK);
                } else if (row == 2) {
                    // Top 3 với màu đồng
                    c.setBackground(new Color(205, 127, 50));
                    c.setForeground(Color.WHITE);
                } else {
                    if (row % 2 == 0) {
                        c.setBackground(new Color(255, 245, 250));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        };
        leaderboardTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        leaderboardTable.setRowHeight(40);
        leaderboardTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        leaderboardTable.setGridColor(new Color(200, 200, 220));
        leaderboardTable.setOpaque(true); // Đảm bảo bảng không trong suốt
        leaderboardTable.setBackground(Color.WHITE);
        
        // Style header với custom renderer để đảm bảo text hiển thị
        JTableHeader header = leaderboardTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(255, 105, 180));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        header.setOpaque(true); // Đảm bảo header không trong suốt
        header.setReorderingAllowed(false); // Tắt reordering để tránh lỗi render
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(255, 105, 180));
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
        
        // Nút đóng với style đẹp
        closeButton = UIHelper.createStyledButton(
            "Đóng",
            new Color(220, 20, 60),
            new Color(255, 69, 0),
            Color.WHITE,
            120, 40
        );
    }
    
    private void setupLayout() {
        setTitle("Bảng xếp hạng - Game Đoán Màu Online");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        
        contentPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintGradientBackground(g2d, this,
                    new Color(255, 228, 225),
                    new Color(255, 182, 193)
                );
                g2d.dispose();
            }
        };
        contentPanel.setOpaque(true);
        setContentPane(contentPanel);
        
        // Đảm bảo frame được repaint đúng cách
        setBackground(new Color(255, 228, 225));
        
        // Panel header với glassmorphism
        JPanel headerPanel = new JPanel() {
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
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 15, 25));
        
        JLabel titleLabel = UIHelper.createStyledLabel(
            "Bảng xếp hạng",
            new Font("Segoe UI", Font.BOLD, 28),
            new Color(199, 21, 133)
        );
        headerPanel.add(titleLabel);
        
        contentPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));
        
        // Panel bảng với glassmorphism
        JPanel tablePanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintRoundedGradient(g2d, 0, 0, getWidth(), getHeight(), 25,
                    new Color(255, 255, 255, 240),
                    new Color(255, 255, 255, 220)
                );
                g2d.dispose();
            }
        };
        tablePanel.setOpaque(true); // Đảm bảo panel có nền để hiển thị đúng
        tablePanel.setBackground(new Color(255, 255, 255, 240));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(true); // Đảm bảo viewport có nền để text hiển thị
        scrollPane.getViewport().setBackground(Color.WHITE);
        // Đảm bảo header được hiển thị
        JTableHeader header = leaderboardTable.getTableHeader();
        header.setVisible(true);
        header.repaint();
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        
        // Panel nút
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        contentPanel.add(mainPanel, BorderLayout.CENTER);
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
        
        // Đảm bảo repaint để hiển thị dữ liệu
        SwingUtilities.invokeLater(() -> {
            leaderboardTable.revalidate();
            leaderboardTable.repaint();
            repaint();
        });
    }
}
