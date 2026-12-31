package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/*
 * Step 1: a first test.
 * The static import above lets us write assertEquals without the name of the
 * class it belongs to. There's no main method: the name of this class ends in
 * Test, so Maven picks it up, and JUnit runs its test methods.
 */
class LateFeeServiceFirstTest {

    /*
     * @Test marks a method for JUnit to run. The method is named after the
     * behavior it checks, so that a failure in the results explains itself.
     */
    @Test
    void threeDaysLateCostsThreeDollars() {
        /* Arrange: create the object we're testing. */
        LateFeeService service = new LateFeeService();

        /* Act: call the method we're testing. */
        LateFee fee = service.feeFor(3);

        /* Assert: compare the expected value, given first, with the actual one. */
        assertEquals(3, fee.amount());
    }
}
