package com.example.library;

/*
 * Supporting code: thrown when a loan can't be made because of a technical
 * problem. The message is written for the member. The cause keeps the original
 * exception for whoever investigates.
 */
public class LendingUnavailableException extends RuntimeException {

    public LendingUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
