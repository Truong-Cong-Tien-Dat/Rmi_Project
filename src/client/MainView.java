package client;

import common.IProductService;
import common.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

public class MainView extends JFrame {

    private RMIClient rmiClient;
    private String username;
    private String sessionId;

    private IProductService productService; // Service để thao tác
    private JTable productTable;
    private DefaultTableModel tableModel;

    /**
     * Constructor MỚI (để sửa lỗi bạn vừa báo)
     * Nó nhận RMIClient, username, và sessionId từ LoginView
     */
    public MainView(RMIClient rmiClient, String username, String sessionId) {
        this.rmiClient = rmiClient;
        this.username = username;
        this.sessionId = sessionId;

        // Lấy ProductService từ RMIClient (thay vì kết nối mới)
        this.productService = rmiClient.getProductService();

        initComponents();
        loadProducts();

        // Kiểm tra nếu kết nối productService thất bại
        if (this.productService == null) {
            JOptionPane.showMessageDialog(this,
                    "Fatal Error: Could not connect to Product Service.",
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
            // Có thể đóng ứng dụng hoặc quay lại màn hình login
            System.exit(1);
        }
    }

    private void initComponents() {
        setTitle("Product Management - User: " + username);
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel Bảng
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Last Updated"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho sửa trực tiếp trên bảng
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(productTable);
        add(scrollPane, BorderLayout.CENTER);

        // Panel Nút bấm
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnAdd = new JButton("Add Product");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnLogout = new JButton("Logout");

        southPanel.add(btnAdd);
        southPanel.add(btnEdit);
        southPanel.add(btnDelete);
        southPanel.add(btnLogout);
        add(southPanel, BorderLayout.SOUTH);

        // Gắn sự kiện
        btnAdd.addActionListener(e -> onAdd());
        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnLogout.addActionListener(e -> onLogout());
    }

    private void loadProducts() {
        // Xóa dữ liệu cũ
        tableModel.setRowCount(0);
        try {
            List<Product> products = productService.getAllProducts(sessionId);
            if (products != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                for (Product p : products) {
                    tableModel.addRow(new Object[]{
                            p.getId(),
                            p.getName(),
                            p.getPrice(),
                            sdf.format(p.getLastUpdated())
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load products: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onAdd() {
        ProductDialog dialog = new ProductDialog(this, "Add Product");
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            try {
                Product p = dialog.getProduct();
                boolean success = productService.addProduct(p, sessionId);
                if (success) {
                    loadProducts(); // Tải lại bảng
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add product.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error adding product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEdit() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Lấy thông tin từ bảng
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        double price = (double) tableModel.getValueAt(selectedRow, 2);
        Timestamp ts = null; // Chúng ta không cần timestamp để edit

        Product oldProduct = new Product(id, name, price, ts);

        ProductDialog dialog = new ProductDialog(this, "Edit Product", oldProduct);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            try {
                Product updatedProduct = dialog.getProduct();
                boolean success = productService.updateProduct(updatedProduct, sessionId);
                if (success) {
                    loadProducts(); // Tải lại bảng
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update product.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error updating product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onDelete() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + name + "'?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = productService.deleteProduct(id, sessionId);
                if (success) {
                    loadProducts(); // Tải lại bảng
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete product.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onLogout() {
        try {
            // Lấy AuthService từ RMIClient để gọi logout
            rmiClient.getAuthService().logout(username, sessionId);
        } catch (Exception e) {
            e.printStackTrace();
            // Không cần báo lỗi, chỉ cần đóng cửa sổ
        } finally {
            this.dispose(); // Đóng cửa sổ MainView
            new LoginView().setVisible(true); // Mở lại cửa sổ Login
        }
    }
}