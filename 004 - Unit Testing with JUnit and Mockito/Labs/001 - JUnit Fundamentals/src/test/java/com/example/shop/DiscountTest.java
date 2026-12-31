package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
class DiscountTest {
    @ParameterizedTest
    @CsvSource({
        "49, 0",
        "50, 10",
        "99, 10",
        "100, 20",
        "0, 0",
        "500, 20"
    })
    void discountDependsOnSubtotal(int subtotal, int expectedPercent){
        assertEquals(expectedPercent, Discount.percentFor(subtotal));
    }

}
