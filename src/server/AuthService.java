package server;

import common.IAuthService;
import common.IProductService;
import common.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AuthService extends UnicastRemoteObject implements IAuthService {

    private final Set<String> activeSessions = new HashSet<>();
    private final Set<String> loggedInUsers = new HashSet<>();

    private IProductService productService;
    private IAuthService remoteAuthServer;

    // (ĐÃ SỬA LỖI: Thêm hàm)
    public void setRemoteServer(IAuthService remoteServer) {
        this.remoteAuthServer = remoteServer;
        System.out.println("AuthService: Đã nhận được remote Auth server.");
    }

    public AuthService() throws RemoteException {
        super();
    }

    // (ĐÃ SỬA LỖI: Thêm hàm)
    public void setProductService(IProductService productService) {
        this.productService = productService;
    }

    @Override
    public boolean register(String username, String password) throws RemoteException {
        if (isUserLoggedInOnRemote(username)) {
            System.err.println("Register failed: User is logged in elsewhere.");
            return false;
        }

        // (ĐÃ SỬA LỖI: Thêm try-catch cho SQLException)
        try (Connection conn = DatabaseConnector.getConnection()) {
            if (!syncRegisterUser(username, password, conn)) {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        if (remoteAuthServer != null) {
            try {
                remoteAuthServer.syncRegisterUser(username, password, null);
                System.out.println("Synced register for " + username + " to remote.");
            } catch (Exception e) {
                System.err.println("Could not sync register to remote server: " + e.getMessage());
            }
        }
        return true;
    }

    @Override
    public String login(String username, String password) throws RemoteException {
        if (isUserLoggedIn(username) || isUserLoggedInOnRemote(username)) {
            System.err.println("Login failed: User '" + username + "' is already logged in elsewhere.");
            return null;
        }

        try (Connection conn = DatabaseConnector.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT password FROM users WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String dbPassword = rs.getString("password");
                if (dbPassword.equals(password)) {
                    String sessionId = UUID.randomUUID().toString();
                    activeSessions.add(sessionId);
                    loggedInUsers.add(username);

                    if (remoteAuthServer != null) {
                        remoteAuthServer.syncUserLogin(username);
                    }
                    System.out.println("User '" + username + "' logged in. Session: " + sessionId);
                    return sessionId;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void logout(String username, String sessionId) throws RemoteException {
        if (activeSessions.remove(sessionId)) {
            loggedInUsers.remove(username);
            System.out.println("User '" + username + "' logged out.");
            if (remoteAuthServer != null) {
                try {
                    remoteAuthServer.syncUserLogout(username);
                } catch (Exception e) {
                    System.err.println("Could not sync logout to remote server: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public boolean isUserLoggedIn(String username) throws RemoteException {
        return loggedInUsers.contains(username);
    }

    // --- HÀM SYNC ---

    @Override
    public boolean syncRegisterUser(String username, String password, Connection externalConn) throws RemoteException {
        Connection conn = null;
        try {
            // (ĐÃ SỬA LỖI: Thêm try-catch cho SQLException)
            conn = (externalConn != null) ? externalConn : DatabaseConnector.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT IGNORE INTO users (username, password) VALUES (?, ?)");
            ps.setString(1, username);
            ps.setString(2, password);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Synced register received for: " + username + " on " + conn.getCatalog());
                return true;
            } else {
                System.err.println("Sync register failed (user might exist): " + username + " on " + conn.getCatalog());
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (externalConn == null && conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    @Override
    public void syncUserLogin(String username) throws RemoteException {
        loggedInUsers.add(username);
        System.out.println("SYNC LOGIN: User '" + username + "' is now marked as logged in.");
    }

    @Override
    public void syncUserLogout(String username) throws RemoteException {
        loggedInUsers.remove(username);
        System.out.println("SYNC LOGOUT: User '" + username + "' is now marked as logged out.");
    }

    @Override
    public boolean isUserLoggedInOnRemote(String username) throws RemoteException {
        if (remoteAuthServer != null) {
            try {
                return remoteAuthServer.isUserLoggedIn(username);
            } catch (Exception e) {
                System.err.println("Could not check remote login status: " + e.getMessage());
                return false;
            }
        }
        return false;
    }
}