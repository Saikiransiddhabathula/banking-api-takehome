package com.example.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public class CreateAccountRequest {

    private String name;

    @DecimalMin(value = "0.00", inclusive = true, message = "initialBalance must be >= 0")
    private BigDecimal initialBalance;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getInitialBalance() { return initialBalance; }
    public void setInitialBalance(BigDecimal initialBalance) { this.initialBalance = initialBalance; }
}
