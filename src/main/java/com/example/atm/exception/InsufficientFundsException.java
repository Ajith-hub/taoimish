package com.example.atm.exception;

/**
 * Exception thrown when a withdrawal amount exceeds the account balance.
 */
public class InsufficientFundsException extends RuntimeException {
    
    public InsufficientFundsException(String message) {
        super(message);
    }
}
