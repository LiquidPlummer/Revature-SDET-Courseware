package com.example.booking;

public class NameRule {

    public enum Result { TOO_SHORT, ACCEPTED, TOO_LONG }

    public static Result check(String name) {
        if (name.length() < 2) {
            return Result.TOO_SHORT;
        }
        if (name.length() > 20) {
            return Result.TOO_LONG;
        }
        return Result.ACCEPTED;
    }
}
