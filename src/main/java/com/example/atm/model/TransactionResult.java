package com.example.atm.model;

import java.math.BigDecimal;

public class TransactionResult {
    private final boolean success;
    private final String message;
    private final BigDecimal newBalance;

    public TransactionResult(boolean success, String message, BigDecimal newBalance) {
        this.success = success;
        this.message = message;
        this.newBalance = newBalance;
    }

    public TransactionResult(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.newBalance = null;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public BigDecimal getNewBalance() {
        return newBalance;
    }
}
