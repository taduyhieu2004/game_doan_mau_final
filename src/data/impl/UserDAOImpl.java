package data.impl;

import data.dao.UserDAO;
import shared.model.User;
import shared.model.PlayerStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation của UserDAO
 */
public class UserDAOImpl implements UserDAO {
    private DatabaseConnector dbConnector;
    
    public UserDAOImpl() {
        this.dbConnector = DatabaseConnector.getInstance();
    }
    
    @Override
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (username, password, ranking_score, total_matches, wins) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setInt(3, user.getRankingScore());
            statement.setInt(4, user.getTotalMatches());
            statement.setInt(5, user.getWins());
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi tạo người dùng: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return mapResultSetToUser(resultSet);
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi tìm người dùng theo username: " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return mapResultSetToUser(resultSet);
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi tìm người dùng theo ID: " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET username = ?, password = ?, ranking_score = ?, total_matches = ?, wins = ? WHERE id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setInt(3, user.getRankingScore());
            statement.setInt(4, user.getTotalMatches());
            statement.setInt(5, user.getWins());
            statement.setInt(6, user.getId());
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật người dùng: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean updateRankingScore(int userId, int newScore) {
        String sql = "UPDATE users SET ranking_score = ? WHERE id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, Math.max(0, newScore)); // Đảm bảo điểm không âm
            statement.setInt(2, userId);
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật điểm xếp hạng: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean updateMatchStats(int userId, boolean won) {
        String sql = "UPDATE users SET total_matches = total_matches + 1, wins = wins + ? WHERE id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, won ? 1 : 0);
            statement.setInt(2, userId);
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật thống kê trận đấu: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY username";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                users.add(mapResultSetToUser(resultSet));
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách người dùng: " + e.getMessage());
        }
        
        return users;
    }
    
    @Override
    public List<User> getLeaderboard() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY ranking_score DESC, total_matches DESC, wins DESC";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                users.add(mapResultSetToUser(resultSet));
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi lấy bảng xếp hạng: " + e.getMessage());
        }
        
        return users;
    }
    
    @Override
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra username tồn tại: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, username);
            statement.setString(2, password);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return mapResultSetToUser(resultSet);
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi xác thực đăng nhập: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Chuyển đổi ResultSet thành User object
     */
    private User mapResultSetToUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getInt("id"));
        user.setUsername(resultSet.getString("username"));
        user.setPassword(resultSet.getString("password"));
        user.setRankingScore(resultSet.getInt("ranking_score"));
        user.setTotalMatches(resultSet.getInt("total_matches"));
        user.setWins(resultSet.getInt("wins"));
        user.setStatus(PlayerStatus.OFFLINE); // Mặc định là offline
        return user;
    }
}
