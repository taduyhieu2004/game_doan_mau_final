package client.view;

import client.controller.ClientController;
import client.view.util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * View đăng ký với giao diện đẹp và animation
 */
public class RegisterView extends JPanel {
    private ClientController clientController;
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton backButton;
    
    public RegisterView(ClientController clientController) {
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
            new Color(255, 182, 193), // Light Pink
            new Color(255, 105, 180)  // Hot Pink
        );
        
        g2d.dispose();
    }
    
    private void initializeComponents() {
        // Sử dụng styled components với kích thước lớn hơn cho form đăng ký
        usernameField = UIHelper.createLargeStyledTextField(25, 300, 45);
        passwordField = UIHelper.createLargeStyledPasswordField(25, 300, 45);
        confirmPasswordField = UIHelper.createLargeStyledPasswordField(25, 300, 45);
        
        registerButton = UIHelper.createStyledButton(
            "Đăng ký",
            new Color(255, 105, 180),
            new Color(255, 182, 193),
            Color.WHITE,
            180, 45
        );
        
        backButton = UIHelper.createStyledButton(
            "Quay lại",
            new Color(255, 255, 255, 200),
            new Color(255, 255, 255, 255),
            new Color(255, 105, 180),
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
            "Đăng ký tài khoản mới",
            new Font("Segoe UI", Font.BOLD, 32),
            new Color(199, 21, 133)
        );
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 40, 0);
        mainPanel.add(titleLabel, gbc);
        
        // Form đăng ký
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
        formGbc.ipadx = 0;
        formGbc.weightx = 1.0; // Cho phép field mở rộng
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
        formGbc.ipadx = 0;
        formGbc.weightx = 1.0; // Cho phép field mở rộng
        formPanel.add(passwordField, formGbc);
        
        // Xác nhận mật khẩu
        JLabel confirmLabel = new JLabel("Xác nhận mật khẩu:");
        confirmLabel.setFont(labelFont);
        confirmLabel.setForeground(labelColor);
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        formGbc.anchor = GridBagConstraints.EAST;
        formGbc.fill = GridBagConstraints.NONE;
        formGbc.ipadx = 0;
        formGbc.weightx = 0.0; // Reset weightx cho label
        formPanel.add(confirmLabel, formGbc);
        
        formGbc.gridx = 1;
        formGbc.anchor = GridBagConstraints.WEST;
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.ipadx = 0;
        formGbc.weightx = 1.0; // Cho phép field mở rộng
        formPanel.add(confirmPasswordField, formGbc);
        
        // Nút đăng ký
        formGbc.gridx = 0;
        formGbc.gridy = 3;
        formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.CENTER;
        formGbc.fill = GridBagConstraints.NONE;
        formGbc.insets = new Insets(25, 15, 15, 15);
        formGbc.ipadx = 0;
        formGbc.weightx = 0.0; // Reset weightx cho nút
        formPanel.add(registerButton, formGbc);
        
        // Nút quay lại
        formGbc.gridy = 4;
        formGbc.insets = new Insets(10, 15, 15, 15);
        formPanel.add(backButton, formGbc);
        
        // Thêm form vào panel chính
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        mainPanel.add(formPanel, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRegister();
            }
        });
        
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clientController.getViewController().showLoginView();
            }
        });
        
        // Enter để đăng ký
        confirmPasswordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRegister();
            }
        });
    }
    
    private void performRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên đăng nhập!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            usernameField.requestFocus();
            return;
        }
        
        if (username.length() < 3) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập phải có ít nhất 3 ký tự!", 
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
        
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu phải có ít nhất 6 ký tự!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            passwordField.requestFocus();
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            confirmPasswordField.requestFocus();
            return;
        }
        
        // Gửi lệnh đăng ký
        clientController.register(username, password);
        
        // Xóa form
        clearForm();
    }
    
    /**
     * Xóa dữ liệu form
     */
    public void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        usernameField.requestFocus();
    }
}
