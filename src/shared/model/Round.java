package shared.model;

/**
 * Model class đại diện cho một vòng chơi trong trận đấu
 */
public class Round {
    private int id;
    private int matchId;
    private int roundNumber;
    private float player1RoundScore;
    private float player2RoundScore;

    public Round() {}

    public Round(int matchId, int roundNumber, float player1RoundScore, float player2RoundScore) {
        this.matchId = matchId;
        this.roundNumber = roundNumber;
        this.player1RoundScore = player1RoundScore;
        this.player2RoundScore = player2RoundScore;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        this.matchId = matchId;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public float getPlayer1RoundScore() {
        return player1RoundScore;
    }

    public void setPlayer1RoundScore(float player1RoundScore) {
        this.player1RoundScore = player1RoundScore;
    }

    public float getPlayer2RoundScore() {
        return player2RoundScore;
    }

    public void setPlayer2RoundScore(float player2RoundScore) {
        this.player2RoundScore = player2RoundScore;
    }

    @Override
    public String toString() {
        return "Round{" +
                "id=" + id +
                ", matchId=" + matchId +
                ", roundNumber=" + roundNumber +
                ", player1RoundScore=" + player1RoundScore +
                ", player2RoundScore=" + player2RoundScore +
                '}';
    }
}
