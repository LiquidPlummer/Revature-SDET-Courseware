package com.example.library;

/*
 * Supporting code: reads and saves loans in the library's database.
 * As with BookRepository, the tests supply a stand-in.
 */
public interface LoanRepository {

    /* The number of books that a member has on loan now. */
    int countByMember(int memberId);

    /* The current loan for a book, or null if the book isn't on loan. */
    Loan findByBook(int bookId);

    /* Saves a new loan. It returns nothing. */
    void save(Loan loan);
}
