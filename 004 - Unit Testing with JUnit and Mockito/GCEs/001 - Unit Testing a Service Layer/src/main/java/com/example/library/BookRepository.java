package com.example.library;

/*
 * Supporting code: finds books in the library's database.
 * This is only an interface. An application would supply a class that runs the
 * query, and our tests supply a stand-in.
 */
public interface BookRepository {

    Book findById(int bookId);
}
