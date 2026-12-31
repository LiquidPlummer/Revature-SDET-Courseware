package com.example.library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/*
 * Lends books, and works out the fee when one comes back late.
 */
public class LoanService {

    private static final int MAXIMUM_LOANS = 3;
    private static final int LOAN_DAYS = 14;

    /* The four objects this service depends on. */
    private final BookRepository books;
    private final LoanRepository loans;
    private final Notifier notifier;
    private final LateFeeService lateFees;

    /*
     * Constructor injection: the dependencies are passed in, not created here.
     * The application passes in the real ones, and a test passes in stand-ins.
     */
    public LoanService(BookRepository books, LoanRepository loans,
                       Notifier notifier, LateFeeService lateFees) {
        this.books = books;
        this.loans = loans;
        this.notifier = notifier;
        this.lateFees = lateFees;
    }

    /*
     * Lends a book to a member. The date is a parameter, so a test can choose
     * it and work out the due date in advance.
     */
    public Loan checkOut(int memberId, int bookId, LocalDate today) {
        try {
            /* Rule: a member can have up to 3 books at a time. */
            if (loans.countByMember(memberId) >= MAXIMUM_LOANS) {
                throw new LoanRefusedException("Member already has 3 books");
            }

            /* Rule: a book that's on loan can't be lent again. */
            if (loans.findByBook(bookId) != null) {
                throw new LoanRefusedException("Book is already on loan");
            }

            /* Rule: a loan is due 14 days after checkout. */
            Book book = books.findById(bookId);
            Loan loan = new Loan(memberId, bookId, today.plusDays(LOAN_DAYS));
            loans.save(loan);

            /* This is only reached if the loan was allowed and saved. */
            notifier.send(memberId, "You've borrowed " + book.title()
                    + ". It's due on " + loan.dueDate() + ".");
            return loan;
        } catch (RepositoryException e) {
            /* Replaces the technical error with a message for the member. */
            throw new LendingUnavailableException(
                    "Lending is unavailable, please try again", e);
        }
    }

    /*
     * Works out the fee for a book that's being returned. A book that comes
     * back early gives a negative number of days, which Math.max turns into 0.
     */
    public LateFee feeOnReturn(Loan loan, LocalDate returnedOn) {
        int daysLate = (int) ChronoUnit.DAYS.between(loan.dueDate(), returnedOn);
        return lateFees.currentFee(Math.max(daysLate, 0));
    }
}
