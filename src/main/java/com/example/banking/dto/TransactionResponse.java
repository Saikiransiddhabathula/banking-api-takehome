package com.example.banking.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class TransactionResponse {
    private Long id;
    private Instant timestamp;
    private String type; // DEBIT or CREDIT
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private BigDecimal balanceAfter;

    public TransactionResponse(Long id, Instant timestamp, String type, Long fromAccountId, Long toAccountId, BigDecimal amount, BigDecimal balanceAfter) {
        this.id = id;
        this.timestamp = timestamp;
        this.type = type;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public Long getId() { return id; }
    public Instant getTimestamp() { return timestamp; }
    public String getType() { return type; }
    public Long getFromAccountId() { return fromAccountId; }
    public Long getToAccountId() { return toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
}
