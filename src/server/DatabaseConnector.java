package server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {

    private static String databaseName;

    /**
     * Hàm init này được gọi bởi Server.java lúc khởi động
     * (ĐÃ SỬA LỖI: Thêm hàm init)
     */
    public static void init(String dbName) {
        databaseName = dbName;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL JDBC Driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("FATAL ERROR: MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    /**
     * Hàm này được gọi bởi AuthService và ProductService
     */
    public static Connection getConnection() throws SQLException {
        if (databaseName == null || databaseName.isEmpty()) {
            throw new SQLException("DatabaseConnector not initialized. Call init(dbName) first.");
        }

        // ⚠️ Đảm bảo mật khẩu của bạn là chính xác
        String url = "jdbc:mysql://localhost:3308/" + databaseName;
        String user = "root";
        String password = "050655"; // ⚠️ THAY MẬT KHẨU CỦA BẠN VÀO ĐÂY

        return DriverManager.getConnection(url, user, password);
    }
}