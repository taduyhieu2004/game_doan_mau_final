package data.impl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Class quản lý kết nối đến cơ sở dữ liệu MySQL
 */
public class DatabaseConnector {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/game_doan_mau_2";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "hieu112004";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    private static DatabaseConnector instance;
    
    private DatabaseConnector() {
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("Không thể tìm thấy MySQL Driver: " + e.getMessage());
        }
    }
    
    /**
     * Lấy instance duy nhất của DatabaseConnector (Singleton pattern)
     */
    public static synchronized DatabaseConnector getInstance() {
        if (instance == null) {
            instance = new DatabaseConnector();
        }
        return instance;
    }
    
    /**
     * Tạo kết nối mới đến cơ sở dữ liệu
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }
    
    /**
     * Kiểm tra kết nối cơ sở dữ liệu
     */
    public boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            return false;
        }
    }
}
