package client.view;

import client.controller.ClientController;
import client.view.util.UIHelper;
import client.view.util.MusicPlayer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * View trận đấu với animation và giao diện đẹp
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
    private JDialog currentRoundResultDialog; // Dialog kết quả vòng hiện tại
    private boolean closingByAction;
    
    // Animation timer
    private Timer pulseTimer;
    private float pulseAlpha = 1.0f;
    
    // Particle effects cho background
    private List<Particle> particles;
    private Timer particleTimer;
    private Random random;
    
    // Music player
    private MusicPlayer musicPlayer;
    
    // Animated background gradient
    private float gradientOffset = 0.0f;
    private Timer gradientTimer;
    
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
        this.particles = new ArrayList<>();
        this.random = new Random();
        
        // Khởi tạo music player và phát nhạc nền
        musicPlayer = new MusicPlayer();
        musicPlayer.playBackgroundMusic();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        startParticleEffects();
        startGradientAnimation();
    }
    
    /**
     * Class Particle cho hiệu ứng background
     */
    private static class Particle {
        float x, y;
        float vx, vy;
        float size;
        Color color;
        float alpha;
        
        Particle(float x, float y, float vx, float vy, float size, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.size = size;
            this.color = color;
            this.alpha = 0.3f + (float) Math.random() * 0.4f;
        }
        
        void update(int width, int height) {
            x += vx;
            y += vy;
            
            // Bounce off edges
            if (x < 0 || x > width) vx = -vx;
            if (y < 0 || y > height) vy = -vy;
            
            // Wrap around
            if (x < 0) x = width;
            if (x > width) x = 0;
            if (y < 0) y = height;
            if (y > height) y = 0;
        }
    }
    
    /**
     * Khởi động particle effects
     */
    private void startParticleEffects() {
        // Tạo particles
        for (int i = 0; i < 30; i++) {
            particles.add(new Particle(
                random.nextFloat() * 1000,
                random.nextFloat() * 700,
                (random.nextFloat() - 0.5f) * 2,
                (random.nextFloat() - 0.5f) * 2,
                3 + random.nextFloat() * 5,
                new Color(255, 255, 255, 100)
            ));
        }
        
        particleTimer = new Timer(16, e -> {
            for (Particle p : particles) {
                p.update(getWidth(), getHeight());
            }
            repaint();
        });
        particleTimer.start();
    }
    
    /**
     * Khởi động gradient animation
     */
    private void startGradientAnimation() {
        gradientTimer = new Timer(50, e -> {
            gradientOffset += 0.01f;
            if (gradientOffset > 1.0f) gradientOffset = 0.0f;
            repaint();
        });
        gradientTimer.start();
    }
    
    /**
     * Cleanup khi view bị đóng
     */
    public void cleanup() {
        if (musicPlayer != null) {
            musicPlayer.stopBackgroundMusic();
        }
        if (particleTimer != null) {
            particleTimer.stop();
        }
        if (gradientTimer != null) {
            gradientTimer.stop();
        }
        if (gameTimer != null) {
            gameTimer.stop();
        }
        if (pulseTimer != null) {
            pulseTimer.stop();
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int width = getWidth();
        int height = getHeight();
        
        // Animated gradient background với nhiều màu
        float offset = gradientOffset;
        Color[] colors = {
            new Color(255, 107, 107), // Coral Red
            new Color(255, 159, 64),  // Orange
            new Color(255, 206, 84),  // Yellow
            new Color(75, 192, 192),   // Turquoise
            new Color(54, 162, 235),   // Blue
            new Color(153, 102, 255), // Purple
            new Color(255, 107, 107)   // Loop back
        };
        
        // Tạo gradient động với nhiều điểm dừng
        int colorIndex = (int) (offset * (colors.length - 1));
        float t = (offset * (colors.length - 1)) - colorIndex;
        Color color1 = colors[colorIndex];
        Color color2 = colors[(colorIndex + 1) % colors.length];
        
        // Interpolate giữa 2 màu
        int r = (int) (color1.getRed() * (1 - t) + color2.getRed() * t);
        int gr = (int) (color1.getGreen() * (1 - t) + color2.getGreen() * t);
        int b = (int) (color1.getBlue() * (1 - t) + color2.getBlue() * t);
        Color currentColor1 = new Color(r, gr, b);
        
        Color currentColor2 = colors[(colorIndex + 2) % colors.length];
        
        // Gradient với góc thay đổi
        double angle = offset * Math.PI * 2;
        float x1 = (float) (width / 2 + Math.cos(angle) * width * 0.5);
        float y1 = (float) (height / 2 + Math.sin(angle) * height * 0.5);
        float x2 = (float) (width / 2 - Math.cos(angle) * width * 0.5);
        float y2 = (float) (height / 2 - Math.sin(angle) * height * 0.5);
        
        GradientPaint gradient = new GradientPaint(x1, y1, currentColor1, x2, y2, currentColor2);
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);
        
        // Vẽ particles
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
        for (Particle p : particles) {
            g2d.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), 
                (int) (p.alpha * 255)));
            g2d.fillOval((int) (p.x - p.size / 2), (int) (p.y - p.size / 2), 
                (int) p.size, (int) p.size);
        }
        
        g2d.dispose();
    }
    
    private void initializeComponents() {
        // Label vòng chơi với style đẹp và animation
        roundLabel = new JLabel("Vòng 1/5") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Text shadow
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x + 2, y + 2);
                
                // Main text với gradient
                GradientPaint textGradient = new GradientPaint(
                    0, 0, new Color(25, 25, 112),
                    getWidth(), getHeight(), new Color(70, 130, 180)
                );
                g2d.setPaint(textGradient);
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        roundLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        roundLabel.setForeground(new Color(25, 25, 112));
        
        // Label thời gian với pulse animation
        timerLabel = new JLabel("00:00") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                int currentTime = GameView.this.timeRemaining;
                
                // Pulse effect khi sắp hết thời gian
                if (currentTime <= 5 && currentTime > 0) {
                    float alpha = (float) (0.7 + 0.3 * Math.sin(System.currentTimeMillis() / 200.0));
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                    Color pulseColor = currentTime <= 3 ? Color.RED : Color.ORANGE;
                    g2d.setColor(pulseColor);
                } else {
                    g2d.setColor(getForeground());
                }
                
                FontMetrics fm = g2d.getFontMetrics(getFont());
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        timerLabel.setForeground(new Color(220, 20, 60));
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Label hướng dẫn
        instructionLabel = new JLabel("Chuẩn bị...");
        instructionLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        instructionLabel.setForeground(new Color(70, 70, 70));
        instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Panel hiển thị màu sắc cần nhớ với glassmorphism
        colorDisplayPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 25)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintRoundedGradient(g2d, 0, 0, getWidth(), getHeight(), 25,
                    new Color(255, 255, 255, 240),
                    new Color(255, 255, 255, 200)
                );
                g2d.dispose();
            }
        };
        colorDisplayPanel.setOpaque(false);
        colorDisplayPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Panel chọn màu sắc
        colorSelectionPanel = new JPanel(new GridLayout(2, 4, 15, 15)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintRoundedGradient(g2d, 0, 0, getWidth(), getHeight(), 25,
                    new Color(255, 255, 255, 240),
                    new Color(255, 255, 255, 200)
                );
                g2d.dispose();
            }
        };
        colorSelectionPanel.setOpaque(false);
        colorSelectionPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Tạo nút màu sắc với style đẹp
        colorButtons = new JButton[AVAILABLE_COLORS.length];
        for (int i = 0; i < AVAILABLE_COLORS.length; i++) {
            final int index = i;
            colorButtons[i] = new JButton(AVAILABLE_COLORS[i]) {
                private float scale = 1.0f;
                private Timer pulseTimer;
                
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    
                    Color baseColor = COLOR_VALUES[index];
                    boolean isHover = getModel().isRollover();
                    boolean isPressed = getModel().isPressed();
                    
                    // Animation scale khi hover
                    if (isHover && scale < 1.1f) {
                        scale += 0.05f;
                        if (scale > 1.1f) scale = 1.1f;
                    } else if (!isHover && scale > 1.0f) {
                        scale -= 0.05f;
                        if (scale < 1.0f) scale = 1.0f;
                    }
                    
                    Color drawColor = isPressed ? baseColor.darker().darker() :
                                     (isHover ? baseColor.brighter() : baseColor);
                    
                    // Tính toán kích thước với scale
                    int w = (int) (getWidth() * scale);
                    int h = (int) (getHeight() * scale);
                    int x = (getWidth() - w) / 2;
                    int y = (getHeight() - h) / 2;
                    
                    // Bo tròn với shadow lớn hơn khi hover
                    int arc = 20;
                    int shadowOffset = isHover ? 6 : 4;
                    java.awt.geom.RoundRectangle2D roundedRect = new java.awt.geom.RoundRectangle2D.Float(
                        x, y, w, h, arc, arc
                    );
                    
                    // Shadow với blur effect
                    g2d.setColor(new Color(0, 0, 0, isHover ? 80 : 50));
                    g2d.fill(new java.awt.geom.RoundRectangle2D.Float(
                        x + shadowOffset, y + shadowOffset, w, h, arc, arc
                    ));
                    
                    // Gradient background
                    GradientPaint gradient = new GradientPaint(
                        x, y, drawColor,
                        x + w, y + h, drawColor.darker()
                    );
                    g2d.setPaint(gradient);
                    g2d.fill(roundedRect);
                    
                    // Border sáng hơn khi hover
                    g2d.setColor(isHover ? drawColor.brighter() : drawColor.darker());
                    g2d.setStroke(new BasicStroke(isHover ? 3 : 2));
                    g2d.draw(roundedRect);
                    
                    // Glow effect khi hover
                    if (isHover) {
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                        g2d.setColor(Color.WHITE);
                        g2d.setStroke(new BasicStroke(1));
                        g2d.draw(roundedRect);
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                    }
                    
                    g2d.dispose();
                    
                    // Text với shadow
                    super.paintComponent(g);
                }
                
                @Override
                public void addNotify() {
                    super.addNotify();
                    // Pulse animation khi enabled
                    if (isEnabled() && pulseTimer == null) {
                        pulseTimer = new Timer(100, e -> {
                            if (isEnabled() && !getModel().isRollover()) {
                                repaint();
                            }
                        });
                        pulseTimer.start();
                    }
                }
            };
            colorButtons[i].setForeground(Color.WHITE);
            colorButtons[i].setFont(new Font("Segoe UI", Font.BOLD, 13));
            colorButtons[i].setPreferredSize(new Dimension(100, 50));
            colorButtons[i].setContentAreaFilled(false);
            colorButtons[i].setBorderPainted(false);
            colorButtons[i].setFocusPainted(false);
            colorButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            colorButtons[i].setEnabled(false);
        }
        
        // Nút thoát trận
        quitButton = UIHelper.createStyledButton(
            "Thoát trận",
            new Color(220, 20, 60),
            new Color(255, 69, 0),
            Color.WHITE,
            140, 40
        );
        
        // Label điểm số với style đẹp
        scoreLabel = new JLabel("Điểm: 0 - 0") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Text shadow
                g2d.setColor(new Color(0, 0, 0, 80));
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x + 1, y + 1);
                
                // Main text
                g2d.setColor(getForeground());
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        scoreLabel.setForeground(new Color(25, 25, 112));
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
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(roundLabel);
        leftPanel.add(scoreLabel);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);
        
        // Panel timer với background
        JPanel timerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                java.awt.geom.RoundRectangle2D roundedRect = new java.awt.geom.RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), 15, 15
                );
                g2d.setColor(new Color(255, 255, 255, 220));
                g2d.fill(roundedRect);
                g2d.dispose();
            }
        };
        timerPanel.setOpaque(false);
        timerPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        timerPanel.add(timerLabel);
        
        rightPanel.add(timerPanel);
        rightPanel.add(quitButton);
        
        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        // Panel hướng dẫn
        JPanel instructionPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                java.awt.geom.RoundRectangle2D roundedRect = new java.awt.geom.RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), 20, 20
                );
                g2d.setColor(new Color(255, 255, 255, 200));
                g2d.fill(roundedRect);
                g2d.dispose();
            }
        };
        instructionPanel.setOpaque(false);
        instructionPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        instructionPanel.add(instructionLabel);
        
        mainPanel.add(instructionPanel, BorderLayout.NORTH);
        
        // Panel hiển thị màu sắc với title
        JPanel displayWrapper = new JPanel(new BorderLayout());
        displayWrapper.setOpaque(false);
        
        JLabel displayTitle = new JLabel("Màu sắc cần nhớ");
        displayTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        displayTitle.setForeground(new Color(25, 25, 112));
        displayTitle.setHorizontalAlignment(SwingConstants.CENTER);
        displayTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        displayWrapper.add(displayTitle, BorderLayout.NORTH);
        displayWrapper.add(colorDisplayPanel, BorderLayout.CENTER);
        
        mainPanel.add(displayWrapper, BorderLayout.CENTER);
        
        // Panel chọn màu sắc
        JLabel selectionTitle = new JLabel("Chọn 3 màu sắc");
        selectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        selectionTitle.setForeground(new Color(25, 25, 112));
        selectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JPanel selectionWrapper = new JPanel(new BorderLayout());
        selectionWrapper.setOpaque(false);
        selectionWrapper.add(selectionTitle, BorderLayout.NORTH);
        selectionWrapper.add(colorSelectionPanel, BorderLayout.CENTER);
        
        for (JButton button : colorButtons) {
            colorSelectionPanel.add(button);
        }
        mainPanel.add(selectionWrapper, BorderLayout.SOUTH);
        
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
     * Reset game state khi bắt đầu game mới
     */
    public void resetGame() {
        currentRound = 0;
        selectedColors.clear();
        targetColors = null;
        
        // Dừng tất cả timer
        if (gameTimer != null) {
            gameTimer.stop();
            gameTimer = null;
        }
        if (pulseTimer != null) {
            pulseTimer.stop();
            pulseTimer = null;
        }
        
        // Reset UI
        roundLabel.setText("Vòng 0/5");
        scoreLabel.setText("Điểm: 0 - 0");
        instructionLabel.setText("Chuẩn bị bắt đầu...");
        
        // Clear color display và selection
        colorDisplayPanel.removeAll();
        colorSelectionPanel.setVisible(false);
        
        // Disable color buttons
        for (JButton button : colorButtons) {
            button.setEnabled(false);
        }
        
        colorDisplayPanel.revalidate();
        colorDisplayPanel.repaint();
    }
    
    /**
     * Bắt đầu vòng chơi mới
     */
    public void startNewRound(String color1, String color2, String color3) {
        // Kiểm tra xem còn trong game không
        if (!clientController.isInGame()) {
            System.out.println("Bỏ qua startNewRound trong GameView vì đã thoát trận");
            return;
        }
        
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
     * Hiển thị màu sắc cần nhớ với animation
     */
    private void showTargetColors() {
        colorDisplayPanel.removeAll();
        
        for (int idx = 0; idx < targetColors.length; idx++) {
            final String colorName = targetColors[idx];
            final int delay = idx * 200; // Stagger animation
            
            // Tìm màu tương ứng
            Color color = Color.GRAY;
            for (int i = 0; i < AVAILABLE_COLORS.length; i++) {
                if (AVAILABLE_COLORS[i].equals(colorName)) {
                    color = COLOR_VALUES[i];
                    break;
                }
            }
            
            final Color finalColor = color;
            
            // Label với animation fade in
            final float[] alphaArray = {0.0f}; // Sử dụng array để có thể modify từ bên ngoài
            
            JLabel colorLabel = new JLabel(colorName) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alphaArray[0]));
                    
                    // Bo tròn với shadow
                    int arc = 20;
                    java.awt.geom.RoundRectangle2D roundedRect = new java.awt.geom.RoundRectangle2D.Float(
                        5, 5, getWidth() - 10, getHeight() - 10, arc, arc
                    );
                    
                    // Shadow
                    g2d.setColor(new Color(0, 0, 0, 80));
                    g2d.fill(new java.awt.geom.RoundRectangle2D.Float(
                        7, 7, getWidth() - 10, getHeight() - 10, arc, arc
                    ));
                    
                    // Background với gradient
                    GradientPaint gradient = new GradientPaint(
                        0, 0, finalColor,
                        getWidth(), getHeight(), finalColor.darker()
                    );
                    g2d.setPaint(gradient);
                    g2d.fill(roundedRect);
                    
                    // Border
                    g2d.setColor(finalColor.brighter());
                    g2d.setStroke(new BasicStroke(3));
                    g2d.draw(roundedRect);
                    
                    g2d.dispose();
                    
                    // Text
                    super.paintComponent(g);
                }
            };
            
            colorLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            colorLabel.setForeground(Color.WHITE);
            colorLabel.setHorizontalAlignment(SwingConstants.CENTER);
            colorLabel.setPreferredSize(new Dimension(140, 80));
            
            // Animation fade in
            Timer fadeTimer = new Timer(50, null);
            fadeTimer.addActionListener(new ActionListener() {
                private long startTime = System.currentTimeMillis() + delay;
                
                @Override
                public void actionPerformed(ActionEvent e) {
                    long elapsed = System.currentTimeMillis() - startTime;
                    if (elapsed < 0) return;
                    
                    float progress = Math.min(elapsed / 500.0f, 1.0f);
                    alphaArray[0] = (float) (Math.sin(progress * Math.PI / 2));
                    
                    if (progress >= 1.0f) {
                        fadeTimer.stop();
                        alphaArray[0] = 1.0f;
                    }
                    colorLabel.repaint();
                }
            });
            fadeTimer.start();
            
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
                timerLabel.repaint(); // Repaint để animation pulse hoạt động
                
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
        
        // Timer để update pulse animation liên tục khi còn 5 giây
        if (pulseTimer != null) {
            pulseTimer.stop();
        }
        pulseTimer = new Timer(50, e -> {
            if (timeRemaining <= 5 && timeRemaining > 0) {
                timerLabel.repaint();
            }
        });
        pulseTimer.start();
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
        // Đóng dialog cũ nếu còn
        if (currentRoundResultDialog != null && currentRoundResultDialog.isShowing()) {
            currentRoundResultDialog.dispose();
        }
        
        // Kiểm tra xem còn trong game không trước khi tạo dialog
        if (!clientController.isInGame()) {
            System.out.println("Bỏ qua hiển thị ROUND_RESULT dialog vì đã thoát trận");
            return;
        }
        
        currentRoundResultDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Kết quả vòng " + roundNumber, true);
        JTextArea textArea = new JTextArea(resultMessage.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        currentRoundResultDialog.getContentPane().add(new JScrollPane(textArea));
        JButton ok = new JButton("OK");
        ok.addActionListener(e -> {
            if (currentRoundResultDialog != null) {
                currentRoundResultDialog.dispose();
            }
        });
        JPanel btn = new JPanel();
        btn.add(ok);
        currentRoundResultDialog.getContentPane().add(btn, BorderLayout.SOUTH);
        currentRoundResultDialog.setSize(420, 260);
        currentRoundResultDialog.setLocationRelativeTo(this);

        // Auto close sau 3 giây nếu người dùng không bấm
        Timer autoClose = new Timer(3000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentRoundResultDialog != null && currentRoundResultDialog.isShowing()) {
                    currentRoundResultDialog.dispose();
                }
            }
        });
        autoClose.setRepeats(false);
        autoClose.start();

        // Hiển thị dialog (modal theo frame chính)
        currentRoundResultDialog.setVisible(true);

        // Gửi ACK sau khi dialog đã đóng (chỉ nếu vẫn còn trong game)
        if (clientController.isInGame()) {
            clientController.sendRoundResultAck(roundNumber);
        }
        
        // Clear reference sau khi dialog đóng
        currentRoundResultDialog = null;
        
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
    
    /**
     * Đóng tất cả dialog đang mở (khi thoát trận)
     */
    public void closeAllDialogs() {
        if (gameOverDialog != null && gameOverDialog.isShowing()) {
            gameOverDialog.dispose();
        }
        if (currentRoundResultDialog != null && currentRoundResultDialog.isShowing()) {
            currentRoundResultDialog.dispose();
        }
    }
}
