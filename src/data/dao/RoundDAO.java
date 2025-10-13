package data.dao;

import shared.model.Round;
import java.util.List;

/**
 * Interface định nghĩa các thao tác với bảng rounds
 */
public interface RoundDAO {
    
    /**
     * Tạo vòng chơi mới
     */
    boolean createRound(Round round);
    
    /**
     * Lấy tất cả vòng chơi của một trận đấu
     */
    List<Round> getRoundsByMatchId(int matchId);
    
    /**
     * Lấy vòng chơi theo số thứ tự trong trận đấu
     */
    Round getRoundByMatchIdAndNumber(int matchId, int roundNumber);
    
    /**
     * Cập nhật vòng chơi
     */
    boolean updateRound(Round round);
    
    /**
     * Xóa tất cả vòng chơi của một trận đấu
     */
    boolean deleteRoundsByMatchId(int matchId);
}
