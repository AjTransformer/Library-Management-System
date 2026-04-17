package org.example.service;

import org.example.domain.Book;
import org.example.domain.BookStatus;

import java.util.List;

public interface InventoryService {
    BookStatus getStatus(String isbn);

    List<Book> getAvailableBooks();

    List<Book> getBorrowedBooks();
}

