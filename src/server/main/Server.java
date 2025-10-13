package server.main;

import server.network.ClientHandler;
import data.impl.DatabaseConnector;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Server chính của game Đoán Màu Online
 */
public class Server {
    private static final int PORT = 12345;
    private static final int MAX_CLIENTS = 100;
    
    private ServerSocket serverSocket;
    private ExecutorService clientThreadPool;
    private List<ClientHandler> connectedClients;
    private boolean isRunning;
    
    public Server() {
        this.clientThreadPool = Executors.newFixedThreadPool(MAX_CLIENTS);
        this.connectedClients = new ArrayList<>();
        this.isRunning = false;
    }
    
    /**
     * Khởi động server
     */
    public void start() {
        try {
            // Kiểm tra kết nối cơ sở dữ liệu
            if (!DatabaseConnector.getInstance().testConnection()) {
                System.err.println("Không thể kết nối đến cơ sở dữ liệu. Vui lòng kiểm tra cấu hình MySQL.");
                return;
            }
            
            serverSocket = new ServerSocket(PORT);
            isRunning = true;
            
            System.out.println("Server đã khởi động thành công trên port " + PORT);
            System.out.println("Đang chờ kết nối từ client...");
            
            while (isRunning) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("Client mới kết nối: " + clientSocket.getInetAddress());
                    
                    ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                    connectedClients.add(clientHandler);
                    System.out.println("Đã thêm client vào danh sách, tổng số: " + connectedClients.size());
                    clientThreadPool.execute(clientHandler);
                    
                } catch (IOException e) {
                    if (isRunning) {
                        System.err.println("Lỗi chấp nhận kết nối client: " + e.getMessage());
                    }
                }
            }
            
        } catch (IOException e) {
            System.err.println("Lỗi khởi động server: " + e.getMessage());
        }
    }
    
    /**
     * Dừng server
     */
    public void stop() {
        isRunning = false;
        
        // Đóng tất cả kết nối client
        for (ClientHandler client : connectedClients) {
            client.disconnect();
        }
        connectedClients.clear();
        
        // Đóng thread pool
        clientThreadPool.shutdown();
        
        // Đóng server socket
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                System.err.println("Lỗi đóng server socket: " + e.getMessage());
            }
        }
        
        System.out.println("Server đã dừng.");
    }
    
    /**
     * Thêm client handler mới
     */
    public synchronized void addClient(ClientHandler clientHandler) {
        connectedClients.add(clientHandler);
    }
    
    /**
     * Xóa client handler
     */
    public synchronized void removeClient(ClientHandler clientHandler) {
        connectedClients.remove(clientHandler);
    }
    
    /**
     * Lấy danh sách tất cả client đang kết nối
     */
    public synchronized List<ClientHandler> getConnectedClients() {
        return new ArrayList<>(connectedClients);
    }
    
    /**
     * Tìm client handler theo username
     */
    public synchronized ClientHandler findClientByUsername(String username) {
        for (ClientHandler client : connectedClients) {
            if (client.getCurrentUser() != null && 
                client.getCurrentUser().getUsername().equals(username)) {
                return client;
            }
        }
        return null;
    }
    
    /**
     * Broadcast tin nhắn đến tất cả client
     */
    public synchronized void broadcastToAll(String message) {
        for (ClientHandler client : connectedClients) {
            if (client.isLoggedIn()) {
                client.sendMessage(message);
            }
        }
    }
    
    /**
     * Broadcast tin nhắn đến tất cả client trừ một client cụ thể
     */
    public synchronized void broadcastToAllExcept(String message, ClientHandler excludeClient) {
        for (ClientHandler client : connectedClients) {
            if (client.isLoggedIn() && client != excludeClient) {
                client.sendMessage(message);
            }
        }
    }
    
    /**
     * Kiểm tra server có đang chạy không
     */
    public boolean isRunning() {
        return isRunning;
    }
    
    /**
     * Main method để khởi động server
     */
    public static void main(String[] args) {
        Server server = new Server();
        
        // Thêm shutdown hook để đảm bảo server được đóng đúng cách
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nĐang dừng server...");
            server.stop();
        }));
        
        server.start();
    }
}
