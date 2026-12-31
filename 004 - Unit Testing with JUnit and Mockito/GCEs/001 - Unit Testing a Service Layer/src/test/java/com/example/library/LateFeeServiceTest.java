package com.example.library;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/*
 * Steps 2 to 6: the rest of the tests for LateFeeService.
 */
class LateFeeServiceTest {

    /* The object we're testing. Every test in the class uses this field. */
    private LateFeeService service;

    /*
     * Step 2: setup. JUnit runs a @BeforeEach method before every test. It also
     * creates a new LateFeeServiceTest object for each test, so nothing stored
     * in a field carries over from one test to the next.
     */
    @BeforeEach
    void setUp() {
        service = new LateFeeService();
    }

    /* The test from step 1, with its first line moved into setUp. */
    @Test
    void threeDaysLateCostsThreeDollars() {
        LateFee fee = service.feeFor(3);

        assertEquals(3, fee.amount());
    }

    /*
     * Step 3: exception testing. assertThrows takes the type of exception we
     * expect, and a lambda, () -> ..., that holds the call. It fails if the
     * call throws nothing or throws a different type. If the right type is
     * thrown, it returns the exception, so that we can check the message too.
     */
    @Test
    void negativeDaysAreRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.feeFor(-1));

        assertEquals("Days late cannot be negative", e.getMessage());
    }

    /*
     * Step 4: grouped assertions. assertAll runs every assertion it's given,
     * even if one of them fails, and then reports all of the failures together.
     * assertTrue passes if its value is true.
     */
    @Test
    void feeStopsAtTheMaximum() {
        LateFee fee = service.feeFor(12);

        assertAll(
                () -> assertEquals(12, fee.daysLate()),
                () -> assertEquals(10, fee.amount()),
                () -> assertTrue(fee.maximumReached()));
    }

    /*
     * Step 5: a parameterized test. @ParameterizedTest replaces @Test, and the
     * method is run once for each row of @CsvSource. The values in a row are
     * passed to the parameters in order, and each row counts as its own test.
     *
     * Step 6: @Tag puts the test in a group that can be run by itself.
     */
    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "1, 1",
            "9, 9",
            "10, 10",
            "11, 10"
    })
    @Tag("boundary")
    void feeAtEachBoundary(int daysLate, int expectedAmount) {
        assertEquals(expectedAmount, service.feeFor(daysLate).amount());
    }

    /*
     * Step 6: a disabled test. JUnit doesn't run it, but it's still listed as
     * skipped, with the reason. This one is for a rule that hasn't been decided.
     */
    @Test
    @Disabled("Waiting for the library to decide whether the first day is free")
    void firstDayIsFree() {
        assertEquals(0, service.feeFor(1).amount());
    }
}
