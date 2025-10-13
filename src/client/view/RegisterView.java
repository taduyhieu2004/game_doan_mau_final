package client.view;

import client.controller.ClientController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * View đăng ký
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
    
    private void initializeComponents() {
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        registerButton = new JButton("Đăng ký");
        backButton = new JButton("Quay lại");
        
        // Thiết lập font và kích thước
        Font font = new Font("Arial", Font.PLAIN, 14);
        usernameField.setFont(font);
        passwordField.setFont(font);
        confirmPasswordField.setFont(font);
        registerButton.setFont(font);
        backButton.setFont(font);
        
        // Thiết lập kích thước nút
        registerButton.setPreferredSize(new Dimension(150, 35));
        backButton.setPreferredSize(new Dimension(150, 35));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        // Panel chính
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Tiêu đề
        JLabel titleLabel = new JLabel("Đăng ký tài khoản mới");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(25, 25, 112));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 30, 0);
        mainPanel.add(titleLabel, gbc);
        
        // Form đăng ký
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 255, 255));
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(25, 25, 112), 2),
            "Thông tin đăng ký",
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
        
        // Xác nhận mật khẩu
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        formGbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Xác nhận mật khẩu:"), formGbc);
        
        formGbc.gridx = 1;
        formGbc.anchor = GridBagConstraints.WEST;
        formPanel.add(confirmPasswordField, formGbc);
        
        // Nút đăng ký
        formGbc.gridx = 0;
        formGbc.gridy = 3;
        formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.CENTER;
        formGbc.insets = new Insets(20, 10, 10, 10);
        formPanel.add(registerButton, formGbc);
        
        // Nút quay lại
        formGbc.gridy = 4;
        formGbc.insets = new Insets(10, 10, 20, 10);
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
