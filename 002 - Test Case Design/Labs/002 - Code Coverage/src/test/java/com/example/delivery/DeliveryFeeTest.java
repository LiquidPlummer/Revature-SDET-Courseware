package com.example.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;

class DeliveryFeeTest {

    // ---- Our values: replace each null ----

    // Exercise 6: one input that runs every statement
    static final Integer CASE_1_DISTANCE = null;
    static final Boolean CASE_1_EXPRESS = null;
    static final Integer CASE_1_EXPECTED_FEE = null;

    // Exercise 7: one more input that takes the branches case 1 missed
    static final Integer CASE_2_DISTANCE = null;
    static final Boolean CASE_2_EXPRESS = null;
    static final Integer CASE_2_EXPECTED_FEE = null;

    // ---- Provided checks: nothing below this line needs to change ----

    private final DeliveryFee deliveryFee = new DeliveryFee();

    @Test
    void case1() {
        skipIfEmpty(CASE_1_DISTANCE, CASE_1_EXPRESS, CASE_1_EXPECTED_FEE);
        assertEquals(CASE_1_EXPECTED_FEE, deliveryFee.calculate(CASE_1_DISTANCE, CASE_1_EXPRESS),
                "CASE_1_EXPECTED_FEE");
    }

    @Test
    void case2() {
        skipIfEmpty(CASE_2_DISTANCE, CASE_2_EXPRESS, CASE_2_EXPECTED_FEE);
        assertEquals(CASE_2_EXPECTED_FEE, deliveryFee.calculate(CASE_2_DISTANCE, CASE_2_EXPRESS),
                "CASE_2_EXPECTED_FEE");
    }

    private static void skipIfEmpty(Object... values) {
        for (Object value : values) {
            assumeTrue(value != null, "not filled in yet");
        }
    }
}
