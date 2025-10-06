package com.example.model;
// Member.java - คลาสสมาชิก
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Member {
    private String name;
    private String phoneNumber;
    private LocalDate birthDate;
    private LocalDate expiryDate;
        private int membershipYear;

    // Constructor
    public Member(String name, String phoneNumber, LocalDate birthDate) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.birthDate = birthDate;
        this.expiryDate = LocalDate.now().plusYears(1); // หมดอายุ 1 ปี
        this.membershipYear = 1; // เริ่มต้นปีที่ 1
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    // Getter methods (Encapsulation)
    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public int getMembershipYear() {
        return membershipYear;
    }

    // Setter methods
    public void setMembershipYear(int membershipYear) {
        this.membershipYear = membershipYear;
    }

    // Method ต่อสมาชิกปีใหม่
    public void renewMembership() {
        this.membershipYear++;
        this.expiryDate = LocalDate.now().plusYears(1);
    }

    // Method เช็คว่าเป็นวันเกิดหรือไม่
    public boolean isBirthday() {
        LocalDate today = LocalDate.now();
        return birthDate.getMonth() == today.getMonth() &&
                birthDate.getDayOfMonth() == today.getDayOfMonth();
    }

    // Method เช็คว่าสมาชิกหมดอายุหรือไม่
    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    // Method คำนวณค่าสมัครสมาชิก
    public double getMembershipFee() {
        if (membershipYear % 3 == 0) { // ปีที่ 4, 8, 12... ฟรี
            return 0;
        }
        return 100; // ปีอื่นๆ เสียค่าสมัคร 100 บาท
    }

    public String getFormattedExpiryDate() {
        return expiryDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
