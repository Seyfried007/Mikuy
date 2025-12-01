package com.example.mikuy_01;

public class PromoCode {
    private String code;
    private int discountPercentage;

    // Constructor vacío para Firestore
    public PromoCode() {}

    public PromoCode(String code, int discountPercentage) {
        this.code = code;
        this.discountPercentage = discountPercentage;
    }

    // Getters y Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(int discountPercentage) {
        this.discountPercentage = discountPercentage;
    }
}
