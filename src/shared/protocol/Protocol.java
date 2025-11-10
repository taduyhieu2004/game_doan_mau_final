package shared.protocol;

/**
 * Class định nghĩa tất cả các lệnh giao tiếp giữa client và server
 */
public class Protocol {
    
    // Ký tự phân tách giữa các tham số trong lệnh
    public static final String DELIMITER = "::";
    
    // ========== LỆNH ĐĂNG KÝ VÀ ĐĂNG NHẬP ==========
    public static final String REGISTER = "REGISTER";
    public static final String LOGIN = "LOGIN";
    public static final String LOGIN_SUCCESS = "LOGIN_SUCCESS";
    public static final String LOGIN_FAIL = "LOGIN_FAIL";
    public static final String REGISTER_SUCCESS = "REGISTER_SUCCESS";
    public static final String REGISTER_FAIL = "REGISTER_FAIL";
    
    // ========== LỆNH QUẢN LÝ NGƯỜI CHƠI ==========
    public static final String UPDATE_PLAYER_LIST = "UPDATE_PLAYER_LIST";
    public static final String LOGOUT = "LOGOUT";
    
    // ========== LỆNH THÁCH ĐẤU ==========
    public static final String INVITE = "INVITE";
    public static final String INVITATION_RECEIVED = "INVITATION_RECEIVED";
    public static final String ACCEPT_INVITE = "ACCEPT_INVITE";
    public static final String REJECT_INVITE = "REJECT_INVITE";
    public static final String INVITE_ACCEPTED = "INVITE_ACCEPTED";
    public static final String INVITE_REJECTED = "INVITE_REJECTED";
    
    // ========== LỆNH TRẬN ĐẤU ==========
    public static final String GAME_START = "GAME_START";
    public static final String ROUND_COLORS = "ROUND_COLORS";
    public static final String SUBMIT_ANSWER = "SUBMIT_ANSWER";
    public static final String ROUND_RESULT = "ROUND_RESULT";
    public static final String ROUND_RESULT_ACK = "ROUND_RESULT_ACK";
    public static final String GAME_OVER = "GAME_OVER";
    
    // ========== LỆNH THOÁT TRẬN ==========
    public static final String QUIT_MATCH = "QUIT_MATCH";
    public static final String MATCH_ABORTED = "MATCH_ABORTED";
    
    // ========== LỆNH TÁI ĐẤU ==========
    public static final String REMATCH = "REMATCH";
    public static final String LEAVE_REMATCH = "LEAVE_REMATCH";
    public static final String REMATCH_ACCEPTED = "REMATCH_ACCEPTED";
    public static final String REMATCH_REJECTED = "REMATCH_REJECTED";
    public static final String REMATCH_REQUEST = "REMATCH_REQUEST";
    public static final String REMATCH_RESPONSE = "REMATCH_RESPONSE";
    
    // ========== LỆNH BẢNG XẾP HẠNG ==========
    public static final String GET_LEADERBOARD = "GET_LEADERBOARD";
    public static final String LEADERBOARD_DATA = "LEADERBOARD_DATA";
    
    // ========== LỆNH LỊCH SỬ TRẬN ĐẤU ==========
    public static final String GET_MATCH_HISTORY = "GET_MATCH_HISTORY";
    public static final String MATCH_HISTORY_DATA = "MATCH_HISTORY_DATA";
    
    // ========== LỆNH LỖI ==========
    public static final String ERROR = "ERROR";
    public static final String INVALID_COMMAND = "INVALID_COMMAND";
    
    /**
     * Tạo lệnh đăng ký
     */
    public static String createRegisterCommand(String username, String password) {
        return REGISTER + DELIMITER + username + DELIMITER + password;
    }
    
    /**
     * Tạo lệnh đăng nhập
     */
    public static String createLoginCommand(String username, String password) {
        return LOGIN + DELIMITER + username + DELIMITER + password;
    }
    
    /**
     * Tạo lệnh thách đấu
     */
    public static String createInviteCommand(String targetUsername) {
        return INVITE + DELIMITER + targetUsername;
    }
    
    /**
     * Tạo lệnh nhận lời mời thách đấu
     */
    public static String createInvitationReceivedCommand(String challengerUsername) {
        return INVITATION_RECEIVED + DELIMITER + challengerUsername;
    }
    
    /**
     * Tạo lệnh chấp nhận lời mời
     */
    public static String createAcceptInviteCommand(String challengerUsername) {
        return ACCEPT_INVITE + DELIMITER + challengerUsername;
    }
    
