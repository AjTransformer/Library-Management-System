package org.example.service;

import org.example.domain.LoanRecord;
import org.example.domain.Patron;
import org.example.domain.PatronType;

import java.util.List;
import java.util.Optional;

public interface PatronService {
    void addPatron(Patron patron);

    void updatePatron(String patronId, String newName, String newEmail, PatronType type);

    Optional<Patron> findById(String patronId);

    List<LoanRecord> getBorrowingHistory(String patronId);
}

