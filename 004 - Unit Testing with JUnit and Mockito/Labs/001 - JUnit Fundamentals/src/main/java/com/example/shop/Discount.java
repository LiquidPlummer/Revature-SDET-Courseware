package com.example.shop;

public class Discount {

    public static int percentFor(int subtotal) {
        if (subtotal >= 100) {
            return 20;
        }
        if (subtotal >= 50) {
            return 10;
        }
        return 0;
    }
}
