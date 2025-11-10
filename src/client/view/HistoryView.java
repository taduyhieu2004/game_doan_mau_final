package client.view;

import client.view.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * View lịch sử trận đấu với giao diện đẹp
 */
public class HistoryView extends JFrame {
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JButton closeButton;
    private JButton detailButton;
    private JPanel contentPanel;
    private JDialog detailDialog;
    
    public HistoryView() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        // Bảng lịch sử với style đẹp
        String[] columnNames = {"ID", "Đối thủ", "Kết quả", "Điểm của bạn", "Điểm đối thủ", "Thời gian", "Chi tiết"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (c instanceof JComponent) {
                    ((JComponent) c).setOpaque(true);
                }
                if (row % 2 == 0) {
                    c.setBackground(new Color(245, 245, 255));
                } else {
                    c.setBackground(Color.WHITE);
                }
                c.setForeground(Color.BLACK);
                return c;
            }
        };
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setRowHeight(35);
        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyTable.setGridColor(new Color(200, 200, 220));
        historyTable.setOpaque(true);
        historyTable.setBackground(Color.WHITE);
        
        // Ẩn cột chi tiết (cột cuối cùng)
        historyTable.getColumnModel().getColumn(6).setMinWidth(0);
        historyTable.getColumnModel().getColumn(6).setMaxWidth(0);
        historyTable.getColumnModel().getColumn(6).setWidth(0);
        
        // Style header
        JTableHeader header = historyTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(75, 0, 130));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        header.setOpaque(true);
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(75, 0, 130));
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
        
        // Nút đóng
        closeButton = UIHelper.createStyledButton(
            "Đóng",
            new Color(220, 20, 60),
            new Color(255, 69, 0),
            Color.WHITE,
            120, 40
        );
        
        // Nút xem chi tiết
        detailButton = UIHelper.createStyledButton(
            "Xem chi tiết",
            new Color(75, 0, 130),
            new Color(138, 43, 226),
            Color.WHITE,
            140, 40
        );
        detailButton.setEnabled(false);
    }
    
    private void setupLayout() {
        setTitle("Lịch sử trận đấu - Game Đoán Màu Online");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        
        contentPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintGradientBackground(g2d, this,
                    new Color(230, 230, 250),
                    new Color(221, 160, 221)
                );
                g2d.dispose();
            }
        };
        contentPanel.setOpaque(true);
        setContentPane(contentPanel);
        
        setBackground(new Color(230, 230, 250));
        
        // Panel header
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
            "Lịch sử trận đấu",
            new Font("Segoe UI", Font.BOLD, 28),
            new Color(75, 0, 130)
        );
        headerPanel.add(titleLabel);
        
        contentPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));
        
        // Panel bảng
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
        tablePanel.setOpaque(true);
        tablePanel.setBackground(new Color(255, 255, 255, 240));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        JTableHeader header = historyTable.getTableHeader();
        header.setVisible(true);
        header.repaint();
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        
        // Panel nút
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        buttonPanel.add(detailButton);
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
        
        detailButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showMatchDetail();
            }
        });
        
        // Kích hoạt nút chi tiết khi chọn hàng
        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                detailButton.setEnabled(historyTable.getSelectedRow() >= 0);
            }
        });
    }
    
    /**
     * Hiển thị chi tiết trận đấu
     */
    private void showMatchDetail() {
        int selectedRow = historyTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng chọn một trận đấu để xem chi tiết.", 
                "Thông báo", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Lấy dữ liệu chi tiết từ cột cuối (ẩn)
        Object detailObj = tableModel.getValueAt(selectedRow, 6);
        String detailData = detailObj != null ? detailObj.toString() : "";
        
        if (detailData == null || detailData.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Trận đấu này không có dữ liệu chi tiết.", 
                "Thông báo", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Debug: in ra console để kiểm tra
        System.out.println("Detail data: " + detailData);
        
        // Parse và hiển thị chi tiết
        showDetailDialog(detailData);
    }
    
    /**
     * Hiển thị dialog chi tiết trận đấu
     */
    private void showDetailDialog(String detailData) {
        if (detailDialog != null && detailDialog.isShowing()) {
            detailDialog.dispose();
        }
        
        detailDialog = new JDialog(this, "Chi tiết trận đấu", true);
        detailDialog.setSize(700, 500);
        detailDialog.setLocationRelativeTo(this);
        
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        textArea.setText(formatDetailData(detailData));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton closeBtn = new JButton("Đóng");
        closeBtn.addActionListener(e -> detailDialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(closeBtn);
        
        detailDialog.setLayout(new BorderLayout());
        detailDialog.add(scrollPane, BorderLayout.CENTER);
        detailDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        detailDialog.setVisible(true);
    }
    
    /**
     * Format dữ liệu chi tiết để hiển thị
     */
    private String formatDetailData(String detailData) {
        if (detailData == null || detailData.trim().isEmpty()) {
            return "Không có dữ liệu chi tiết cho trận đấu này.";
        }
        
        StringBuilder sb = new StringBuilder();
        String[] rounds = detailData.split("\\|");
        
        if (rounds.length == 0 || (rounds.length == 1 && rounds[0].trim().isEmpty())) {
            return "Không có dữ liệu chi tiết cho trận đấu này.";
        }
        
        for (String roundData : rounds) {
            if (roundData == null || roundData.trim().isEmpty()) {
                continue;
            }
            
            // Debug: in ra để kiểm tra
            System.out.println("Processing round data: " + roundData);
            
            try {
                String[] parts = roundData.split(":");
                System.out.println("Parts length: " + parts.length);
                if (parts.length >= 8) {
                    int roundNum = Integer.parseInt(parts[0]);
                    String ans1 = (parts[1] == null || parts[1].trim().isEmpty()) ? "Không trả lời" : parts[1].trim();
                    String ans2 = (parts[2] == null || parts[2].trim().isEmpty()) ? "Không trả lời" : parts[2].trim();
                    String correct = (parts[3] == null || parts[3].trim().isEmpty()) ? "N/A" : parts[3].trim();
                    
                    // Parse time và score với xử lý lỗi tốt hơn
                    long time1 = 0;
                    long time2 = 0;
                    float score1 = 0;
                    float score2 = 0;
                    
                    try {
                        time1 = (parts[4] == null || parts[4].trim().isEmpty()) ? 0 : Long.parseLong(parts[4].trim());
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse time1: " + parts[4]);
                        time1 = 0;
                    }
                    
                    try {
                        time2 = (parts[5] == null || parts[5].trim().isEmpty()) ? 0 : Long.parseLong(parts[5].trim());
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse time2: " + parts[5]);
                        time2 = 0;
                    }
                    
                    try {
                        score1 = (parts[6] == null || parts[6].trim().isEmpty()) ? 0 : Float.parseFloat(parts[6].trim());
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse score1: " + parts[6] + " - " + e.getMessage());
                        score1 = 0;
                    }
                    
                    try {
                        score2 = (parts[7] == null || parts[7].trim().isEmpty()) ? 0 : Float.parseFloat(parts[7].trim());
                    } catch (NumberFormatException e) {
                        System.err.println("Lỗi parse score2: " + parts[7] + " - " + e.getMessage());
                        score2 = 0;
                    }
                    
                    sb.append("═══════════════════════════════════════\n");
                    sb.append("VÒNG ").append(roundNum).append("\n");
                    sb.append("═══════════════════════════════════════\n");
                    sb.append("Câu trả lời đúng: ").append(correct).append("\n");
                    sb.append("Bạn: ").append(ans1).append(" (");
                    sb.append(String.format("%.2f", time1 / 1000.0)).append("s) - ");
                    sb.append(String.format("%.1f điểm", score1)).append("\n");
                    sb.append("Đối thủ: ").append(ans2).append(" (");
                    sb.append(String.format("%.2f", time2 / 1000.0)).append("s) - ");
                    sb.append(String.format("%.1f điểm", score2)).append("\n\n");
                } else {
                    sb.append("Lỗi định dạng dữ liệu vòng: ").append(roundData).append("\n");
                }
            } catch (Exception e) {
                sb.append("Lỗi xử lý dữ liệu vòng: ").append(roundData).append("\n");
                sb.append("Chi tiết lỗi: ").append(e.getMessage()).append("\n\n");
            }
        }
        
        if (sb.length() == 0) {
            return "Không thể parse dữ liệu chi tiết.\nDữ liệu gốc: " + detailData;
        }
        
        return sb.toString();
    }
    
    /**
     * Cập nhật dữ liệu lịch sử
     */
    public void updateHistory(String historyData) {
        tableModel.setRowCount(0);
        
        if (historyData == null || historyData.trim().isEmpty()) {
            System.out.println("History data is empty");
            return;
        }
        
        System.out.println("Received history data: " + historyData);
        
        // Format: matchId:opponent:result:myScore:opponentScore:time:detailData###matchId:...
        // Dùng ### để phân tách matches (tránh xung đột với | trong detailData)
        String[] matches = historyData.split("###");
        System.out.println("Number of matches: " + matches.length);
        
        for (int i = 0; i < matches.length; i++) {
            String matchData = matches[i];
            System.out.println("Processing match " + i + ": " + matchData);
            
            // Format: matchId:opponent:result:myScore:opponentScore:time:detailData
            // detailData có thể chứa nhiều dấu : và |, nên ta cần tách 6 phần đầu (matchId đến time)
            // Phần còn lại là detailData
            String[] parts = matchData.split(":", 7); // Split thành tối đa 7 phần (6 phần đầu + 1 phần detailData)
            
            if (parts.length >= 7) {
                String matchId = parts[0];
                String opponent = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                String result = URLDecoder.decode(parts[2], StandardCharsets.UTF_8);
                String myScore = parts[3];
                String opponentScore = parts[4];
                String time = URLDecoder.decode(parts[5], StandardCharsets.UTF_8);
                // Phần cuối cùng (index 6) là toàn bộ detailData (có thể chứa nhiều dấu : và |)
                String detailData = URLDecoder.decode(parts[6], StandardCharsets.UTF_8);
                
                System.out.println("Match ID: " + matchId + ", Opponent: " + opponent + ", Result: " + result);
                System.out.println("Detail data length: " + detailData.length());
                
                Object[] row = {
                    matchId,
                    opponent,
                    result,
                    myScore,
                    opponentScore,
                    time,
                    detailData // Ẩn, dùng để hiển thị chi tiết
                };
                tableModel.addRow(row);
            } else {
                System.out.println("Invalid match data format, parts.length = " + parts.length);
                System.out.println("Match data: " + matchData);
            }
        }
        
        SwingUtilities.invokeLater(() -> {
            historyTable.revalidate();
            historyTable.repaint();
            repaint();
        });
    }
}

