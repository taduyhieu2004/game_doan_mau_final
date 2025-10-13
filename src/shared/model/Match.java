package shared.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class đại diện cho một trận đấu
 */
public class Match {
    private int id;
    private int player1Id;
    private int player2Id;
    private Float player1FinalScore;
    private Float player2FinalScore;
    private Integer winnerId;
    private MatchStatus status;
    private Timestamp startTime;
    private List<Round> rounds;

    public Match() {
        this.rounds = new ArrayList<>();
        this.status = MatchStatus.IN_PROGRESS;
    }

    public Match(int player1Id, int player2Id) {
        this();
        this.player1Id = player1Id;
        this.player2Id = player2Id;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPlayer1Id() {
        return player1Id;
    }

    public void setPlayer1Id(int player1Id) {
        this.player1Id = player1Id;
    }

    public int getPlayer2Id() {
        return player2Id;
    }

    public void setPlayer2Id(int player2Id) {
        this.player2Id = player2Id;
    }

    public Float getPlayer1FinalScore() {
        return player1FinalScore;
    }

    public void setPlayer1FinalScore(Float player1FinalScore) {
        this.player1FinalScore = player1FinalScore;
    }

    public Float getPlayer2FinalScore() {
        return player2FinalScore;
    }

    public void setPlayer2FinalScore(Float player2FinalScore) {
        this.player2FinalScore = player2FinalScore;
    }

    public Integer getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(Integer winnerId) {
        this.winnerId = winnerId;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }

    public Timestamp getStartTime() {
        return startTime;
    }

    public void setStartTime(Timestamp startTime) {
        this.startTime = startTime;
    }

    public List<Round> getRounds() {
        return rounds;
    }

    public void setRounds(List<Round> rounds) {
        this.rounds = rounds;
    }

    public void addRound(Round round) {
        this.rounds.add(round);
    }

    /**
     * Tính tổng điểm của một người chơi
     */
    public float calculatePlayerScore(int playerId) {
        float totalScore = 0;
        for (Round round : rounds) {
            if (playerId == player1Id) {
                totalScore += round.getPlayer1RoundScore();
            } else if (playerId == player2Id) {
                totalScore += round.getPlayer2RoundScore();
            }
        }
        return totalScore;
    }

    @Override
    public String toString() {
        return "Match{" +
                "id=" + id +
                ", player1Id=" + player1Id +
                ", player2Id=" + player2Id +
                ", player1FinalScore=" + player1FinalScore +
                ", player2FinalScore=" + player2FinalScore +
                ", winnerId=" + winnerId +
                ", status=" + status +
                ", startTime=" + startTime +
                '}';
    }
}
