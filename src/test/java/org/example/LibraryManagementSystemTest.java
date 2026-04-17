package org.example;

import org.example.domain.Book;
import org.example.domain.BookStatus;
import org.example.domain.LoanRecord;
import org.example.domain.Patron;
import org.example.domain.PatronType;
import org.example.event.LibraryEventPublisher;
import org.example.policy.LendingPolicyFactory;
import org.example.repository.BookRepository;
import org.example.repository.PatronRepository;
import org.example.repository.inmemory.InMemoryBookRepository;
import org.example.repository.inmemory.InMemoryPatronRepository;
import org.example.service.BookCatalogService;
import org.example.service.InventoryService;
import org.example.service.LendingService;
import org.example.service.PatronService;
import org.example.service.impl.BookCatalogServiceImpl;
import org.example.service.impl.LendingServiceImpl;
import org.example.service.impl.PatronServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LibraryManagementSystemTest {

    private BookCatalogService bookCatalogService;
    private PatronService patronService;
    private LendingService lendingService;
    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        LibraryEventPublisher eventPublisher = new LibraryEventPublisher();
        BookRepository bookRepository = new InMemoryBookRepository();
        PatronRepository patronRepository = new InMemoryPatronRepository();

        bookCatalogService = new BookCatalogServiceImpl(bookRepository, eventPublisher);
        patronService = new PatronServiceImpl(patronRepository, eventPublisher);

        LendingServiceImpl lending = new LendingServiceImpl(
                bookRepository,
                patronRepository,
                new LendingPolicyFactory(),
                eventPublisher,
                new HashMap<>()
        );

        lendingService = lending;
        inventoryService = lending;

        bookCatalogService.addBook(new Book("111", "Domain-Driven Design", "Eric Evans", 2004));
        bookCatalogService.addBook(new Book("222", "Clean Architecture", "Robert C. Martin", 2017));
        patronService.addPatron(new Patron("P1", "Alice", "alice@example.com", PatronType.STANDARD));
        patronService.addPatron(new Patron("P2", "Bob", "bob@example.com", PatronType.PREMIUM));
    }

    @Test
    void searchByAuthorShouldReturnMatchingBooks() {
        assertEquals(1, bookCatalogService.searchByAuthor("evans").size());
        assertEquals(1, bookCatalogService.searchByTitle("clean").size());
    }

    @Test
    void checkoutAndReturnShouldUpdateInventoryAndHistory() {
        LoanRecord record = lendingService.checkoutBook("P1", "111");
        assertNotNull(record);
        assertEquals(BookStatus.CHECKED_OUT, inventoryService.getStatus("111"));
        assertEquals(1, inventoryService.getBorrowedBooks().size());

        lendingService.returnBook("111");
        assertEquals(BookStatus.AVAILABLE, inventoryService.getStatus("111"));
        assertEquals(1, patronService.getBorrowingHistory("P1").size());
    }

    @Test
    void premiumPatronShouldGetLongerLoanPeriodThanStandard() {
        LoanRecord standardLoan = lendingService.checkoutBook("P1", "111");
        lendingService.returnBook("111");
        LoanRecord premiumLoan = lendingService.checkoutBook("P2", "111");

        long standardDays = standardLoan.getDueDate().toEpochDay() - standardLoan.getCheckoutDate().toEpochDay();
        long premiumDays = premiumLoan.getDueDate().toEpochDay() - premiumLoan.getCheckoutDate().toEpochDay();

        assertEquals(14, standardDays);
        assertEquals(28, premiumDays);
    }
}

