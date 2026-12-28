package com.example.delivery;

public class FreeDelivery {

    public boolean qualifies(int orderTotal, int distanceKm) {
        if (orderTotal >= 40 && distanceKm <= 5) {
            return true;
        }
        return false;
    }
}
