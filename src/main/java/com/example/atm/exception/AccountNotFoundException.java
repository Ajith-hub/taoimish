package com.example.atm.exception;

/**
 * Exception thrown when an account is not found in the system.
 */
public class AccountNotFoundException extends RuntimeException {
    
    public AccountNotFoundException(String message) {
        super(message);
    }
}
