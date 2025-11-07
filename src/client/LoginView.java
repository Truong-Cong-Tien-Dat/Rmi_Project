package client;

import common.IAuthService;

import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class LoginView extends JFrame {


    private static final String IP_MAY_A = "172.20.228.102"; // <-- ⚠️ THAY IP MÁY A
    private static final String IP_MAY_B = "172.20.228.102"; // <-- ⚠️ THAY IP MÁY B



    private JComboBox<String> cmbServer;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private RMIClient rmiClient; // (ĐÃ SỬA LỖI: dùng RMIClient)

    public LoginView() {
        rmiClient = new RMIClient();

        setTitle("Login / Register");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        // ... (Code giao diện không đổi) ...
        setLayout(new BorderLayout(10, 10));

        JPanel centerPanel = new JPanel(new GridLayout(3, 2, 5, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        centerPanel.add(new JLabel("Server:"));
        cmbServer = new JComboBox<>(new String[]{"Server A", "Server B"});
        centerPanel.add(cmbServer);
        centerPanel.add(new JLabel("Username:"));
        txtUsername = new JTextField();
        centerPanel.add(txtUsername);
        centerPanel.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        centerPanel.add(txtPassword);
        add(centerPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register");
        southPanel.add(btnLogin);
        southPanel.add(btnRegister);
        add(southPanel, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> onLogin());
        btnRegister.addActionListener(e -> onRegister());
        cmbServer.addActionListener(e -> connectToServer());

        connectToServer();
    }

    private void connectToServer() {
        String selectedServer = (String) cmbServer.getSelectedItem();
        String host;
        int authPort, productPort;
        String authName, productName;

        if (selectedServer.equals("Server A")) {
            host = IP_MAY_A; authPort = 1099; productPort = 1100;
            authName = "AuthA"; productName = "ProductA";
        } else {
            host = IP_MAY_B; authPort = 1101; productPort = 1102;
            authName = "AuthB"; productName = "ProductB";
        }

        try {
            Registry authRegistry = LocateRegistry.getRegistry(host, authPort);
            IAuthService authService = (IAuthService) authRegistry.lookup(authName);

            rmiClient.setAuthService(authService);
            // (ĐÃ SỬA LỖI: gọi hàm setSelectedServer)
            rmiClient.setSelectedServer(selectedServer, host, productPort, productName);

            System.out.println("✅ Client connected to " + selectedServer + " at " + host);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error connecting to " + selectedServer + " at " + host + "\n" + e.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
            rmiClient.setAuthService(null);
        }
    }

    private void onLogin() {
        if (rmiClient.getAuthService() == null) {
            JOptionPane.showMessageDialog(this, "Not connected to any server.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());

        try {
            String sessionId = rmiClient.getAuthService().login(user, pass);
            if (sessionId != null) {
                this.setVisible(false);
                MainView mainView = new MainView(rmiClient, user, sessionId);
                mainView.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Login failed. Check username/password or user is already logged in elsewhere.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during login: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRegister() {
        if (rmiClient.getAuthService() == null) {
            JOptionPane.showMessageDialog(this, "Not connected to any server.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());

        try {
            boolean success = rmiClient.getAuthService().register(user, pass);
            if (success) {
                JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Username might already exist.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during registration: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}