package com.example.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;

class DepositTest {

    // ---- Our values: replace each null with true (deposit required) or false ----

    static final Boolean RULE_1 = false;
    static final Boolean RULE_2 = true;
    static final Boolean RULE_3 = false;
    static final Boolean RULE_4 = true;
    static final Boolean RULE_5 = false;
    static final Boolean RULE_6 = true;
    static final Boolean RULE_7 = false;
    static final Boolean RULE_8 = false;

    // ---- Provided checks: nothing below this line needs to change ----
    // Each check passes the rule's conditions in this order:
    // large party, weekend evening, member

    @Test
    void rule1() {
        skipIfEmpty(RULE_1);
        assertEquals(RULE_1, DepositRule.depositRequired(true, true, true), "RULE_1");
    }

    @Test
    void rule2() {
        skipIfEmpty(RULE_2);
        assertEquals(RULE_2, DepositRule.depositRequired(true, true, false), "RULE_2");
    }

    @Test
    void rule3() {
        skipIfEmpty(RULE_3);
        assertEquals(RULE_3, DepositRule.depositRequired(true, false, true), "RULE_3");
    }

    @Test
    void rule4() {
        skipIfEmpty(RULE_4);
        assertEquals(RULE_4, DepositRule.depositRequired(true, false, false), "RULE_4");
    }

    @Test
    void rule5() {
        skipIfEmpty(RULE_5);
        assertEquals(RULE_5, DepositRule.depositRequired(false, true, true), "RULE_5");
    }

    @Test
    void rule6() {
        skipIfEmpty(RULE_6);
        assertEquals(RULE_6, DepositRule.depositRequired(false, true, false), "RULE_6");
    }

    @Test
    void rule7() {
        skipIfEmpty(RULE_7);
        assertEquals(RULE_7, DepositRule.depositRequired(false, false, true), "RULE_7");
    }

    @Test
    void rule8() {
        skipIfEmpty(RULE_8);
        assertEquals(RULE_8, DepositRule.depositRequired(false, false, false), "RULE_8");
    }

    private static void skipIfEmpty(Object value) {
        assumeTrue(value != null, "not filled in yet");
    }
}
