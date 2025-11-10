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
    private String ansPlayer1; // Câu trả lời của player 1 (format: "color1,color2,color3")
    private String ansPlayer2; // Câu trả lời của player 2 (format: "color1,color2,color3")
    private String ansCorrect; // Câu trả lời đúng (format: "color1,color2,color3")
    private Long timeAnsPlayer1; // Thời gian trả lời của player 1 (milliseconds)
    private Long timeAnsPlayer2; // Thời gian trả lời của player 2 (milliseconds)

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

    public String getAnsPlayer1() {
        return ansPlayer1;
    }

    public void setAnsPlayer1(String ansPlayer1) {
        this.ansPlayer1 = ansPlayer1;
    }

    public String getAnsPlayer2() {
        return ansPlayer2;
    }

    public void setAnsPlayer2(String ansPlayer2) {
        this.ansPlayer2 = ansPlayer2;
    }

    public String getAnsCorrect() {
        return ansCorrect;
    }

    public void setAnsCorrect(String ansCorrect) {
        this.ansCorrect = ansCorrect;
    }

    public Long getTimeAnsPlayer1() {
        return timeAnsPlayer1;
    }

    public void setTimeAnsPlayer1(Long timeAnsPlayer1) {
        this.timeAnsPlayer1 = timeAnsPlayer1;
    }

    public Long getTimeAnsPlayer2() {
        return timeAnsPlayer2;
    }

    public void setTimeAnsPlayer2(Long timeAnsPlayer2) {
        this.timeAnsPlayer2 = timeAnsPlayer2;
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
