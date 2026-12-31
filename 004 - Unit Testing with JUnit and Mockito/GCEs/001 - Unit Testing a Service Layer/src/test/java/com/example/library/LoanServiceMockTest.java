package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/*
 * Steps 8 to 10: Mockito creates the stand-ins, and we set them up by hand.
 */
class LoanServiceMockTest {

    /* The day of the checkout. 14 days later is March 15, 2027. */
    private static final LocalDate MARCH_1 = LocalDate.of(2027, 3, 1);

    private BookRepository books;
    private LoanRepository loans;
    private LoanService service;

    /*
     * Step 8: mocking. mock(...) creates an object that has the methods of the
     * type it's given, but none of the real behavior. New mocks are created
     * before each test. The service is the real one, because it's what we test.
     */
    @BeforeEach
    void setUp() {
        books = mock(BookRepository.class);
        loans = mock(LoanRepository.class);
        service = new LoanService(
                books, loans, mock(Notifier.class), new LateFeeService());
    }

    /*
     * Step 8: a call that nobody has stubbed returns an empty value: 0 for a
     * number and null for most objects. No error is reported.
     */
    @Test
    void unstubbedCallsReturnEmptyValues() {
        assertEquals(0, loans.countByMember(7));
        assertNull(books.findById(1));
    }

    /*
     * Step 9: stubbing. when(...).thenReturn(...) sets the answer for one call
     * with these arguments. The real method is never called. findByBook isn't
     * stubbed: it returns null, which here means that the book isn't on loan.
     */
    @Test
    void loanIsDueInFourteenDays() {
        when(loans.countByMember(7)).thenReturn(2);
        when(books.findById(1)).thenReturn(new Book(1, "Dune"));

        Loan loan = service.checkOut(7, 1, MARCH_1);

        assertEquals(LocalDate.of(2027, 3, 15), loan.dueDate());
    }

    /*
     * Step 10: stubbing an exception. thenThrow makes the call throw instead of
     * returning a value, as if the database had stopped responding.
     */
    @Test
    void memberSeesAClearMessageWhenTheRepositoryFails() {
        when(loans.countByMember(7))
                .thenThrow(new RepositoryException("Database unavailable"));

        LendingUnavailableException e = assertThrows(LendingUnavailableException.class,
                () -> service.checkOut(7, 1, MARCH_1));

        assertEquals("Lending is unavailable, please try again", e.getMessage());
    }
}
