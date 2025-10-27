package com.example.banking.model;

import java.math.BigDecimal;
import java.time.Instant;

public class Transaction {
    public enum Type { DEBIT, CREDIT }

    private final Long id;
    private final Instant timestamp;
    private final Long fromAccountId;
    private final Long toAccountId;
    private final BigDecimal amount;
    private final Type type;
    private final BigDecimal balanceAfter;

    public Transaction(Long id, Instant timestamp, Long fromAccountId, Long toAccountId, BigDecimal amount, Type type, BigDecimal balanceAfter) {
        this.id = id;
        this.timestamp = timestamp;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.type = type;
        this.balanceAfter = balanceAfter;
    }

    public Long getId() { return id; }
    public Instant getTimestamp() { return timestamp; }
    public Long getFromAccountId() { return fromAccountId; }
    public Long getToAccountId() { return toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public Type getType() { return type; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
}
