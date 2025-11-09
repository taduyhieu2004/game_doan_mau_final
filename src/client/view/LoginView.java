package client.view;

import client.controller.ClientController;
import client.view.util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * View đăng nhập với giao diện đẹp và animation
 */
public class LoginView extends JPanel {
    private ClientController clientController;
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    
    public LoginView(ClientController clientController) {
        this.clientController = clientController;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Gradient background đẹp
        UIHelper.paintGradientBackground(g2d, this,
            new Color(135, 206, 250), // Light Sky Blue
            new Color(70, 130, 180)   // Steel Blue
        );
        
        g2d.dispose();
    }
    
    private void initializeComponents() {
        // Sử dụng styled components
        usernameField = UIHelper.createStyledTextField(20);
        passwordField = UIHelper.createStyledPasswordField(20);
        
        loginButton = UIHelper.createStyledButton(
            "Đăng nhập",
            new Color(70, 130, 180),
            new Color(100, 149, 237),
            Color.WHITE,
            180, 45
        );
        
        registerButton = UIHelper.createStyledButton(
            "Đến trang Đăng ký",
            new Color(255, 255, 255, 200),
            new Color(255, 255, 255, 255),
            new Color(70, 130, 180),
            180, 45
        );
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setOpaque(false);
        
        // Panel chính với glassmorphism
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                UIHelper.paintRoundedGradient(g2d, 0, 0, getWidth(), getHeight(), 30,
                    new Color(255, 255, 255, 220),
                    new Color(255, 255, 255, 180)
                );
                g2d.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Tiêu đề với shadow effect
        JLabel titleLabel = UIHelper.createStyledLabel(
            "Game Đoán Màu Online",
            new Font("Segoe UI", Font.BOLD, 32),
            new Color(25, 25, 112)
        );
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 40, 0);
        mainPanel.add(titleLabel, gbc);
        
        // Form đăng nhập
        JPanel formPanel = new JPanel(new GridBagLayout()) {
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
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(15, 15, 15, 15);
        
        // Label với style đẹp
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Color labelColor = new Color(70, 70, 70);
        
        // Tên đăng nhập
        JLabel usernameLabel = new JLabel("Tên đăng nhập:");
        usernameLabel.setFont(labelFont);
        usernameLabel.setForeground(labelColor);
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formGbc.anchor = GridBagConstraints.EAST;
        formPanel.add(usernameLabel, formGbc);
        
        formGbc.gridx = 1;
        formGbc.anchor = GridBagConstraints.WEST;
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.ipadx = 10;
        formPanel.add(usernameField, formGbc);
        
        // Mật khẩu
        JLabel passwordLabel = new JLabel("Mật khẩu:");
        passwordLabel.setFont(labelFont);
        passwordLabel.setForeground(labelColor);
        formGbc.gridx = 0;
        formGbc.gridy = 1;
        formGbc.anchor = GridBagConstraints.EAST;
        formGbc.fill = GridBagConstraints.NONE;
        formGbc.ipadx = 0;
        formPanel.add(passwordLabel, formGbc);
        
        formGbc.gridx = 1;
        formGbc.anchor = GridBagConstraints.WEST;
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.ipadx = 10;
        formPanel.add(passwordField, formGbc);
        
        // Nút đăng nhập
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.CENTER;
        formGbc.fill = GridBagConstraints.NONE;
        formGbc.insets = new Insets(25, 15, 15, 15);
        formGbc.ipadx = 0;
        formPanel.add(loginButton, formGbc);
        
        // Nút đăng ký
        formGbc.gridy = 3;
        formGbc.insets = new Insets(10, 15, 15, 15);
        formPanel.add(registerButton, formGbc);
        
        // Thêm form vào panel chính
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        mainPanel.add(formPanel, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clientController.getViewController().showRegisterView();
            }
        });
        
        // Enter để đăng nhập
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên đăng nhập!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            usernameField.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            passwordField.requestFocus();
            return;
        }
        
        // Gửi lệnh đăng nhập
        clientController.login(username, password);
        
        // Xóa mật khẩu
        passwordField.setText("");
    }
    
    /**
     * Xóa dữ liệu form
     */
    public void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocus();
    }
}
