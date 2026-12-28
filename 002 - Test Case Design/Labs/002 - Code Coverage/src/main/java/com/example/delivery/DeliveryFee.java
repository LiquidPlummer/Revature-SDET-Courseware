package com.example.delivery;

public class DeliveryFee {

    public int calculate(int distanceKm, boolean express) {
        int fee = 5;
        if (distanceKm > 10) {
            fee = fee + 3;
        }
        if (express) {
            fee = fee * 2;
        }
        return fee;
    }
}
