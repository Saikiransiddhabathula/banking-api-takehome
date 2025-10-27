package com.example.banking.controller;

import com.example.banking.dto.*;
import com.example.banking.service.AccountService;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class BankingController {

    private final AccountService service;

    public BankingController(AccountService service) {
        this.service = service;
    }

    @PostMapping("/accounts")
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest req) {
        AccountResponse resp = service.createAccount(req);
        URI location = URI.create("/api/v1/accounts/" + resp.getId());
        return ResponseEntity.created(location).body(resp);
    }

    @PostMapping("/transfers")
    public TransferDetailsResponse transfer(@Valid @RequestBody TransferRequest req) {
        return service.transfer(req);
    }


    @GetMapping("/accounts/{id}")
    public AccountResponse getAccount(
            @Parameter(description = "Account ID", example = "1001")
            @PathVariable("id") Long id) {
        return service.getAccount(id);
    }

    @GetMapping("/accounts/{id}/transactions")
    public List<TransactionResponse> history(
            @Parameter(description = "Account ID whose transactions to fetch", example = "1001")
            @PathVariable("id") Long id) {
        return service.getTransactions(id);
    }

    @DeleteMapping("/accounts/{id}")
    public ResponseEntity<Map<String, String>> deleteAccount(
            @Parameter(description = "Account ID to delete", example = "1001")
            @PathVariable("id") Long id) {
        service.deleteAccount(id);
        Map<String, String> response = Map.of("message", "Account " + id + " deleted successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
