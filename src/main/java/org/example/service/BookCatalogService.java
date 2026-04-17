package org.example.service;

import org.example.domain.Book;

import java.util.List;
import java.util.Optional;

public interface BookCatalogService {
    void addBook(Book book);

    void updateBook(String isbn, String newTitle, String newAuthor, int newPublicationYear);

    void removeBook(String isbn);

    Optional<Book> findByIsbn(String isbn);

    List<Book> searchByTitle(String titleKeyword);

    List<Book> searchByAuthor(String authorKeyword);

    List<Book> getAllBooks();
}

