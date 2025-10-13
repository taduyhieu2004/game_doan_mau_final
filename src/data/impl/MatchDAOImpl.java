package data.impl;

import data.dao.MatchDAO;
import shared.model.Match;
import shared.model.MatchStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation của MatchDAO
 */
public class MatchDAOImpl implements MatchDAO {
    private DatabaseConnector dbConnector;
    
    public MatchDAOImpl() {
        this.dbConnector = DatabaseConnector.getInstance();
    }
    
    @Override
    public int createMatch(Match match) {
        String sql = "INSERT INTO matches (player1_id, player2_id, status, start_time) VALUES (?, ?, ?, ?)";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setInt(1, match.getPlayer1Id());
            statement.setInt(2, match.getPlayer2Id());
            statement.setString(3, match.getStatus().getValue());
            statement.setTimestamp(4, match.getStartTime());
            
            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = statement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi tạo trận đấu: " + e.getMessage());
        }
        
        return -1;
    }
    
    @Override
    public Match findById(int id) {
        String sql = "SELECT * FROM matches WHERE id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return mapResultSetToMatch(resultSet);
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi tìm trận đấu theo ID: " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public boolean updateMatch(Match match) {
        String sql = "UPDATE matches SET player1_id = ?, player2_id = ?, player1_final_score = ?, " +
                    "player2_final_score = ?, winner_id = ?, status = ?, start_time = ? WHERE id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, match.getPlayer1Id());
            statement.setInt(2, match.getPlayer2Id());
            statement.setObject(3, match.getPlayer1FinalScore());
            statement.setObject(4, match.getPlayer2FinalScore());
            statement.setObject(5, match.getWinnerId());
            statement.setString(6, match.getStatus().getValue());
            statement.setTimestamp(7, match.getStartTime());
            statement.setInt(8, match.getId());
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật trận đấu: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean updateMatchResult(int matchId, float player1Score, float player2Score, Integer winnerId, String status) {
        String sql = "UPDATE matches SET player1_final_score = ?, player2_final_score = ?, winner_id = ?, status = ? WHERE id = ?";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setFloat(1, player1Score);
            statement.setFloat(2, player2Score);
            statement.setObject(3, winnerId);
            statement.setString(4, status);
            statement.setInt(5, matchId);
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật kết quả trận đấu: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public List<Match> getMatchesByPlayerId(int playerId) {
        List<Match> matches = new ArrayList<>();
        String sql = "SELECT * FROM matches WHERE player1_id = ? OR player2_id = ? ORDER BY start_time DESC";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, playerId);
            statement.setInt(2, playerId);
            ResultSet resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                matches.add(mapResultSetToMatch(resultSet));
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách trận đấu: " + e.getMessage());
        }
        
        return matches;
    }
    
    @Override
    public Match getActiveMatchByPlayerId(int playerId) {
        String sql = "SELECT * FROM matches WHERE (player1_id = ? OR player2_id = ?) AND status = 'IN_PROGRESS'";
        
        try (Connection connection = dbConnector.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setInt(1, playerId);
            statement.setInt(2, playerId);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return mapResultSetToMatch(resultSet);
            }
            
        } catch (SQLException e) {
            System.err.println("Lỗi lấy trận đấu đang diễn ra: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Chuyển đổi ResultSet thành Match object
     */
    private Match mapResultSetToMatch(ResultSet resultSet) throws SQLException {
        Match match = new Match();
        match.setId(resultSet.getInt("id"));
        match.setPlayer1Id(resultSet.getInt("player1_id"));
        match.setPlayer2Id(resultSet.getInt("player2_id"));
        
        Float player1Score = resultSet.getObject("player1_final_score", Float.class);
        Float player2Score = resultSet.getObject("player2_final_score", Float.class);
        Integer winnerId = resultSet.getObject("winner_id", Integer.class);
        
        match.setPlayer1FinalScore(player1Score);
        match.setPlayer2FinalScore(player2Score);
        match.setWinnerId(winnerId);
        
        String statusValue = resultSet.getString("status");
        match.setStatus(MatchStatus.valueOf(statusValue));
        
        match.setStartTime(resultSet.getTimestamp("start_time"));
        
        return match;
    }
}
