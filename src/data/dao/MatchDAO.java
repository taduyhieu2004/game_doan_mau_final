package data.dao;

import shared.model.Match;
import java.util.List;

/**
 * Interface định nghĩa các thao tác với bảng matches
 */
public interface MatchDAO {
    
    /**
     * Tạo trận đấu mới
     */
    int createMatch(Match match);
    
    /**
     * Tìm trận đấu theo ID
     */
    Match findById(int id);
    
    /**
     * Cập nhật trận đấu
     */
    boolean updateMatch(Match match);
    
    /**
     * Cập nhật kết quả trận đấu
     */
    boolean updateMatchResult(int matchId, float player1Score, float player2Score, Integer winnerId, String status);
    
    /**
     * Lấy danh sách trận đấu của một người chơi
     */
    List<Match> getMatchesByPlayerId(int playerId);
    
    /**
     * Lấy trận đấu đang diễn ra của một người chơi
     */
    Match getActiveMatchByPlayerId(int playerId);
}
