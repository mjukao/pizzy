package com.example.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

/**
 * Order – คำนวณยอดรวม, ส่วนลดสมาชิก, ส่วนลดวันเกิด, โปรต่าง ๆ
 * รองรับการแยกแสดงผลส่วนลด: base (10% เฉพาะอาหาร) และ birthday (15% ทั้งบิลเมื่อมีทั้งอาหาร+เครื่องดื่ม)
 */
public class Order {

    // รายการและจำนวน
    private final List<Product> products = new ArrayList<>();
    private final Map<Product, Integer> quantities = new HashMap<>();

    // สถานะลูกค้า/ออเดอร์
    private Member member;
    private boolean isDineIn = true;

    // ยอดและโปรโมชัน
    private double subtotal;              // ยอดก่อนลด
    private double baseMemberDiscount;    // ส่วนลดสมาชิก 10% (เฉพาะอาหาร)
    private double birthdayDiscount;      // ส่วนลดวันเกิด 15% (ทั้งบิล เมื่อมีทั้งอาหาร+เครื่องดื่ม)
    private boolean hasWednesdayPromo;    // โปรวันพุธ (ตัวอย่าง)
    private boolean hasFreePizza;         // พิซซ่าฟรีเมื่อทานที่ร้านครบยอดอาหาร

    // ---------- helpers ----------
    private static double d2(double v) { return Math.round(v * 100.0) / 100.0; }

    private static String typeOf(Product p) {
        return (p != null && p.getType() != null) ? p.getType().trim() : "";
    }

    private static double priceOf(Product p) {
        // ถ้า Product.getPrice() เป็น primitive double ก็ไม่มีทางเป็น null อยู่แล้ว
        // ถ้าเป็น Double (wrapper) ก็จะ auto-unbox ได้
        return (p != null) ? p.getPrice() : 0.0;
    }

    // ---------- CRUD สินค้า ----------
    public void addProduct(Product p, int q) {
        if (p == null || q <= 0) return;
        quantities.merge(p, q, Integer::sum);
        if (!products.contains(p)) products.add(p);
        recalc();
    }

    public void removeProduct(Product p) {
        if (p == null) return;
        products.remove(p);
        quantities.remove(p);
        recalc();
    }

    public void clear() {
        products.clear();
        quantities.clear();
        member = null;
        isDineIn = true;
        subtotal = 0;
        baseMemberDiscount = 0;
        birthdayDiscount = 0;
        hasWednesdayPromo = false;
        hasFreePizza = false;
    }

    // ---------- คำนวณ ----------
    private void recalc() {
        subtotal = 0.0;
        double foodTotal = 0.0;
        double drinkTotal = 0.0;

        for (Product p : products) {
            int q = quantities.getOrDefault(p, 0);
            double line = priceOf(p) * q;
            subtotal += line;

            String t = typeOf(p);
            boolean isFood = "พิซซ่า".equals(t) || "อาหารทานเล่น".equals(t);
            if (isFood) {
                foodTotal += line;
            } else if ("เครื่องดื่ม".equals(t)) {
                drinkTotal += line;
            }
        }

        // reset ส่วนลด
        baseMemberDiscount = 0.0;
        birthdayDiscount   = 0.0;

        // เงื่อนไขส่วนลดสมาชิก/วันเกิด
        if (member != null && !member.isExpired()) {
            boolean haveFoodAndDrink = (foodTotal > 0) && (drinkTotal > 0);
            if (member.isBirthday() && haveFoodAndDrink) {
                // วันเกิด: ลด 15% ทั้งบิล (เมื่อมีทั้งอาหาร+เครื่องดื่ม)
                birthdayDiscount = subtotal * 0.15;
            } else if (foodTotal > 0) {
                // ปกติ: ลด 10% เฉพาะอาหาร
                baseMemberDiscount = foodTotal * 0.10;
            }
        }

        // พิซซ่าฟรีเมื่อทานที่ร้านและยอดอาหารถึง
        hasFreePizza = isDineIn && foodTotal >= 1000;

        // โปรวันพุธ: ทานที่ร้านและยอดรวมถึง
        hasWednesdayPromo = isDineIn
                && LocalDate.now().getDayOfWeek() == DayOfWeek.WEDNESDAY
                && subtotal >= 1000;

        // ถ้ามีส่วนลดวันเกิด ใช้เฉพาะวันเกิด (ไม่ซ้อนกับส่วนลดฐาน)
        if (birthdayDiscount > 0) {
            baseMemberDiscount = 0;
        }
    }

    // ---------- Getter สำหรับ UI ----------
    public List<Product> getProducts() { return Collections.unmodifiableList(products); }
    public Map<Product, Integer> getQuantities() { return Collections.unmodifiableMap(quantities); }

    public Member getMember() { return member; }
    public boolean isDineIn() { return isDineIn; }

    public void setMember(Member member) { this.member = member; recalc(); }
    public void setDineIn(boolean dineIn) { this.isDineIn = dineIn; recalc(); }

    public double getSubtotal() { return d2(subtotal); }

    /** ส่วนลดสมาชิกฐาน (10% ของอาหาร) */
    public double getBaseMemberDiscount() { return d2(baseMemberDiscount); }

    /** ส่วนลดวันเกิด (15% ทั้งบิล เมื่อมีทั้งอาหาร+เครื่องดื่ม) */
    public double getBirthdayDiscount() { return d2(birthdayDiscount); }

    /** รวมส่วนลดทั้งหมด (เพื่อความสะดวก) */
    public double getMemberDiscount() { return d2(baseMemberDiscount + birthdayDiscount); }

    public double getTotalPrice() { return d2(subtotal - getMemberDiscount()); }

    public boolean hasWednesdayPromo() { return hasWednesdayPromo; }
    public boolean hasFreePizza() { return hasFreePizza; }
}
