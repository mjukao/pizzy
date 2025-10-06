package com.example.model;// Receipt.java - คลาสใบเสร็จ
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Receipt {
    private Order order;
    private LocalDateTime orderTime;
    private String receiptId;

    // Constructor
    public Receipt(Order order) {
        this.order = order;
        this.orderTime = LocalDateTime.now();
        this.receiptId = generateReceiptId();
    }

    // Method สร้าง Receipt ID
    private String generateReceiptId() {
        return "R" + System.currentTimeMillis() % 100000;
    }

    // Method สร้างใบเสร็จเป็น String
    public String generateReceiptText() {
        StringBuilder receipt = new StringBuilder();

        receipt.append("=== ใบเสร็จร้านพิซซ่า ===\n");
        receipt.append("เลขที่: ").append(receiptId).append("\n");
        receipt.append("วันที่: ").append(orderTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        receipt.append("ประเภท: ").append(order.isDineIn() ? "ทานที่ร้าน" : "กลับบ้าน").append("\n");

        if (order.getMember() != null) {
            receipt.append("สมาชิก: ").append(order.getMember().getName()).append("\n");
            receipt.append("เบอร์โทร: ").append(order.getMember().getPhoneNumber()).append("\n");
        }

        receipt.append("\n--- รายการสินค้า ---\n");
        for (Product product : order.getProducts()) {
            int quantity = order.getQuantities().get(product);
            double itemTotal = product.getPrice() * quantity;
            receipt.append(String.format("%s x%d = %.2f บาท\n",
                    product.getName(), quantity, itemTotal));
        }

        receipt.append("พิซซ่าเรดฮาเวี้ยน x1 = 0.00 บาท (ฟรี!) \n");

        receipt.append("\n--- สรุปราคา ---\n");
        receipt.append(String.format("ราคาก่อนส่วนลด: %.2f บาท\n", order.getSubtotal()));

        if (order.getMemberDiscount() > 0) {
            receipt.append(String.format("ส่วนลดสมาชิก: -%.2f บาท", order.getMemberDiscount()));
            if (order.getMember().isBirthday()) {
                receipt.append(" (วันเกิด 15%)");
            } else {
                receipt.append(" (สมาชิก 10%)");
            }
            receipt.append("\n");
        }

        if (order.hasFreePizza()) {
            receipt.append("🎁 โปรโมชั่น: พิซซ่าเรดฮาเวี้ยน 1 ถาด ฟรี! (มูลค่า 128 บาท)\n");
        }

        receipt.append(String.format("ราคารวมสุดท้าย: %.2f บาท\n", order.getTotalPrice()));
        receipt.append("\n=== ขอบคุณที่ใช้บริการ ===");

        return receipt.toString();
    }

    // Getter methods
    public Order getOrder() {
        return order;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public String getReceiptId() {
        return receiptId;
    }
}