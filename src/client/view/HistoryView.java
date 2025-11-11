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
        detailDialog.setSize(800, 560);
        detailDialog.setLocationRelativeTo(this);
        
        // Panel chi tiết đẹp mắt thay vì chỉ text
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintGradientBackground(g2d, this,
                    new Color(240, 248, 255),
                    new Color(221, 160, 221)
                );
                g2d.dispose();
            }
        };
        wrapper.setOpaque(true);
        wrapper.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Tiêu đề
        JLabel title = UIHelper.createStyledLabel(
            "Chi tiết từng vòng",
            new Font("Segoe UI", Font.BOLD, 22),
            new Color(75, 0, 130)
        );
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        wrapper.add(title, BorderLayout.NORTH);
        
        // Nội dung cuộn
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        wrapper.add(scrollPane, BorderLayout.CENTER);
        
        // Nút đóng
        JButton closeBtn = UIHelper.createStyledButton(
            "Đóng",
            new Color(220, 20, 60),
            new Color(255, 69, 0),
            Color.WHITE,
            120, 38
        );
        closeBtn.addActionListener(e -> detailDialog.dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeBtn);
        wrapper.add(buttonPanel, BorderLayout.SOUTH);
        
        // Build các thẻ vòng đấu
        buildRoundCards(content, detailData);
        
        detailDialog.setContentPane(wrapper);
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
     * Tạo các thẻ hiển thị từng vòng (UI đẹp)
     */
    private void buildRoundCards(JPanel container, String detailData) {
        container.removeAll();
        
        String[] rounds = detailData.split("\\|");
        if (rounds.length == 0 || (rounds.length == 1 && rounds[0].trim().isEmpty())) {
            JLabel empty = new JLabel("Không có dữ liệu chi tiết cho trận đấu này.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            empty.setForeground(Color.DARK_GRAY);
            container.add(empty);
            container.revalidate();
            container.repaint();
            return;
        }
        
        for (String roundData : rounds) {
            if (roundData == null || roundData.trim().isEmpty()) continue;
            // Định dạng: round:ans1:ans2:correct:time1:time2:score1:score2
            String[] p = roundData.split(":");
            if (p.length < 8) continue;
            int roundNum = safeParseInt(p[0], 0);
            String ans1 = safeText(p[1]);
            String ans2 = safeText(p[2]);
            String correct = safeText(p[3]);
            long time1 = safeParseLong(p[4], 0);
            long time2 = safeParseLong(p[5], 0);
            float score1 = safeParseFloat(p[6], 0f);
            float score2 = safeParseFloat(p[7], 0f);
            
            JPanel card = createRoundCard(roundNum, correct, ans1, time1, score1, ans2, time2, score2);
            container.add(card);
            container.add(Box.createVerticalStrut(10));
        }
        
        container.revalidate();
        container.repaint();
    }
    
    private JPanel createRoundCard(int roundNum, String correct, String myAns, long myTime, float myScore,
                                   String oppAns, long oppTime, float oppScore) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintRoundedGradient(g2d, 0, 0, getWidth(), getHeight(), 18,
                    new Color(255, 255, 255, 240),
                    new Color(245, 245, 255, 220)
                );
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        
        // Header: Vòng X + dải màu đúng
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Vòng " + roundNum);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(75, 0, 130));
        header.add(title, BorderLayout.WEST);
        
        JPanel correctPanel = createColorChipsPanel("Đúng", correct);
        header.add(correctPanel, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        
        // Nội dung: Bên trái là của bạn, bên phải là đối thủ
        JPanel body = new JPanel(new GridLayout(1, 2, 10, 0));
        body.setOpaque(false);
        body.add(createSidePanel("Bạn", myAns, myTime, myScore, new Color(46, 139, 87)));
        body.add(createSidePanel("Đối thủ", oppAns, oppTime, oppScore, new Color(220, 20, 60)));
        card.add(body, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createSidePanel(String title, String answer, long time, float score, Color accent) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(accent);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(6));
        
        panel.add(createColorChipsPanel("Câu trả lời", answer));
        panel.add(Box.createVerticalStrut(6));
        
        panel.add(createInfoRow("Thời gian", String.format("%.2f s", time / 1000.0), accent));
        panel.add(Box.createVerticalStrut(4));
        panel.add(createInfoRow("Điểm", String.format("%.1f", score), accent));
        
        return panel;
    }
    
    private JPanel createInfoRow(String label, String value, Color accent) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel lb = new JLabel(label + ":");
        lb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lb.setForeground(new Color(80, 80, 90));
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 14));
        val.setForeground(accent.darker());
        row.add(lb, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        return row;
    }
    
    private JPanel createColorChipsPanel(String label, String csvColors) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        panel.setOpaque(false);
        JLabel lb = new JLabel(label + ": ");
        lb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lb.setForeground(new Color(90, 90, 100));
        panel.add(lb);
        if (csvColors != null && !csvColors.trim().isEmpty() && !"Không trả lời".equals(csvColors)) {
            String[] colors = csvColors.split(",");
            for (String c : colors) {
                panel.add(createColorChip(c.trim()));
            }
        } else {
            JLabel none = new JLabel("Không trả lời");
            none.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            none.setForeground(Color.GRAY);
            panel.add(none);
        }
        return panel;
    }
    
    private JComponent createColorChip(String name) {
        Color color = mapColorName(name);
        JLabel chip = new JLabel(name);
        chip.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chip.setForeground(Color.WHITE);
        chip.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2d.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.add(chip, BorderLayout.CENTER);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        return wrapper;
    }
    
    private Color mapColorName(String vn) {
        String s = vn.toLowerCase().trim();
        switch (s) {
            case "đỏ": return new Color(220, 20, 60);
            case "xanh lá": return new Color(60, 179, 113);
            case "xanh dương": return new Color(70, 130, 180);
            case "vàng": return new Color(255, 193, 7);
            case "tím": return new Color(147, 112, 219);
            case "cam": return new Color(255, 140, 0);
            case "hồng": return new Color(255, 105, 180);
            case "nâu": return new Color(139, 69, 19);
            default: return new Color(100, 100, 100);
        }
    }
    
    private int safeParseInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }
    private long safeParseLong(String s, long def) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return def; }
    }
    private float safeParseFloat(String s, float def) {
        try { return Float.parseFloat(s.trim()); } catch (Exception e) { return def; }
    }
    private String safeText(String s) {
        return (s == null || s.trim().isEmpty()) ? "Không trả lời" : s.trim();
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