    /**
     * Tạo lệnh từ chối lời mời
     */
    public static String createRejectInviteCommand(String challengerUsername) {
        return REJECT_INVITE + DELIMITER + challengerUsername;
    }
    
    /**
     * Tạo lệnh bắt đầu trận đấu
     */
    public static String createGameStartCommand(String player1Username, String player2Username) {
        return GAME_START + DELIMITER + player1Username + DELIMITER + player2Username;
    }
    
    /**
     * Tạo lệnh gửi màu sắc cho vòng chơi
     */
    public static String createRoundColorsCommand(String color1, String color2, String color3) {
        return ROUND_COLORS + DELIMITER + color1 + DELIMITER + color2 + DELIMITER + color3;
    }
    
    /**
     * Tạo lệnh gửi kết quả vòng chơi
     */
    public static String createSubmitAnswerCommand(String color1, String color2, String color3, long timeTaken) {
        return SUBMIT_ANSWER + DELIMITER + color1 + DELIMITER + color2 + DELIMITER + color3 + DELIMITER + timeTaken;
    }
    
    /**
     * Tạo lệnh kết quả vòng chơi
     */
    public static String createRoundResultCommand(int roundNumber, float player1Score, float player2Score, 
                                                 String player1Colors, String player2Colors, 
                                                 long player1Time, long player2Time) {
        return ROUND_RESULT + DELIMITER + roundNumber + DELIMITER + player1Score + DELIMITER + player2Score +
               DELIMITER + player1Colors + DELIMITER + player2Colors + DELIMITER + player1Time + DELIMITER + player2Time;
    }

    /**
     * Tạo lệnh ACK kết quả vòng chơi
     */
    public static String createRoundResultAckCommand(int roundNumber) {
        return ROUND_RESULT_ACK + DELIMITER + roundNumber;
    }
    
    /**
     * Tạo lệnh kết thúc trận đấu
     */
    public static String createGameOverCommand(float player1FinalScore, float player2FinalScore, 
                                              String winner, String result) {
        return GAME_OVER + DELIMITER + player1FinalScore + DELIMITER + player2FinalScore + 
               DELIMITER + winner + DELIMITER + result;
    }
    
    /**
     * Tạo lệnh trận đấu bị hủy
     */
    public static String createMatchAbortedCommand(String quitterUsername) {
        return MATCH_ABORTED + DELIMITER + quitterUsername;
    }
    
    /**
     * Tạo lệnh cập nhật danh sách người chơi
     */
    public static String createUpdatePlayerListCommand(String playerListData) {
        return UPDATE_PLAYER_LIST + DELIMITER + playerListData;
    }
    
    /**
     * Tạo lệnh dữ liệu bảng xếp hạng
     */
    public static String createLeaderboardDataCommand(String leaderboardData) {
        return LEADERBOARD_DATA + DELIMITER + leaderboardData;
    }
    
    /**
     * Tạo lệnh yêu cầu tái đấu
     */
    public static String createRematchRequestCommand(String requesterUsername) {
        return REMATCH_REQUEST + DELIMITER + requesterUsername;
    }
    
    /**
     * Tạo lệnh phản hồi tái đấu
     */
    public static String createRematchResponseCommand(String responderUsername, boolean accepted) {
        return REMATCH_RESPONSE + DELIMITER + responderUsername + DELIMITER + accepted;
    }
    
    /**
     * Tạo lệnh dữ liệu lịch sử trận đấu
     */
    public static String createMatchHistoryDataCommand(String historyData) {
        return MATCH_HISTORY_DATA + DELIMITER + historyData;
    }
    
    /**
     * Tạo lệnh lỗi
     */
    public static String createErrorCommand(String errorMessage) {
        return ERROR + DELIMITER + errorMessage;
    }
    
    /**
     * Phân tích lệnh và trả về mảng các tham số
     */
    public static String[] parseCommand(String command) {
        return command.split(DELIMITER);
    }
    
    /**
     * Kiểm tra xem lệnh có phải là lệnh thành công không
     */
    public static boolean isSuccessCommand(String command) {
        return command.startsWith(LOGIN_SUCCESS) || 
               command.startsWith(REGISTER_SUCCESS) ||
               command.startsWith(INVITE_ACCEPTED) ||
               command.startsWith(REMATCH_ACCEPTED);
    }
    
    /**
     * Kiểm tra xem lệnh có phải là lệnh thất bại không
     */
    public static boolean isFailCommand(String command) {
        return command.startsWith(LOGIN_FAIL) || 
               command.startsWith(REGISTER_FAIL) ||
               command.startsWith(INVITE_REJECTED) ||
               command.startsWith(REMATCH_REJECTED) ||
               command.startsWith(ERROR);
    }
}
