package com.example.banking.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

public class Account {
    private final Long id;
    private final String name;
    private BigDecimal balance;
    // A per-account lock to prevent race conditions during transfers
    private final ReentrantLock lock = new ReentrantLock();

    public Account(Long id, String name, BigDecimal balance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public ReentrantLock getLock() { return lock; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account)) return false;
        Account account = (Account) o;
        return Objects.equals(id, account.id);
    }

    @Override public int hashCode() { return Objects.hash(id); }
}
