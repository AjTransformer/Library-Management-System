package org.example.repository.inmemory;

import org.example.domain.Book;
import org.example.repository.BookRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryBookRepository implements BookRepository {
    private final Map<String, Book> booksByIsbn = new HashMap<>();

    @Override
    public void save(Book book) {
        booksByIsbn.put(book.getIsbn(), book);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(booksByIsbn.get(isbn));
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(booksByIsbn.values());
    }

    @Override
    public void deleteByIsbn(String isbn) {
        booksByIsbn.remove(isbn);
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        return booksByIsbn.containsKey(isbn);
    }
}

