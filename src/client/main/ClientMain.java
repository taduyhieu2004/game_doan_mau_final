package client.main;

import client.controller.ClientController;

import javax.swing.*;;

/**
 * Main class để khởi động client
 */
public class ClientMain {
    public static void main(String[] args) {
        // Thiết lập look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Không thể thiết lập look and feel: " + e.getMessage());
        }
        
        // Khởi động client
        SwingUtilities.invokeLater(() -> {
            ClientController clientController = new ClientController();
            clientController.start();
        });
    }
}
