package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DiscountTest {

    @Test
    void subtotalOf49GetsNoDiscount() {
        assertEquals(0, Discount.percentFor(49));
    }

    @Test
    void subtotalOf50Gets10Percent() {
        assertEquals(10, Discount.percentFor(50));
    }

    @Test
    void subtotalOf99Gets10Percent() {
        assertEquals(10, Discount.percentFor(99));
    }

    @Test
    void subtotalOf100Gets20Percent() {
        assertEquals(20, Discount.percentFor(100));
    }
}
