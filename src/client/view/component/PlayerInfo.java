package client.view.component;

import shared.model.PlayerStatus;

/**
 * Class chứa thông tin người chơi để hiển thị trong danh sách
 */
public class PlayerInfo {
    private String username;
    private int rankingScore;
    private PlayerStatus status;
    
    public PlayerInfo(String username, int rankingScore, PlayerStatus status) {
        this.username = username;
        this.rankingScore = rankingScore;
        this.status = status;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public int getRankingScore() {
        return rankingScore;
    }
    
    public void setRankingScore(int rankingScore) {
        this.rankingScore = rankingScore;
    }
    
    public PlayerStatus getStatus() {
        return status;
    }
    
    public void setStatus(PlayerStatus status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return username + " (" + rankingScore + " điểm) - " + status.getDisplayName();
    }
}
