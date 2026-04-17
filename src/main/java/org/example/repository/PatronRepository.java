package org.example.repository;

import org.example.domain.Patron;

import java.util.List;
import java.util.Optional;

public interface PatronRepository {
    void save(Patron patron);

    Optional<Patron> findById(String id);

    List<Patron> findAll();

    boolean existsById(String id);
}

