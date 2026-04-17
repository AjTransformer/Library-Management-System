package org.example.service;

import org.example.domain.LoanRecord;

import java.util.List;

public interface LendingService {
    LoanRecord checkoutBook(String patronId, String isbn);

    LoanRecord returnBook(String isbn);

    List<LoanRecord> getActiveLoans();
}

