package client;

import javax.swing.SwingUtilities;

// Lớp khởi động Client
public class ClientApp {
    public static void main(String[] args) {
        // Đảm bảo UI chạy trên luồng Event Dispatch
        SwingUtilities.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}
