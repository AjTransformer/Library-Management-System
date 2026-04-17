package org.example;

import org.example.domain.Book;
import org.example.domain.Patron;
import org.example.domain.PatronType;
import org.example.event.LibraryEventPublisher;
import org.example.event.LoggingEventListener;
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

import java.util.HashMap;

public class Main {
    public static void main(String[] args) {
        LibraryEventPublisher eventPublisher = new LibraryEventPublisher();
        eventPublisher.subscribe(new LoggingEventListener());

        BookRepository bookRepository = new InMemoryBookRepository();
        PatronRepository patronRepository = new InMemoryPatronRepository();

        BookCatalogService bookCatalogService = new BookCatalogServiceImpl(bookRepository, eventPublisher);
        PatronService patronService = new PatronServiceImpl(patronRepository, eventPublisher);
        LendingServiceImpl lendingServiceImpl = new LendingServiceImpl(
                bookRepository,
                patronRepository,
                new LendingPolicyFactory(),
                eventPublisher,
                new HashMap<>()
        );
        LendingService lendingService = lendingServiceImpl;
        InventoryService inventoryService = lendingServiceImpl;

        seedData(bookCatalogService, patronService);

        lendingService.checkoutBook("P-001", "9780134685991");
        lendingService.checkoutBook("P-002", "9780596009205");

        System.out.println("Borrowed books count: " + inventoryService.getBorrowedBooks().size());
        System.out.println("Available books count: " + inventoryService.getAvailableBooks().size());

        lendingService.returnBook("9780134685991");

        System.out.println("P-001 history records: " + patronService.getBorrowingHistory("P-001").size());
        System.out.println("Search by author 'martin': " + bookCatalogService.searchByAuthor("martin").size());
    }

    private static void seedData(BookCatalogService bookCatalogService, PatronService patronService) {
        bookCatalogService.addBook(new Book("9780134685991", "Effective Java", "Joshua Bloch", 2018));
        bookCatalogService.addBook(new Book("9780596009205", "Head First Java", "Kathy Sierra", 2005));
        bookCatalogService.addBook(new Book("9780132350884", "Clean Code", "Robert C. Martin", 2008));

        patronService.addPatron(new Patron("P-001", "Alice", "alice@example.com", PatronType.STANDARD));
        patronService.addPatron(new Patron("P-002", "Bob", "bob@example.com", PatronType.PREMIUM));
    }
}