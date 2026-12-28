package com.example.shop;

public class ShippingCalculator {

    public int cost(double weightKg, boolean express) {
        int standard = weightKg <= 2 ? 5 : 9;
        if (express) {
            return standard * 2;
        }
        return standard;
    }
}
