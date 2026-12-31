package com.example.library;

/*
 * Supporting code: sends a message to a member, for example by email.
 * It returns nothing, so a test can't check a result. It has to check that the
 * call was made.
 */
public interface Notifier {

    void send(int memberId, String message);
}
