package com.example.library;

import java.time.LocalDate;
import java.time.Month;

/*
 * Works out the fee for a book that's returned late.
 * It has no dependencies, so a test can create one with new and call it.
 */
public class LateFeeService {

    /* The rules in whole dollars: $1 for each day late, up to $10. */
    private static final int FEE_PER_DAY = 1;
    private static final int MAXIMUM_FEE = 10;

    /*
     * The normal fee. It depends only on the number of days, so the same input
     * gives the same result on any date.
     */
    public LateFee feeFor(int daysLate) {
        /* A negative number makes no sense here, so we refuse it. */
        if (daysLate < 0) {
            throw new IllegalArgumentException("Days late cannot be negative");
        }

        /* Math.min returns the smaller number, which applies the maximum. */
        int amount = Math.min(daysLate * FEE_PER_DAY, MAXIMUM_FEE);
        return new LateFee(daysLate, amount, amount == MAXIMUM_FEE);
    }

    /*
     * The fee to charge today: nothing during an amnesty, and the normal fee
     * at any other time.
     */
    public LateFee currentFee(int daysLate) {
        if (isAmnesty()) {
            return new LateFee(daysLate, 0, false);
        }
        return feeFor(daysLate);
    }

    /*
     * No fees are charged in December. This method reads today's date, so its
     * result depends on the day it's called. The spy in LoanServiceSpyTest
     * stubs it for that reason.
     */
    public boolean isAmnesty() {
        return LocalDate.now().getMonth() == Month.DECEMBER;
    }
}
