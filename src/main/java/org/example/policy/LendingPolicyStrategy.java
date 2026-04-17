package org.example.policy;

import org.example.domain.Book;
import org.example.domain.Patron;

import java.time.LocalDate;

public interface LendingPolicyStrategy {
    LocalDate calculateDueDate(Patron patron, Book book, LocalDate checkoutDate);
}

