package com.example.banking.repository;

import com.example.banking.model.Transaction;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryTransactionRepository implements TransactionRepository {

    private final List<Transaction> store = new CopyOnWriteArrayList<>();
    private final AtomicLong seq = new AtomicLong(0);

    @Override
    public Transaction save(Transaction tx) {
        store.add(tx);
        return tx;
    }

    @Override
    public List<Transaction> findByAccountId(Long accountId) {
        return store.stream()
                .filter(t -> accountId.equals(t.getFromAccountId()) || accountId.equals(t.getToAccountId()))
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteByAccountId(Long accountId) {
        store.removeIf(t ->
                accountId.equals(t.getFromAccountId()) ||
                accountId.equals(t.getToAccountId()));
    }

    @Override
    public Long nextId() {
        return seq.incrementAndGet();
    }
}
