package com.example.booking;

public class DepositRule {

    public static boolean depositRequired(boolean largeParty, boolean weekendEvening, boolean member) {
        if (member) {
            return false;
        }
        return largeParty || weekendEvening;
    }
}
