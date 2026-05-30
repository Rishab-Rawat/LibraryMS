package com.library.repository;

import com.library.model.LendingRecord;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class LendingRepository {

    private Map<String, LendingRecord> records = new HashMap<>();

    public void save(LendingRecord record) {
        records.put(record.getRecordId(), record);
    }

    public Optional<LendingRecord> findById(String recordId) {
        return Optional.ofNullable(records.get(recordId));
    }

    public List<LendingRecord> findAll() {
        return new ArrayList<>(records.values());
    }

    public List<LendingRecord> findByPatronId(String patronId) {
        List<LendingRecord> result = new ArrayList<>();
        for (LendingRecord record : records.values()) {
            if (record.getPatronId().equals(patronId)) {
                result.add(record);
            }
        }
        return result;
    }

    public List<LendingRecord> findOverdue() {
        List<LendingRecord> result = new ArrayList<>();
        for (LendingRecord record : records.values()) {
            if (record.isOverdue()) {
                result.add(record);
            }
        }
        return result;
    }

    public Optional<LendingRecord> findActiveByPatronAndIsbn(String patronId, String isbn) {
        for (LendingRecord record : records.values()) {
            if (record.getPatronId().equals(patronId)
                    && record.getIsbn().equals(isbn)
                    && !record.isReturned()) {
                return Optional.of(record);
            }
        }
        return Optional.empty();
    }

    public int count() {
        return records.size();
    }
}
