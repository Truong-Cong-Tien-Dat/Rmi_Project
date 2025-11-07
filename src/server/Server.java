package server;

import common.IAuthService;
import common.IProductService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Server {

    // -----------------------------------------------------------------
    // ⚠️ BƯỚC 1: SỬA IP CỦA 2 MÁY TẠI ĐÂY
    // -----------------------------------------------------------------
    // (Dùng lệnh 'ipconfig' trong cmd để tìm IP của bạn)
    private static final String IP_MAY_A = "172.20.228.102"; // <-- ⚠️ THAY IP MÁY A (BẠN)
    private static final String IP_MAY_B = "172.20.228.102"; // <-- ⚠️ THAY IP MÁY B (BẠN CỦA BẠN)
    // -----------------------------------------------------------------


    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java Server <A|B>");
            return;
        }

        String serverType = args[0].toUpperCase();
        String localIp, remoteIp;
        int localAuthPort, remoteAuthPort, localProductPort, remoteProductPort;
        String localAuthName, remoteAuthName, localProductName, remoteProductName;
        String dbName;

        if (serverType.equals("A")) {
            localIp = IP_MAY_A; remoteIp = IP_MAY_B;
            localAuthPort = 1099; remoteAuthPort = 1101;
            localProductPort = 1100; remoteProductPort = 1102;
            localAuthName = "AuthA"; remoteAuthName = "AuthB";
            localProductName = "ProductA"; remoteProductName = "ProductB";
            dbName = "db_a";
        } else if (serverType.equals("B")) {
            localIp = IP_MAY_B; remoteIp = IP_MAY_A;
            localAuthPort = 1101; remoteAuthPort = 1099;
            localProductPort = 1102; remoteProductPort = 1100;
            localAuthName = "AuthB"; remoteAuthName = "AuthA";
            localProductName = "ProductB"; remoteProductName = "ProductA";
            dbName = "db_b";
        } else {
            System.err.println("Invalid server type. Use 'A' or 'B'.");
            return;
        }

        try {
            System.setProperty("java.rmi.server.hostname", localIp);

            // 1. Kết nối CSDL (ĐÃ SỬA LỖI: gọi hàm init)
            DatabaseConnector.init(dbName);
            System.out.println("✅ Server " + serverType + " initialized with database " + dbName);

            // 2. Khởi tạo 2 services
            AuthService authService = new AuthService();
            ProductService productService = new ProductService();

            // 3. Liên kết 2 services (ĐÃ SỬA LỖI: gọi hàm setAuthService)
            productService.setAuthService(authService);
            authService.setProductService(productService);

            // 4. Đăng ký RMI
            Registry registry = LocateRegistry.createRegistry(localAuthPort);
            registry.rebind(localAuthName, authService);
            Registry productRegistry = LocateRegistry.createRegistry(localProductPort);
            productRegistry.rebind(localProductName, productService);

            System.out.println("✅ Server " + serverType + " (Auth & Product) is running on " + localIp);

            // 5. Khởi động luồng tìm Server kia
            new Thread(() -> {
                boolean connected = false;
                while (!connected) {
                    try {
                        Registry remoteAuthRegistry = LocateRegistry.getRegistry(remoteIp, remoteAuthPort);
                        IAuthService remoteAuthSvc = (IAuthService) remoteAuthRegistry.lookup(remoteAuthName);
                        Registry remoteProductRegistry = LocateRegistry.getRegistry(remoteIp, remoteProductPort);
                        IProductService remoteProductSvc = (IProductService) remoteProductRegistry.lookup(remoteProductName);

                        // Gán server (ĐÃ SỬA LỖI: gọi hàm setRemoteServer)
                        authService.setRemoteServer(remoteAuthSvc);
                        productService.setRemoteServer(remoteProductSvc);

                        connected = true;
                        System.out.println("🔗 Server " + serverType + " connected to remote server " + remoteAuthName + " & " + remoteProductName + " at " + remoteIp);
                    } catch (Exception e) {
                        System.out.println("⏳ Server " + serverType + " waiting for remote server at " + remoteIp + "...");
                        try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
                    }
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}