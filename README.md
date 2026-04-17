# Library Management System

A Java (Maven) project that demonstrates OOP, SOLID principles, and design patterns through a simple library domain.

## Implemented Features

### Core Requirements
- Book management
  - Add, update, remove books
  - Search books by title, author, ISBN
- Patron management
  - Add and update patrons
  - Track borrowing history per patron
- Lending process
  - Checkout and return books
- Inventory management
  - List available and borrowed books
  - Check current status of a book

### Design Patterns Used
1. **Observer Pattern**
   - `LibraryEventPublisher` notifies `LibraryEventListener` subscribers.
   - `LoggingEventListener` logs important domain events.
2. **Strategy Pattern**
   - `LendingPolicyStrategy` defines due-date rules.
   - `StandardLendingPolicy` and `PremiumLendingPolicy` apply different loan periods.
3. **Factory Pattern** (additional)
   - `LendingPolicyFactory` selects a strategy based on `PatronType`.

## SOLID Highlights
- **Single Responsibility**: domain, repositories, services, and eventing are separated.
- **Open/Closed**: new lending rules can be added by introducing new strategy classes.
- **Liskov Substitution**: policy implementations are interchangeable via `LendingPolicyStrategy`.
- **Interface Segregation**: `BookCatalogService`, `PatronService`, `LendingService`, and `InventoryService` remain focused.
- **Dependency Inversion**: services depend on repository interfaces, not concrete stores.

## Project Structure

- `src/main/java/org/example/domain`: entities and enums
- `src/main/java/org/example/repository`: repository contracts
- `src/main/java/org/example/repository/inmemory`: in-memory implementations
- `src/main/java/org/example/service`: service contracts and exception
- `src/main/java/org/example/service/impl`: service implementations
- `src/main/java/org/example/policy`: lending strategy and factory
- `src/main/java/org/example/event`: observer/event components
- `src/main/java/org/example/Main.java`: runnable demo
- `src/test/java/org/example/LibraryManagementSystemTest.java`: unit tests

## Class Diagram

```mermaid
classDiagram
    class Book {
      -String isbn
      -String title
      -String author
      -int publicationYear
      +updateDetails(...)
    }

    class Patron {
      -String id
      -String name
      -String email
      -PatronType type
      -List~LoanRecord~ borrowingHistory
      +updateProfile(...)
      +addLoanToHistory(...)
    }

    class LoanRecord {
      -String isbn
      -String patronId
      -LocalDate checkoutDate
      -LocalDate dueDate
      -LocalDate returnDate
      +markReturned(...)
    }

    class BookRepository
    class PatronRepository

    class BookCatalogService
    class PatronService
    class LendingService
    class InventoryService

    class BookCatalogServiceImpl
    class PatronServiceImpl
    class LendingServiceImpl

    class LendingPolicyStrategy
    class StandardLendingPolicy
    class PremiumLendingPolicy
    class LendingPolicyFactory

    class LibraryEventPublisher
    class LibraryEventListener
    class LoggingEventListener

    BookCatalogServiceImpl ..|> BookCatalogService
    PatronServiceImpl ..|> PatronService
    LendingServiceImpl ..|> LendingService
    LendingServiceImpl ..|> InventoryService

    BookCatalogServiceImpl --> BookRepository
    PatronServiceImpl --> PatronRepository
    LendingServiceImpl --> BookRepository
    LendingServiceImpl --> PatronRepository

    LendingServiceImpl --> LendingPolicyFactory
    LendingPolicyFactory --> LendingPolicyStrategy
    StandardLendingPolicy ..|> LendingPolicyStrategy
    PremiumLendingPolicy ..|> LendingPolicyStrategy

    LibraryEventPublisher --> LibraryEventListener
    LoggingEventListener ..|> LibraryEventListener

    Patron "1" --> "*" LoanRecord
```

## How to Run

```bash
mvn test
mvn exec:java
```

## Sample Demo Output (shape)
- Logs for book/patron operations and lending events
- Borrowed and available counts
- Patron borrowing history size
- Search result counts

