package org.example.service.impl;

import org.example.domain.LoanRecord;
import org.example.domain.Patron;
import org.example.domain.PatronType;
import org.example.event.LibraryEvent;
import org.example.event.LibraryEventPublisher;
import org.example.event.LibraryEventType;
import org.example.repository.PatronRepository;
import org.example.service.LibraryException;
import org.example.service.PatronService;

import java.util.List;
import java.util.Optional;

public class PatronServiceImpl implements PatronService {
    private final PatronRepository patronRepository;
    private final LibraryEventPublisher eventPublisher;

    public PatronServiceImpl(PatronRepository patronRepository, LibraryEventPublisher eventPublisher) {
        this.patronRepository = patronRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void addPatron(Patron patron) {
        if (patronRepository.existsById(patron.getId())) {
            throw new LibraryException("Patron already exists with id: " + patron.getId());
        }
        patronRepository.save(patron);
        eventPublisher.publish(new LibraryEvent(LibraryEventType.PATRON_ADDED, "Added patron: " + patron.getId()));
    }

    @Override
    public void updatePatron(String patronId, String newName, String newEmail, PatronType type) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new LibraryException("Patron not found: " + patronId));
        patron.updateProfile(newName, newEmail, type);
        eventPublisher.publish(new LibraryEvent(LibraryEventType.PATRON_UPDATED, "Updated patron: " + patronId));
    }

    @Override
    public Optional<Patron> findById(String patronId) {
        return patronRepository.findById(patronId);
    }

    @Override
    public List<LoanRecord> getBorrowingHistory(String patronId) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new LibraryException("Patron not found: " + patronId));
        return patron.getBorrowingHistory();
    }
}

