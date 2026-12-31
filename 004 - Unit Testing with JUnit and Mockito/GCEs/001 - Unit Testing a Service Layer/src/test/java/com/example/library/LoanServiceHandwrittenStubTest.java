package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/*
 * Step 7: a stand-in written by hand, without Mockito.
 */
class LoanServiceHandwrittenStubTest {

    /*
     * A stub is a stand-in that gives prepared answers. This one implements the
     * same interface as the real repository, and says that every member has 3
     * books. The other two methods are here only because the interface has them.
     */
    static class ThreeBooksOnLoan implements LoanRepository {

        @Override
        public int countByMember(int memberId) {
            return 3;
        }

        @Override
        public Loan findByBook(int bookId) {
            return null;
        }

        @Override
        public void save(Loan loan) {
        }
    }

    @Test
    void fourthBookIsRefused() {
        /*
         * Arrange: BookRepository and Notifier have one method each, so a
         * lambda is enough to stand in for them. All four objects go in through
         * the constructor.
         */
        BookRepository books = bookId -> new Book(bookId, "Dune");
        Notifier notifier = (memberId, message) -> { };
        LoanService service = new LoanService(
                books, new ThreeBooksOnLoan(), notifier, new LateFeeService());

        /* Act and assert: the call is refused, for the reason we expect. */
        LoanRefusedException e = assertThrows(LoanRefusedException.class,
                () -> service.checkOut(7, 1, LocalDate.of(2027, 3, 1)));

        assertEquals("Member already has 3 books", e.getMessage());
    }
}
