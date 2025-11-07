package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.Connection;
import java.util.List;

/**
 * Đây là Interface Product đã được nâng cấp
 * (Tất cả các hàm đều yêu cầu sessionId)
 */
public interface IProductService extends Remote {
    List<Product> getAllProducts(String sessionId) throws RemoteException;
    boolean addProduct(Product product, String sessionId) throws RemoteException;
    boolean updateProduct(Product product, String sessionId) throws RemoteException;
    boolean deleteProduct(int id, String sessionId) throws RemoteException;

    // Các hàm Sync (chỉ Server gọi nhau)
    // (Connection là transient, không thể truyền qua RMI, nên đặt là null)
    boolean syncAddProduct(Product product, Connection externalConn) throws RemoteException;
    boolean syncUpdateProduct(Product product, Connection externalConn) throws RemoteException;
    boolean syncDeleteProduct(int id, Connection externalConn) throws RemoteException;
}