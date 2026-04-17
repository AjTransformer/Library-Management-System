package org.example.repository.inmemory;

import org.example.domain.Patron;
import org.example.repository.PatronRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryPatronRepository implements PatronRepository {
    private final Map<String, Patron> patronsById = new HashMap<>();

    @Override
    public void save(Patron patron) {
        patronsById.put(patron.getId(), patron);
    }

    @Override
    public Optional<Patron> findById(String id) {
        return Optional.ofNullable(patronsById.get(id));
    }

    @Override
    public List<Patron> findAll() {
        return new ArrayList<>(patronsById.values());
    }

    @Override
    public boolean existsById(String id) {
        return patronsById.containsKey(id);
    }
}

