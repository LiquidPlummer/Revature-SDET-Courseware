package com.example.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.example.booking.PartySizeRule.Result;
import org.junit.jupiter.api.Test;

class PartySizeTest {

    // ---- Our values: replace each null with a whole number ----

    // Exercise 1: one party size from each partition
    static final Integer TOO_FEW_GUESTS = null;
    static final Integer VALID_SIZE = null;
    static final Integer TOO_MANY_GUESTS = null;

    // Exercise 2: the boundary values at each edge of the valid range
    static final Integer LOWER_OUTSIDE = null;
    static final Integer LOWER_INSIDE = null;
    static final Integer UPPER_INSIDE = null;
    static final Integer UPPER_OUTSIDE = null;

    // ---- Provided checks: nothing below this line needs to change ----

    @Test
    void tooFewGuests() {
        skipIfEmpty(TOO_FEW_GUESTS);
        assertEquals(Result.TOO_FEW, PartySizeRule.check(TOO_FEW_GUESTS),
                "TOO_FEW_GUESTS");
    }

    @Test
    void validSize() {
        skipIfEmpty(VALID_SIZE);
        assertEquals(Result.ACCEPTED, PartySizeRule.check(VALID_SIZE),
                "VALID_SIZE");
    }

    @Test
    void tooManyGuests() {
        skipIfEmpty(TOO_MANY_GUESTS);
        assertEquals(Result.TOO_MANY, PartySizeRule.check(TOO_MANY_GUESTS),
                "TOO_MANY_GUESTS");
    }

    @Test
    void lowerOutside() {
        skipIfEmpty(LOWER_OUTSIDE);
        assertEquals(Result.TOO_FEW, PartySizeRule.check(LOWER_OUTSIDE),
                "LOWER_OUTSIDE should be too few");
        assertEquals(Result.ACCEPTED, PartySizeRule.check(LOWER_OUTSIDE + 1),
                "LOWER_OUTSIDE should be right next to the valid range, so one more should be accepted");
    }

    @Test
    void lowerInside() {
        skipIfEmpty(LOWER_INSIDE);
        assertEquals(Result.ACCEPTED, PartySizeRule.check(LOWER_INSIDE),
                "LOWER_INSIDE should be accepted");
        assertEquals(Result.TOO_FEW, PartySizeRule.check(LOWER_INSIDE - 1),
                "LOWER_INSIDE should be the smallest accepted size, so one less should be too few");
    }

    @Test
    void upperInside() {
        skipIfEmpty(UPPER_INSIDE);
        assertEquals(Result.ACCEPTED, PartySizeRule.check(UPPER_INSIDE),
                "UPPER_INSIDE should be accepted");
        assertEquals(Result.TOO_MANY, PartySizeRule.check(UPPER_INSIDE + 1),
                "UPPER_INSIDE should be the largest accepted size, so one more should be too many");
    }

    @Test
    void upperOutside() {
        skipIfEmpty(UPPER_OUTSIDE);
        assertEquals(Result.TOO_MANY, PartySizeRule.check(UPPER_OUTSIDE),
                "UPPER_OUTSIDE should be too many");
        assertEquals(Result.ACCEPTED, PartySizeRule.check(UPPER_OUTSIDE - 1),
                "UPPER_OUTSIDE should be right next to the valid range, so one less should be accepted");
    }

    private static void skipIfEmpty(Object value) {
        assumeTrue(value != null, "not filled in yet");
    }
}
