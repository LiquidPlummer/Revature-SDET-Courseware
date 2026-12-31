package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/*
 * Step 13: spying.
 */
class LoanServiceSpyTest {

    private static final LocalDate MARCH_20 = LocalDate.of(2027, 3, 20);

    /* A loan that's due on March 15, so March 20 is 5 days late. */
    private final Loan loan = new Loan(7, 1, LocalDate.of(2027, 3, 15));

    private LateFeeService lateFees;
    private LoanService service;

    /*
     * spy(...) wraps a real object. A call to the spy runs the real method
     * unless we've stubbed it.
     */
    @BeforeEach
    void setUp() {
        lateFees = spy(new LateFeeService());
        service = new LoanService(mock(BookRepository.class),
                mock(LoanRepository.class), mock(Notifier.class), lateFees);
    }

    /*
     * Only isAmnesty is stubbed. The real currentFee and feeFor still run and
     * work out the $5. With a spy, doReturn comes first, because
     * when(lateFees.isAmnesty()) would call the real method.
     */
    @Test
    void lateBookIsChargedOutsideAnAmnesty() {
        doReturn(false).when(lateFees).isAmnesty();

        LateFee fee = service.feeOnReturn(loan, MARCH_20);

        assertEquals(5, fee.amount());
    }

    /* The same loan and the same dates, with the other answer from the stub. */
    @Test
    void lateBookIsFreeDuringAnAmnesty() {
        doReturn(true).when(lateFees).isAmnesty();

        LateFee fee = service.feeOnReturn(loan, MARCH_20);

        assertEquals(0, fee.amount());
    }

    /* A book returned on March 10, five days early, is 0 days late. */
    @Test
    void bookReturnedEarlyIsFree() {
        doReturn(false).when(lateFees).isAmnesty();

        LateFee fee = service.feeOnReturn(loan, LocalDate.of(2027, 3, 10));

        assertEquals(0, fee.amount());
    }

    /*
     * For comparison: a mock of the same class has no real behavior, so
     * feeFor returns null where the spy works out a real fee.
     */
    @Test
    void mockHasNoRealBehaviorAndSpyDoes() {
        LateFeeService mockFees = mock(LateFeeService.class);

        assertNull(mockFees.feeFor(5));
        assertEquals(5, lateFees.feeFor(5).amount());
    }
}
