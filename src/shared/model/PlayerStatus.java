package shared.model;

/**
 * Enum định nghĩa các trạng thái của người chơi
 */
public enum PlayerStatus {
    ONLINE("Online"),
    OFFLINE("Offline"),
    PLAYING("Đang chơi");

    private final String displayName;

    PlayerStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
