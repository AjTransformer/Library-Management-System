package org.example.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Patron {
    private final String id;
    private String name;
    private String email;
    private PatronType type;
    private final List<LoanRecord> borrowingHistory = new ArrayList<>();

    public Patron(String id, String name, String email, PatronType type) {
        this.id = requireNotBlank(id, "id");
        this.name = requireNotBlank(name, "name");
        this.email = requireNotBlank(email, "email");
        this.type = Objects.requireNonNull(type, "type must not be null");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public PatronType getType() {
        return type;
    }

    public void updateProfile(String name, String email, PatronType type) {
        this.name = requireNotBlank(name, "name");
        this.email = requireNotBlank(email, "email");
        this.type = Objects.requireNonNull(type, "type must not be null");
    }

    public void addLoanToHistory(LoanRecord loanRecord) {
        borrowingHistory.add(Objects.requireNonNull(loanRecord, "loanRecord must not be null"));
    }

    public List<LoanRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    private String requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
        return value;
    }
}

