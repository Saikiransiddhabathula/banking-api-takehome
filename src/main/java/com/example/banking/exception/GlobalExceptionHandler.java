package com.example.banking.exception;

import com.example.banking.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Bean Validation on @RequestBody DTOs (e.g., @NotNull, @DecimalMin)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.toList());
        return new ResponseEntity<>(new ErrorResponse("Validation Error", details), HttpStatus.BAD_REQUEST);
    }

    // 404 for domain misses (account not found)
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex) {
        return new ResponseEntity<>(new ErrorResponse("Not Found", List.of(ex.getMessage())), HttpStatus.NOT_FOUND);
    }

    // 400 for business rule failure (insufficient funds)
    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ErrorResponse> handleFunds(InsufficientFundsException ex) {
        return new ResponseEntity<>(new ErrorResponse("Insufficient Funds", List.of(ex.getMessage())), HttpStatus.BAD_REQUEST);
    }

    // 400 for bad arguments/state coming from service rules
    @ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex) {
        return new ResponseEntity<>(new ErrorResponse("Bad Request", List.of(ex.getMessage())), HttpStatus.BAD_REQUEST);
    }

    // Fallback: anything unexpected -> 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        return new ResponseEntity<>(new ErrorResponse("Internal Error", List.of(ex.getMessage())), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
