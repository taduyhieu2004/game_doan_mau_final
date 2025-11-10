package client.network;

import client.controller.ClientController;
import shared.protocol.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Client network handler để giao tiếp với server
 */
public class Client {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12345;
    
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private ClientController controller;
    private boolean isConnected;
    private Thread messageThread;
    
    public Client(ClientController controller) {
        this.controller = controller;
        this.isConnected = false;
    }
    
    /**
     * Kết nối đến server
     */
    public boolean connect() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
            isConnected = true;
            
            // Bắt đầu thread đọc tin nhắn từ server
            messageThread = new Thread(this::readMessages);
            messageThread.setDaemon(true);
            messageThread.start();
            
            System.out.println("Đã kết nối đến server");
            return true;
            
        } catch (IOException e) {
            System.err.println("Lỗi kết nối đến server: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Đọc tin nhắn từ server
     */
    private void readMessages() {
        try {
            String message;
            while (isConnected && (message = reader.readLine()) != null) {
                System.out.println("Nhận tin nhắn từ server: " + message);
                controller.handleServerMessage(message);
            }
        } catch (IOException e) {
            if (isConnected) {
                System.err.println("Lỗi đọc tin nhắn từ server: " + e.getMessage());
                controller.handleConnectionLost();
            }
        }
    }
    
    /**
     * Gửi tin nhắn đến server
     */
    public void sendMessage(String message) {
        if (isConnected && writer != null) {
            writer.println(message);
            System.out.println("Gửi tin nhắn đến server: " + message);
        } else {
            System.err.println("Không thể gửi tin nhắn: không kết nối đến server");
        }
    }
    
    /**
     * Gửi lệnh đăng ký
     */
    public void sendRegister(String username, String password) {
        sendMessage(Protocol.createRegisterCommand(username, password));
    }
    
    /**
     * Gửi lệnh đăng nhập
     */
    public void sendLogin(String username, String password) {
        sendMessage(Protocol.createLoginCommand(username, password));
    }
    
    /**
     * Gửi lệnh đăng xuất
     */
    public void sendLogout() {
        sendMessage(Protocol.LOGOUT);
    }
    
    /**
     * Gửi lệnh thách đấu
     */
    public void sendInvite(String targetUsername) {
        sendMessage(Protocol.createInviteCommand(targetUsername));
    }
    
    /**
     * Gửi lệnh chấp nhận lời mời
     */
    public void sendAcceptInvite(String challengerUsername) {
        sendMessage(Protocol.createAcceptInviteCommand(challengerUsername));
    }
    
    /**
     * Gửi lệnh từ chối lời mời
     */
    public void sendRejectInvite(String challengerUsername) {
        sendMessage(Protocol.createRejectInviteCommand(challengerUsername));
    }
    
    /**
     * Gửi kết quả vòng chơi
     */
    public void sendSubmitAnswer(String color1, String color2, String color3, long timeTaken) {
        sendMessage(Protocol.createSubmitAnswerCommand(color1, color2, color3, timeTaken));
    }

    /**
     * Gửi ACK kết quả vòng
     */
    public void sendRoundResultAck(int roundNumber) {
        sendMessage(Protocol.createRoundResultAckCommand(roundNumber));
    }
    
    /**
     * Gửi lệnh thoát trận
     */
    public void sendQuitMatch() {
        sendMessage(Protocol.QUIT_MATCH);
    }
    
    /**
     * Gửi lệnh tái đấu
     */
    public void sendRematch() {
        sendMessage(Protocol.REMATCH);
    }
    
    /**
     * Gửi lệnh từ chối tái đấu
     */
    public void sendLeaveRematch() {
        sendMessage(Protocol.LEAVE_REMATCH);
    }
    
    /**
     * Gửi lệnh lấy bảng xếp hạng
     */
    public void sendGetLeaderboard() {
        sendMessage(Protocol.GET_LEADERBOARD);
    }
    
    /**
     * Gửi lệnh lấy lịch sử trận đấu
     */
    public void sendGetMatchHistory() {
        sendMessage(Protocol.GET_MATCH_HISTORY);
    }
    
    /**
     * Ngắt kết nối
     * @param sendQuitMatch nếu true, gửi QUIT_MATCH trước khi đóng (nếu đang trong game)
     */
    public void disconnect(boolean sendQuitMatch) {
        try {
            // Nếu cần gửi QUIT_MATCH và vẫn còn kết nối
            if (sendQuitMatch && isConnected && writer != null) {
                try {
                    sendMessage(Protocol.QUIT_MATCH);
                    // Đợi một chút để đảm bảo lệnh được gửi
                    Thread.sleep(100);
                } catch (Exception e) {
                    System.err.println("Lỗi gửi QUIT_MATCH: " + e.getMessage());
                }
            }
            
            // Đánh dấu đã ngắt kết nối
            isConnected = false;
            
            if (messageThread != null) {
                messageThread.interrupt();
            }
            
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null) socket.close();
            
            System.out.println("Đã ngắt kết nối khỏi server");
            
        } catch (IOException e) {
            System.err.println("Lỗi ngắt kết nối: " + e.getMessage());
        }
    }
    
    /**
     * Ngắt kết nối (không gửi QUIT_MATCH)
     */
    public void disconnect() {
        disconnect(false);
    }
    
    /**
     * Kiểm tra trạng thái kết nối
     */
    public boolean isConnected() {
        return isConnected;
    }
}
