package com.example.banking.repository;

import com.example.banking.model.Transaction;
import java.util.List;

public interface TransactionRepository {

    // Save a transaction entry
    Transaction save(Transaction tx);

    // Find all transactions involving a given account
    List<Transaction> findByAccountId(Long accountId);

    // Delete all transactions related to a given account
    void deleteByAccountId(Long accountId);

    // Generate next transaction ID
    Long nextId();
}
