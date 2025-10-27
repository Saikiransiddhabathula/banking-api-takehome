package com.example.banking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class TransferDetailsResponse {

    private Long transactionId;
    private BigDecimal amount;
    private Instant timestamp;
    private List<Entry> entries;

    public TransferDetailsResponse(Long transactionId, BigDecimal amount, Instant timestamp, List<Entry> entries) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.timestamp = timestamp;
        this.entries = entries;
    }

    public Long getTransactionId() { return transactionId; }
    public BigDecimal getAmount() { return amount; }
    public Instant getTimestamp() { return timestamp; }
    public List<Entry> getEntries() { return entries; }

    public static class Entry {
        private String type;
        private Long accountId;
        private BigDecimal balanceAfter;

        public Entry(String type, Long accountId, BigDecimal balanceAfter) {
            this.type = type;
            this.accountId = accountId;
            this.balanceAfter = balanceAfter;
        }

        public String getType() { return type; }
        public Long getAccountId() { return accountId; }
        public BigDecimal getBalanceAfter() { return balanceAfter; }
    }
}
