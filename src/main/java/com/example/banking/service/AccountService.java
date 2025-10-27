package com.example.banking.service;

import com.example.banking.dto.AccountResponse;
import com.example.banking.dto.CreateAccountRequest;
import com.example.banking.dto.TransactionResponse;
import com.example.banking.dto.TransferRequest;
import com.example.banking.dto.TransferDetailsResponse;
import com.example.banking.exception.InsufficientFundsException;
import com.example.banking.exception.NotFoundException;
import com.example.banking.model.Account;
import com.example.banking.model.Transaction;
import com.example.banking.repository.AccountRepository;
import com.example.banking.repository.TransactionRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Service
@Validated
public class AccountService {

    private final AccountRepository accountRepo;
    private final TransactionRepository txRepo;

    public AccountService(AccountRepository accountRepo, TransactionRepository txRepo) {
        this.accountRepo = accountRepo;
        this.txRepo = txRepo;
    }

    public AccountResponse createAccount(@Valid CreateAccountRequest req) {
        Long id = accountRepo.nextId();

        BigDecimal initial = (req.getInitialBalance() == null)
                ? BigDecimal.ZERO
                : req.getInitialBalance().setScale(2, RoundingMode.HALF_UP);

        Account acc = new Account(id, req.getName(), initial);
        accountRepo.save(acc);
        return new AccountResponse(acc.getId(), acc.getName(), acc.getBalance());
    }

    public AccountResponse getAccount(Long id) {
        Account acc = accountRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("account " + id + " not found"));
        return new AccountResponse(acc.getId(), acc.getName(), acc.getBalance());
    }

    public TransferDetailsResponse transfer(@Valid TransferRequest req) {
        if (req.getFromAccountId().equals(req.getToAccountId())) {
            throw new IllegalArgumentException("fromAccountId and toAccountId must be different");
        }

        Account from = accountRepo.findById(req.getFromAccountId())
                .orElseThrow(() -> new NotFoundException("account " + req.getFromAccountId() + " not found"));
        Account to = accountRepo.findById(req.getToAccountId())
                .orElseThrow(() -> new NotFoundException("account " + req.getToAccountId() + " not found"));

        BigDecimal amount = req.getAmount().setScale(2, RoundingMode.HALF_UP);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }

        Account first = from.getId() < to.getId() ? from : to;
        Account second = from.getId() < to.getId() ? to : from;

        ReentrantLock lock1 = first.getLock();
        ReentrantLock lock2 = second.getLock();

        lock1.lock();
        try {
            lock2.lock();
            try {
                if (from.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientFundsException("account " + from.getId() + " has insufficient funds");
                }

                from.setBalance(from.getBalance().subtract(amount));
                to.setBalance(to.getBalance().add(amount));

                Long txId = txRepo.nextId();
                Instant now = Instant.now();

                txRepo.save(new Transaction(txId, now, from.getId(), to.getId(), amount,
                        Transaction.Type.DEBIT, from.getBalance()));
                txRepo.save(new Transaction(txId, now, from.getId(), to.getId(), amount,
                        Transaction.Type.CREDIT, to.getBalance()));

                List<TransferDetailsResponse.Entry> entries = List.of(
                        new TransferDetailsResponse.Entry("DEBIT", from.getId(), from.getBalance()),
                        new TransferDetailsResponse.Entry("CREDIT", to.getId(), to.getBalance())
                );

                return new TransferDetailsResponse(txId, amount, now, entries);

            } finally {
                lock2.unlock();
            }
        } finally {
            lock1.unlock();
        }
    }

    public List<TransactionResponse> getTransactions(Long accountId) {
        accountRepo.findById(accountId)
                .orElseThrow(() -> new NotFoundException("account " + accountId + " not found"));

        return txRepo.findByAccountId(accountId).stream()
                .map(t -> new TransactionResponse(
                        t.getId(),
                        t.getTimestamp(),
                        t.getType().name(),
                        t.getFromAccountId(),
                        t.getToAccountId(),
                        t.getAmount(),
                        t.getBalanceAfter()))
                .collect(Collectors.toList());
    }

    public void deleteAccount(Long id) {
        Account account = accountRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("account " + id + " not found"));

        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("Cannot delete account " + id + " with non-zero balance");
        }

        accountRepo.delete(id);
        txRepo.deleteByAccountId(id);
    }
}
