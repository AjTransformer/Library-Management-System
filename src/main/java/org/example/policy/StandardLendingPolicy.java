package org.example.policy;

import org.example.domain.Book;
import org.example.domain.Patron;

import java.time.LocalDate;

public class StandardLendingPolicy implements LendingPolicyStrategy {
    private static final int LOAN_DAYS = 14;

    @Override
    public LocalDate calculateDueDate(Patron patron, Book book, LocalDate checkoutDate) {
        return checkoutDate.plusDays(LOAN_DAYS);
    }
}

