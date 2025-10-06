package com.example.model;

public class CartItem {
    private String name;
    private int quantity;
    private double totalPrice;
    private Product product;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.name = product.getName();
        this.quantity = quantity;
        this.totalPrice = product.getPrice() * quantity;
    }

    // Getters สำหรับ PropertyValueFactory
    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public Product getProduct() {
        return product;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.totalPrice = this.product.getPrice() * quantity;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public void addQuantity(int amount) {
        setQuantity(this.quantity + amount);
    }

    @Override
    public String toString() {
        return name + " x" + quantity + " = " + totalPrice + " บาท";
    }
}