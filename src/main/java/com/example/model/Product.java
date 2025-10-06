package com.example.model;

public class Product {
    private String name;
    private double price;
    private String type; // "อาหาร" หรือ "เครื่องดื่ม"

    // Constructor
    public Product(String name, double price, String type) {
        this.name = name;
        this.price = price;
        this.type = type;
    }

    // Getter methods (Encapsulation)
    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getType() {
        return type;
    }

    // Setter methods
    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setType(String type) {
        this.type = type;
    }

    // Method สำหรับแสดงข้อมูลสินค้า
    @Override
    public String toString() {
        return name + " - " + price + " บาท";
    }
}