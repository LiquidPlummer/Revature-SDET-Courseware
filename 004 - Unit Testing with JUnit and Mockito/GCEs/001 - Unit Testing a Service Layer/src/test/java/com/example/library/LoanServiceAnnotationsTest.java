package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/*
 * Steps 11 and 12: annotations create the mocks, and the tests verify calls.
 * @ExtendWith connects Mockito to JUnit. Without it, the annotations below do
 * nothing and the fields stay null.
 */
@ExtendWith(MockitoExtension.class)
class LoanServiceAnnotationsTest {

    private static final LocalDate MARCH_1 = LocalDate.of(2027, 3, 1);
    private static final LocalDate MARCH_15 = LocalDate.of(2027, 3, 15);

    /* Step 11: @Mock creates a mock for each field, new for every test. */
    @Mock
    private BookRepository books;

    @Mock
    private LoanRepository loans;

    @Mock
    private Notifier notifier;

    @Mock
    private LateFeeService lateFees;

    /*
     * Step 11: @InjectMocks creates a real LoanService and passes the mocks to
     * its constructor.
     */
    @InjectMocks
    private LoanService service;

    /* The test from step 9. Only the setup has changed. */
    @Test
    void loanIsDueInFourteenDays() {
        when(loans.countByMember(7)).thenReturn(2);
        when(books.findById(1)).thenReturn(new Book(1, "Dune"));

        Loan loan = service.checkOut(7, 1, MARCH_1);

        assertEquals(MARCH_15, loan.dueDate());
    }

    /*
     * Step 12: verifying. verify(...) checks that the mock received this call,
     * with these arguments, exactly once. save returns nothing, so there's no
     * result to check. The two Loan records match because their values are equal.
     */
    @Test
    void loanIsSaved() {
        when(books.findById(1)).thenReturn(new Book(1, "Dune"));

        service.checkOut(7, 1, MARCH_1);

        verify(loans).save(new Loan(7, 1, MARCH_15));
    }

    /* Step 12: the same for the confirmation, with the exact message. */
    @Test
    void confirmationIsSentToTheMember() {
        when(books.findById(1)).thenReturn(new Book(1, "Dune"));

        service.checkOut(7, 1, MARCH_1);

        verify(notifier).send(7, "You've borrowed Dune. It's due on 2027-03-15.");
    }

    /*
     * Step 12: never() checks that a call was not made. anyInt() and
     * anyString() are matchers that accept any value, so this fails if any
     * message is sent to anyone.
     */
    @Test
    void noConfirmationWhenTheBookIsAlreadyOnLoan() {
        when(loans.findByBook(1)).thenReturn(new Loan(4, 1, MARCH_15));

        LoanRefusedException e = assertThrows(LoanRefusedException.class,
                () -> service.checkOut(7, 1, MARCH_1));

        assertEquals("Book is already on loan", e.getMessage());
        verify(notifier, never()).send(anyInt(), anyString());
    }

    /*
     * Step 12: save returns nothing, so it can't go inside when(...). For a
     * method like this, doThrow comes first, then when(mock), then the call.
     */
    @Test
    void noConfirmationWhenTheLoanCannotBeSaved() {
        when(books.findById(1)).thenReturn(new Book(1, "Dune"));
        doThrow(new RepositoryException("Database unavailable"))
                .when(loans).save(any(Loan.class));

        assertThrows(LendingUnavailableException.class,
                () -> service.checkOut(7, 1, MARCH_1));

        verify(notifier, never()).send(anyInt(), anyString());
    }
}
