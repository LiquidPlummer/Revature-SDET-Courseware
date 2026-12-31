package com.example.library;

/*
 * Supporting code: thrown when a rule doesn't allow a loan. The message gives
 * the reason.
 */
public class LoanRefusedException extends RuntimeException {

    public LoanRefusedException(String message) {
        super(message);
    }
}
