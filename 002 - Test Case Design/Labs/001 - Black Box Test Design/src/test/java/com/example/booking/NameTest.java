package com.example.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.example.booking.NameRule.Result;
import org.junit.jupiter.api.Test;

class NameTest {

    // ---- Our values: replace each null with a name in double quotes ----

    // One name from each partition
    static final String TOO_SHORT_NAME = "";
    static final String VALID_NAME = "Ronald";
    static final String TOO_LONG_NAME = "Ronaldchudchungusmcchudinguschuddingthe3rd";

    // The boundary values at each edge of the valid length
    static final String LOWER_OUTSIDE = "x";
    static final String LOWER_INSIDE = "xx";
    static final String UPPER_INSIDE = "xxxxxxxxxxxxxxxxxxxx";
    static final String UPPER_OUTSIDE = "xxxxxxxxxxxxxxxxxxxxx";

    // ---- Provided checks: nothing below this line needs to change ----

    @Test
    void tooShortName() {
        skipIfEmpty(TOO_SHORT_NAME);
        assertEquals(Result.TOO_SHORT, NameRule.check(TOO_SHORT_NAME),
                "TOO_SHORT_NAME");
    }

    @Test
    void validName() {
        skipIfEmpty(VALID_NAME);
        assertEquals(Result.ACCEPTED, NameRule.check(VALID_NAME),
                "VALID_NAME");
    }

    @Test
    void tooLongName() {
        skipIfEmpty(TOO_LONG_NAME);
        assertEquals(Result.TOO_LONG, NameRule.check(TOO_LONG_NAME),
                "TOO_LONG_NAME");
    }

    @Test
    void lowerOutside() {
        skipIfEmpty(LOWER_OUTSIDE);
        assertEquals(Result.TOO_SHORT, NameRule.check(LOWER_OUTSIDE),
                "LOWER_OUTSIDE should be too short");
        assertEquals(Result.ACCEPTED, NameRule.check(LOWER_OUTSIDE + "a"),
                "LOWER_OUTSIDE should be right next to the valid length, so one more character should be accepted");
    }

    @Test
    void lowerInside() {
        skipIfEmpty(LOWER_INSIDE);
        assertEquals(Result.ACCEPTED, NameRule.check(LOWER_INSIDE),
                "LOWER_INSIDE should be accepted");
        assertEquals(Result.TOO_SHORT, NameRule.check(withoutLastCharacter(LOWER_INSIDE)),
                "LOWER_INSIDE should be the shortest accepted name, so one character less should be too short");
    }

    @Test
    void upperInside() {
        skipIfEmpty(UPPER_INSIDE);
        assertEquals(Result.ACCEPTED, NameRule.check(UPPER_INSIDE),
                "UPPER_INSIDE should be accepted");
        assertEquals(Result.TOO_LONG, NameRule.check(UPPER_INSIDE + "a"),
                "UPPER_INSIDE should be the longest accepted name, so one more character should be too long");
    }

    @Test
    void upperOutside() {
        skipIfEmpty(UPPER_OUTSIDE);
        assertEquals(Result.TOO_LONG, NameRule.check(UPPER_OUTSIDE),
                "UPPER_OUTSIDE should be too long");
        assertEquals(Result.ACCEPTED, NameRule.check(withoutLastCharacter(UPPER_OUTSIDE)),
                "UPPER_OUTSIDE should be right next to the valid length, so one character less should be accepted");
    }

    private static String withoutLastCharacter(String name) {
        return name.substring(0, name.length() - 1);
    }

    private static void skipIfEmpty(Object value) {
        assumeTrue(value != null, "not filled in yet");
    }
}
