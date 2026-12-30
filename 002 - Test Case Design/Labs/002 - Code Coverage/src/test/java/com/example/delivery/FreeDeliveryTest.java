package com.example.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;

class FreeDeliveryTest {

    // ---- Our values: replace each null ----

    static final Integer CASE_1_TOTAL = 40;
    static final Integer CASE_1_DISTANCE = 6;
    static final Boolean CASE_1_EXPECTED = false;

    static final Integer CASE_2_TOTAL = 30;
    static final Integer CASE_2_DISTANCE = 4;
    static final Boolean CASE_2_EXPECTED = false;

    static final Integer CASE_3_TOTAL = 40;
    static final Integer CASE_3_DISTANCE = 4;
    static final Boolean CASE_3_EXPECTED = true;

    // ---- Provided checks: nothing below this line needs to change ----

    private final FreeDelivery freeDelivery = new FreeDelivery();

    @Test
    void case1() {
        skipIfEmpty(CASE_1_TOTAL, CASE_1_DISTANCE, CASE_1_EXPECTED);
        assertEquals(CASE_1_EXPECTED, freeDelivery.qualifies(CASE_1_TOTAL, CASE_1_DISTANCE),
                "CASE_1_EXPECTED");
    }

    @Test
    void case2() {
        skipIfEmpty(CASE_2_TOTAL, CASE_2_DISTANCE, CASE_2_EXPECTED);
        assertEquals(CASE_2_EXPECTED, freeDelivery.qualifies(CASE_2_TOTAL, CASE_2_DISTANCE),
                "CASE_2_EXPECTED");
    }

    @Test
    void case3() {
        skipIfEmpty(CASE_3_TOTAL, CASE_3_DISTANCE, CASE_3_EXPECTED);
        assertEquals(CASE_3_EXPECTED, freeDelivery.qualifies(CASE_3_TOTAL, CASE_3_DISTANCE),
                "CASE_3_EXPECTED");
    }

    private static void skipIfEmpty(Object... values) {
        for (Object value : values) {
            assumeTrue(value != null, "not filled in yet");
        }
    }
}
