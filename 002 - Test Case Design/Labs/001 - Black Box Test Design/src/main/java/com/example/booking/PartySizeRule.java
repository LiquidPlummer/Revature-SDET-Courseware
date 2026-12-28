package com.example.booking;

public class PartySizeRule {

    public enum Result { TOO_FEW, ACCEPTED, TOO_MANY }

    public static Result check(int size) {
        if (size < 2) {
            return Result.TOO_FEW;
        }
        if (size > 12) {
            return Result.TOO_MANY;
        }
        return Result.ACCEPTED;
    }
}
