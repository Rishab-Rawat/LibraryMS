package com.library.repository;

import com.library.model.Patron;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PatronRepository {

    private Map<String, Patron> patrons = new HashMap<>();

    public void save(Patron patron) {
        patrons.put(patron.getPatronId(), patron);
    }

    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(patrons.get(patronId));
    }

    public List<Patron> findAll() {
        return new ArrayList<>(patrons.values());
    }

    public boolean remove(String patronId) {
        return patrons.remove(patronId) != null;
    }

    public boolean existsById(String patronId) {
        return patrons.containsKey(patronId);
    }

    public int count() {
        return patrons.size();
    }
}
