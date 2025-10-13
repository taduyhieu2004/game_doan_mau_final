package shared.model;

/**
 * Model class đại diện cho người chơi trong hệ thống
 */
public class User {
    private int id;
    private String username;
    private String password;
    private int rankingScore;
    private int totalMatches;
    private int wins;
    private PlayerStatus status;

    public User() {
        this.status = PlayerStatus.OFFLINE;
    }

    public User(String username, String password) {
        this();
        this.username = username;
        this.password = password;
        this.rankingScore = 0;
        this.totalMatches = 0;
        this.wins = 0;
    }

    public User(int id, String username, String password, int rankingScore, int totalMatches, int wins) {
        this(username, password);
        this.id = id;
        this.rankingScore = rankingScore;
        this.totalMatches = totalMatches;
        this.wins = wins;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getRankingScore() {
        return rankingScore;
    }

    public void setRankingScore(int rankingScore) {
        this.rankingScore = rankingScore;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public PlayerStatus getStatus() {
        return status;
    }

    public void setStatus(PlayerStatus status) {
        this.status = status;
    }

    /**
     * Tính tỷ lệ thắng
     */
    public double getWinRate() {
        if (totalMatches == 0) return 0.0;
        return (double) wins / totalMatches * 100;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", rankingScore=" + rankingScore +
                ", totalMatches=" + totalMatches +
                ", wins=" + wins +
                ", status=" + status +
                '}';
    }
}
