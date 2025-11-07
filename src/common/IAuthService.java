package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.Connection;

/**
 * Đây là Interface Auth đã được nâng cấp
 */
public interface IAuthService extends Remote {
    boolean register(String username, String password) throws RemoteException;
    String login(String username, String password) throws RemoteException;
    void logout(String username, String sessionId) throws RemoteException;

    // Hàm kiểm tra (để chặn login 2 nơi)
    boolean isUserLoggedIn(String username) throws RemoteException;
    boolean isUserLoggedInOnRemote(String username) throws RemoteException;

    // Các hàm Sync (chỉ Server gọi nhau)
    boolean syncRegisterUser(String username, String password, Connection externalConn) throws RemoteException;
    void syncUserLogin(String username) throws RemoteException;
    void syncUserLogout(String username) throws RemoteException;
}