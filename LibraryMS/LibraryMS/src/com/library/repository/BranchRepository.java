package com.library.repository;

import com.library.model.Branch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BranchRepository {

    private Map<String, Branch> branches = new HashMap<>();

    public void save(Branch branch) {
        branches.put(branch.getBranchId(), branch);
    }

    public Optional<Branch> findById(String branchId) {
        return Optional.ofNullable(branches.get(branchId));
    }

    public List<Branch> findAll() {
        return new ArrayList<>(branches.values());
    }

    public boolean existsById(String branchId) {
        return branches.containsKey(branchId);
    }

    public int count() {
        return branches.size();
    }
}
