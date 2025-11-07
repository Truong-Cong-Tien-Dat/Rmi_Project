package client;

import common.IAuthService;
import common.IProductService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIClient {

    private IAuthService authService;
    private IProductService productService;

    private String selectedServerName;
    private String selectedHost;
    private int selectedProductPort;
    private String selectedProductName;

    public RMIClient() {
    }

    public void setAuthService(IAuthService authService) {
        this.authService = authService;
    }

    public IAuthService getAuthService() {
        return authService;
    }

    /**
     * Hàm này được gọi bởi LoginView
     * (ĐÃ SỬA LỖI: Thêm hàm setSelectedServer)
     */
    public void setSelectedServer(String serverName, String host, int productPort, String productName) {
        this.selectedServerName = serverName;
        this.selectedHost = host;
        this.selectedProductPort = productPort;
        this.selectedProductName = productName;
        this.productService = null;
    }

    /**
     * Hàm này được gọi bởi MainView (SAU KHI ĐĂNG NHẬP)
     */
    public IProductService getProductService() {
        if (this.productService != null) {
            return this.productService;
        }
        if (selectedHost == null) {
            System.err.println("RMIClient: Cannot get ProductService, no server selected.");
            return null;
        }
        try {
            Registry productRegistry = LocateRegistry.getRegistry(selectedHost, selectedProductPort);
            this.productService = (IProductService) productRegistry.lookup(selectedProductName);
            System.out.println("✅ RMIClient connected to ProductService at " + selectedHost);
            return this.productService;
        } catch (Exception e) {
            System.err.println("RMIClient failed to connect to ProductService: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}