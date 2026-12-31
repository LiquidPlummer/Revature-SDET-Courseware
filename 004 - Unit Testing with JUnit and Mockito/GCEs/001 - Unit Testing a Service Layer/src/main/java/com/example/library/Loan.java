package com.example.library;

import java.time.LocalDate;

/*
 * Supporting code: one book lent to one member, and the date it's due back.
 * Two Loan records with the same values are equal. The tests rely on that when
 * they compare the loan they expect with the one the service created.
 */
public record Loan(int memberId, int bookId, LocalDate dueDate) {
}
