package com.example.library;

/*
 * Supporting code: thrown by a repository when the database can't be used.
 */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message) {
        super(message);
    }
}
