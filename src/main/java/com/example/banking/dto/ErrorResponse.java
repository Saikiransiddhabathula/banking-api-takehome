package com.example.banking.dto;

import java.time.Instant;
import java.util.List;

public class ErrorResponse {
    private Instant timestamp = Instant.now();
    private String error;
    private List<String> details;

    public ErrorResponse(String error, List<String> details) {
        this.error = error;
        this.details = details;
    }

    public Instant getTimestamp() { return timestamp; }
    public String getError() { return error; }
    public List<String> getDetails() { return details; }
}
