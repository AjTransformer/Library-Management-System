package org.example.domain;

import java.time.LocalDate;
import java.util.Objects;

public class LoanRecord {
    private final String isbn;
    private final String patronId;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public LoanRecord(String isbn, String patronId, LocalDate checkoutDate, LocalDate dueDate) {
        this.isbn = Objects.requireNonNull(isbn, "isbn must not be null");
        this.patronId = Objects.requireNonNull(patronId, "patronId must not be null");
        this.checkoutDate = Objects.requireNonNull(checkoutDate, "checkoutDate must not be null");
        this.dueDate = Objects.requireNonNull(dueDate, "dueDate must not be null");
    }

    public String getIsbn() {
        return isbn;
    }

    public String getPatronId() {
        return patronId;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void markReturned(LocalDate returnedAt) {
        this.returnDate = Objects.requireNonNull(returnedAt, "returnedAt must not be null");
    }

    public boolean isReturned() {
        return returnDate != null;
    }
}

