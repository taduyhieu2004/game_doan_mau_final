package shared.model;

/**
 * Enum định nghĩa các trạng thái của trận đấu
 */
public enum MatchStatus {
    IN_PROGRESS("IN_PROGRESS"),
    COMPLETED("COMPLETED"),
    ABORTED("ABORTED");

    private final String value;

    MatchStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}
