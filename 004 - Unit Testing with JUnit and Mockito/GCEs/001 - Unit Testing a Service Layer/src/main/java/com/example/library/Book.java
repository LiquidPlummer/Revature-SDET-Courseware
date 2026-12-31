package com.example.library;

/*
 * Supporting code: a book the library owns.
 * A record is a short way to write a class that only holds data. Java supplies
 * the constructor, the id() and title() accessors, and an equals method that
 * compares the values.
 */
public record Book(int id, String title) {
}
