package com.example.library;

/*
 * Supporting code: the result of working out a late fee.
 * It holds the number of days late, the amount in whole dollars, and whether
 * the amount has reached the maximum.
 */
public record LateFee(int daysLate, int amount, boolean maximumReached) {
}
