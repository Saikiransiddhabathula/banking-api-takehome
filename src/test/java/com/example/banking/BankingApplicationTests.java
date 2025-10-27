package com.example.banking;

import com.example.banking.dto.AccountResponse;
import com.example.banking.dto.CreateAccountRequest;
import com.example.banking.dto.TransferDetailsResponse;
import com.example.banking.dto.TransferDetailsResponse.Entry;
import com.example.banking.dto.TransferRequest;
import com.example.banking.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BankingApplicationTests {

    @Autowired
    private AccountService service;

    @Test
    void happyPathTransfer() {
        // Create Alice with 100.00
        CreateAccountRequest a = new CreateAccountRequest();
        a.setName("Alice");
        a.setInitialBalance(new BigDecimal("100.00"));
        AccountResponse aResp = service.createAccount(a);

        // Create Bob with 50.00
        CreateAccountRequest b = new CreateAccountRequest();
        b.setName("Bob");
        b.setInitialBalance(new BigDecimal("50.00"));
        AccountResponse bResp = service.createAccount(b);

        // Transfer 25.50 from Alice -> Bob
        TransferRequest tr = new TransferRequest();
        tr.setFromAccountId(aResp.getId());
        tr.setToAccountId(bResp.getId());
        tr.setAmount(new BigDecimal("25.50"));

        TransferDetailsResponse tx = service.transfer(tr);

        assertNotNull(tx.getTransactionId());
        assertEquals(new BigDecimal("25.50"), tx.getAmount());
        assertNotNull(tx.getTimestamp());
        List<Entry> entries = tx.getEntries();
        assertEquals(2, entries.size(), "Should have DEBIT and CREDIT entries");

        Entry debit = entries.stream()
                .filter(e -> "DEBIT".equals(e.getType()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("DEBIT entry missing"));

        Entry credit = entries.stream()
                .filter(e -> "CREDIT".equals(e.getType()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("CREDIT entry missing"));

        assertEquals(aResp.getId(), debit.getAccountId());
        assertEquals(0, debit.getBalanceAfter().compareTo(new BigDecimal("74.50")),
                "Alice balanceAfter should be 74.50");

        assertEquals(bResp.getId(), credit.getAccountId());
        assertEquals(0, credit.getBalanceAfter().compareTo(new BigDecimal("75.50")),
                "Bob balanceAfter should be 75.50");


        AccountResponse aliceNow = service.getAccount(aResp.getId());
        AccountResponse bobNow = service.getAccount(bResp.getId());
        assertEquals(0, aliceNow.getBalance().compareTo(new BigDecimal("74.50")));
        assertEquals(0, bobNow.getBalance().compareTo(new BigDecimal("75.50")));
    }
}
