package com.example.shop;

public class LoyaltyPoints {

    public int pointsFor(int orderTotal, boolean member) {
        if (orderTotal < 0) {
            throw new IllegalArgumentException("Total cannot be negative");
        }
        int points = orderTotal / 10;
        return member ? points * 2 : points;
    }
}
