package client;

import common.Product;

import javax.swing.*;
import java.awt.*;

/**
 * Đây là file bị thiếu mà MainView.java cần để gọi
 * các hàm isSaved() và getProduct()
 */
public class ProductDialog extends JDialog {

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtPrice;
    private boolean saved = false;
    private Product product;

    public ProductDialog(Frame owner, String title) {
        this(owner, title, null);
    }

    public ProductDialog(Frame owner, String title, Product existingProduct) {
        super(owner, title, true); // true = modal
        this.product = (existingProduct != null) ? existingProduct : new Product();

        setSize(350, 200);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField(String.valueOf(product.getId()));
        if (existingProduct != null) {
            txtId.setEditable(false); // Không cho sửa ID khi Edit
        }
        formPanel.add(txtId);

        formPanel.add(new JLabel("Name:"));
        txtName = new JTextField(product.getName());
        formPanel.add(txtName);

        formPanel.add(new JLabel("Price:"));
        txtPrice = new JTextField(String.valueOf(product.getPrice()));
        formPanel.add(txtPrice);

        add(formPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");
        southPanel.add(btnSave);
        southPanel.add(btnCancel);
        add(southPanel, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> onCancel());
    }

    private void onSave() {
        try {
            // Cập nhật đối tượng product
            product.setId(Integer.parseInt(txtId.getText()));
            product.setName(txtName.getText());
            product.setPrice(Double.parseDouble(txtPrice.getText()));

            this.saved = true;
            this.setVisible(false);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid input. ID and Price must be numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onCancel() {
        this.saved = false;
        this.setVisible(false);
    }

    /**
     * Hàm MỚI: MainView gọi hàm này để biết
     * người dùng đã nhấn "Save" hay chưa
     */
    public boolean isSaved() {
        return this.saved;
    }

    /**
     * Hàm MỚI: MainView gọi hàm này để lấy
     * sản phẩm (đã thêm/sửa)
     */
    public Product getProduct() {
        return this.product;
    }
}