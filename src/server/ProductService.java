package server;

import common.IAuthService;
import common.IProductService;
import common.Product;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductService extends UnicastRemoteObject implements IProductService {

    private IAuthService authService;
    private IProductService remoteProductServer;

    // (ĐÃ SỬA LỖI: Thêm hàm)
    public void setRemoteServer(IProductService remoteServer) {
        this.remoteProductServer = remoteServer;
        System.out.println("ProductService: Đã nhận được remote Product server.");
    }

    public ProductService() throws RemoteException {
        super();
    }

    // (ĐÃ SỬA LỖI: Thêm hàm)
    public void setAuthService(IAuthService authService) {
        this.authService = authService;
    }

    private boolean isValidSession(String sessionId) throws RemoteException {
        return sessionId != null && !sessionId.isEmpty();
    }


    @Override
    public List<Product> getAllProducts(String sessionId) throws RemoteException {
        if (!isValidSession(sessionId)) {
            System.err.println("getAllProducts: Invalid session.");
            return null;
        }
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnector.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM products");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getTimestamp("last_updated")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public boolean addProduct(Product product, String sessionId) throws RemoteException {
        if (!isValidSession(sessionId)) {
            System.err.println("addProduct: Invalid session.");
            return false;
        }

        // (ĐÃ SỬA LỖI: Thêm try-catch cho SQLException)
        try (Connection conn = DatabaseConnector.getConnection()) {
            if (!syncAddProduct(product, conn)) {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        if (remoteProductServer != null) {
            try {
                remoteProductServer.syncAddProduct(product, null);
                System.out.println("Synced add product " + product.getName() + " to remote.");
            } catch (Exception e) {
                System.err.println("Could not sync add product to remote: " + e.getMessage());
            }
        }
        return true;
    }

    @Override
    public boolean updateProduct(Product product, String sessionId) throws RemoteException {
        if (!isValidSession(sessionId)) {
            System.err.println("updateProduct: Invalid session.");
            return false;
        }

        // (ĐÃ SỬA LỖI: Thêm try-catch cho SQLException)
        try (Connection conn = DatabaseConnector.getConnection()) {
            if (!syncUpdateProduct(product, conn)) {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        if (remoteProductServer != null) {
            try {
                remoteProductServer.syncUpdateProduct(product, null);
                System.out.println("Synced update product " + product.getName() + " to remote.");
            } catch (Exception e) {
                System.err.println("Could not sync update product to remote: " + e.getMessage());
            }
        }
        return true;
    }

    @Override
    public boolean deleteProduct(int id, String sessionId) throws RemoteException {
        if (!isValidSession(sessionId)) {
            System.err.println("deleteProduct: Invalid session.");
            return false;
        }

        // (ĐÃ SỬA LỖI: Thêm try-catch cho SQLException)
        try (Connection conn = DatabaseConnector.getConnection()) {
            if (!syncDeleteProduct(id, conn)) {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        if (remoteProductServer != null) {
            try {
                remoteProductServer.syncDeleteProduct(id, null);
                System.out.println("Synced delete product ID " + id + " to remote.");
            } catch (Exception e) {
                System.err.println("Could not sync delete product to remote: " + e.getMessage());
            }
        }
        return true;
    }

    // --- HÀM SYNC ---

    @Override
    public boolean syncAddProduct(Product product, Connection externalConn) throws RemoteException {
        Connection conn = null;
        try {
            // (ĐÃ SỬA LỖI: Thêm try-catch cho SQLException)
            conn = (externalConn != null) ? externalConn : DatabaseConnector.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO products (id, name, price, last_updated) VALUES (?, ?, ?, NOW()) " +
                            "ON DUPLICATE KEY UPDATE name = ?, price = ?, last_updated = NOW()");
            ps.setInt(1, product.getId());
            ps.setString(2, product.getName());
            ps.setDouble(3, product.getPrice());
            ps.setString(4, product.getName());
            ps.setDouble(5, product.getPrice());
            int rows = ps.executeUpdate();
            System.out.println("Synced add/update product received for: " + product.getName() + " on " + conn.getCatalog());
            return rows > 0;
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
    public boolean syncUpdateProduct(Product product, Connection externalConn) throws RemoteException {
        return syncAddProduct(product, externalConn);
    }

    @Override
    public boolean syncDeleteProduct(int id, Connection externalConn) throws RemoteException {
        Connection conn = null;
        try {
            // (ĐÃ SỬA LỖI: Thêm try-catch cho SQLException)
            conn = (externalConn != null) ? externalConn : DatabaseConnector.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?");
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println("Synced delete product received for ID: " + id + " on " + conn.getCatalog());
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (externalConn == null && conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
}