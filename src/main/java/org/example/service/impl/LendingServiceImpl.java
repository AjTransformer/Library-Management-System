package org.example.service.impl;

import org.example.domain.Book;
import org.example.domain.BookStatus;
import org.example.domain.LoanRecord;
import org.example.domain.Patron;
import org.example.event.LibraryEvent;
import org.example.event.LibraryEventPublisher;
import org.example.event.LibraryEventType;
import org.example.policy.LendingPolicyFactory;
import org.example.repository.BookRepository;
import org.example.repository.PatronRepository;
import org.example.service.InventoryService;
import org.example.service.LendingService;
import org.example.service.LibraryException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LendingServiceImpl implements LendingService, InventoryService {
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final LendingPolicyFactory policyFactory;
    private final LibraryEventPublisher eventPublisher;

    private final Map<String, LoanRecord> activeLoansByIsbn;

    public LendingServiceImpl(
            BookRepository bookRepository,
            PatronRepository patronRepository,
            LendingPolicyFactory policyFactory,
            LibraryEventPublisher eventPublisher,
            Map<String, LoanRecord> activeLoansByIsbn
    ) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.policyFactory = policyFactory;
        this.eventPublisher = eventPublisher;
        this.activeLoansByIsbn = activeLoansByIsbn;
    }

    @Override
    public LoanRecord checkoutBook(String patronId, String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new LibraryException("Book not found for ISBN: " + isbn));
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new LibraryException("Patron not found: " + patronId));

        if (activeLoansByIsbn.containsKey(book.getIsbn())) {
            throw new LibraryException("Book is already checked out: " + isbn);
        }

        LocalDate checkoutDate = LocalDate.now();
        LocalDate dueDate = policyFactory.getPolicy(patron).calculateDueDate(patron, book, checkoutDate);
        LoanRecord loanRecord = new LoanRecord(isbn, patronId, checkoutDate, dueDate);
        activeLoansByIsbn.put(isbn, loanRecord);
        patron.addLoanToHistory(loanRecord);

        eventPublisher.publish(new LibraryEvent(
                LibraryEventType.BOOK_CHECKED_OUT,
                "Patron " + patronId + " checked out ISBN " + isbn + " due " + dueDate
        ));

        return loanRecord;
    }

    @Override
    public LoanRecord returnBook(String isbn) {
        LoanRecord loanRecord = activeLoansByIsbn.remove(isbn);
        if (loanRecord == null) {
            throw new LibraryException("Book is not currently borrowed: " + isbn);
        }
        loanRecord.markReturned(LocalDate.now());
        eventPublisher.publish(new LibraryEvent(LibraryEventType.BOOK_RETURNED, "Returned book: " + isbn));
        return loanRecord;
    }

    @Override
    public List<LoanRecord> getActiveLoans() {
        return new ArrayList<>(activeLoansByIsbn.values());
    }

    @Override
    public BookStatus getStatus(String isbn) {
        return activeLoansByIsbn.containsKey(isbn) ? BookStatus.CHECKED_OUT : BookStatus.AVAILABLE;
    }

    @Override
    public List<Book> getAvailableBooks() {
        return bookRepository.findAll().stream()
                .filter(book -> !activeLoansByIsbn.containsKey(book.getIsbn()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> getBorrowedBooks() {
        return bookRepository.findAll().stream()
                .filter(book -> activeLoansByIsbn.containsKey(book.getIsbn()))
                .collect(Collectors.toList());
    }
}

