package client.view;

import client.controller.ClientController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * View đăng nhập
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
    
    private void initializeComponents() {
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Đăng nhập");
        registerButton = new JButton("Đến trang Đăng ký");
        
        // Thiết lập font và kích thước
        Font font = new Font("Arial", Font.PLAIN, 14);
        usernameField.setFont(font);
        passwordField.setFont(font);
        loginButton.setFont(font);
        registerButton.setFont(font);
        
        // Thiết lập kích thước nút
        loginButton.setPreferredSize(new Dimension(150, 35));
        registerButton.setPreferredSize(new Dimension(150, 35));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        // Panel chính
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Tiêu đề
        JLabel titleLabel = new JLabel("Game Đoán Màu Online");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(25, 25, 112));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 30, 0);
        mainPanel.add(titleLabel, gbc);
        
        // Form đăng nhập
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 255, 255));
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(25, 25, 112), 2),
            "Đăng nhập",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16),
            new Color(25, 25, 112)
        ));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(10, 10, 10, 10);
        
        // Tên đăng nhập
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formGbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Tên đăng nhập:"), formGbc);
        
        formGbc.gridx = 1;
        formGbc.anchor = GridBagConstraints.WEST;
        formPanel.add(usernameField, formGbc);
        
        // Mật khẩu
        formGbc.gridx = 0;
        formGbc.gridy = 1;
        formGbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Mật khẩu:"), formGbc);
        
        formGbc.gridx = 1;
        formGbc.anchor = GridBagConstraints.WEST;
        formPanel.add(passwordField, formGbc);
        
        // Nút đăng nhập
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.CENTER;
        formGbc.insets = new Insets(20, 10, 10, 10);
        formPanel.add(loginButton, formGbc);
        
        // Nút đăng ký
        formGbc.gridy = 3;
        formGbc.insets = new Insets(10, 10, 20, 10);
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
