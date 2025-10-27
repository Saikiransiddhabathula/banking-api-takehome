package com.example.banking.repository;

import com.example.banking.model.Account;
import java.util.Optional;

public interface AccountRepository {

    // Save or update an account in the in-memory store
    Account save(Account account);

    // Retrieve an account by ID
    Optional<Account> findById(Long id);

    // Delete an account by ID
    void delete(Long id);

    // Generate the next account ID
    Long nextId();
}
