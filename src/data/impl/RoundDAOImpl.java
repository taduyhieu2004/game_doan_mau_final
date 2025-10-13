package data.impl;

import data.dao.RoundDAO;
import shared.model.Round;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation của RoundDAO
 */
public class RoundDAOImpl implements RoundDAO {
    private DatabaseConnector dbConnector;
    
    public RoundDAOImpl() {
        this.dbConnector = DatabaseConnector.getInstance();
    }
    
    @Override
    public boolean createRound(Round round) {
        String sql = "INSERT INTO rounds (match_id, round_number, player1_round_score, player2_round_score) VALUES (?, ?, ?, ?)";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, round.getMatchId());
            statement.setInt(2, round.getRoundNumber());
            statement.setFloat(3, round.getPlayer1RoundScore());
            statement.setFloat(4, round.getPlayer2RoundScore());
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi tạo vòng chơi: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public List<Round> getRoundsByMatchId(int matchId) {
        List<Round> rounds = new ArrayList<>();
        String sql = "SELECT * FROM rounds WHERE match_id = ? ORDER BY round_number";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, matchId);
            ResultSet resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                rounds.add(mapResultSetToRound(resultSet));
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách vòng chơi: " + e.getMessage());
        }
        
        return rounds;
    }
    
    @Override
    public Round getRoundByMatchIdAndNumber(int matchId, int roundNumber) {
        String sql = "SELECT * FROM rounds WHERE match_id = ? AND round_number = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, matchId);
            statement.setInt(2, roundNumber);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return mapResultSetToRound(resultSet);
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi lấy vòng chơi: " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public boolean updateRound(Round round) {
        String sql = "UPDATE rounds SET match_id = ?, round_number = ?, player1_round_score = ?, player2_round_score = ? WHERE id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, round.getMatchId());
            statement.setInt(2, round.getRoundNumber());
            statement.setFloat(3, round.getPlayer1RoundScore());
            statement.setFloat(4, round.getPlayer2RoundScore());
            statement.setInt(5, round.getId());
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật vòng chơi: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean deleteRoundsByMatchId(int matchId) {
        String sql = "DELETE FROM rounds WHERE match_id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, matchId);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected >= 0; // Có thể không có vòng nào để xóa
            
        } catch (SQLException e) {
            System.err.println("Lỗi xóa vòng chơi: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Chuyển đổi ResultSet thành Round object
     */
    private Round mapResultSetToRound(ResultSet resultSet) throws SQLException {
        Round round = new Round();
        round.setId(resultSet.getInt("id"));
        round.setMatchId(resultSet.getInt("match_id"));
        round.setRoundNumber(resultSet.getInt("round_number"));
        round.setPlayer1RoundScore(resultSet.getFloat("player1_round_score"));
        round.setPlayer2RoundScore(resultSet.getFloat("player2_round_score"));
        return round;
    }
}
