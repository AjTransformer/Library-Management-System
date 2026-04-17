package org.example.service.impl;

import org.example.domain.Book;
import org.example.event.LibraryEvent;
import org.example.event.LibraryEventPublisher;
import org.example.event.LibraryEventType;
import org.example.repository.BookRepository;
import org.example.service.BookCatalogService;
import org.example.service.LibraryException;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class BookCatalogServiceImpl implements BookCatalogService {
    private final BookRepository bookRepository;
    private final LibraryEventPublisher eventPublisher;

    public BookCatalogServiceImpl(BookRepository bookRepository, LibraryEventPublisher eventPublisher) {
        this.bookRepository = bookRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void addBook(Book book) {
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new LibraryException("Book with ISBN " + book.getIsbn() + " already exists");
        }
        bookRepository.save(book);
        eventPublisher.publish(new LibraryEvent(LibraryEventType.BOOK_ADDED, "Added book: " + book.getTitle()));
    }

    @Override
    public void updateBook(String isbn, String newTitle, String newAuthor, int newPublicationYear) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found for ISBN: " + isbn));
        book.updateDetails(newTitle, newAuthor, newPublicationYear);
        eventPublisher.publish(new LibraryEvent(LibraryEventType.BOOK_UPDATED, "Updated book: " + isbn));
    }

    @Override
    public void removeBook(String isbn) {
        if (!bookRepository.existsByIsbn(isbn)) {
            throw new LibraryException("Book not found for ISBN: " + isbn);
        }
        bookRepository.deleteByIsbn(isbn);
        eventPublisher.publish(new LibraryEvent(LibraryEventType.BOOK_REMOVED, "Removed book: " + isbn));
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    @Override
    public List<Book> searchByTitle(String titleKeyword) {
        String keyword = normalize(titleKeyword);
        return bookRepository.findAll().stream()
                .filter(book -> normalize(book.getTitle()).contains(keyword))
                .toList();
    }

    @Override
    public List<Book> searchByAuthor(String authorKeyword) {
        String keyword = normalize(authorKeyword);
        return bookRepository.findAll().stream()
                .filter(book -> normalize(book.getAuthor()).contains(keyword))
                .toList();
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}

