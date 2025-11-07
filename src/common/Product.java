package common;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Đây là file Product đã được nâng cấp
 * (Đã thêm lastUpdated và các hàm getter/setter)
 */
public class Product implements Serializable {
    private int id;
    private String name;
    private double price;
    private Timestamp lastUpdated; // <-- Biến MỚI

    public Product() {}

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    // Constructor MỚI mà MainView cần
    public Product(int id, String name, double price, Timestamp lastUpdated) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.lastUpdated = lastUpdated;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    /**
     * Hàm MỚI: MainView gọi hàm này (lỗi getLastUpdated)
     */
    public Timestamp getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Timestamp lastUpdated) { this.lastUpdated = lastUpdated; }

    @Override
    public String toString() {
        return String.format("%d - %s - %.2f", id, name, price);
    }
}