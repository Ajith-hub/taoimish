package com.example.atm.controller;

import com.example.atm.conversation.ConversationService;
import com.example.atm.exception.AccountNotFoundException;
import com.example.atm.exception.InsufficientFundsException;
import com.example.atm.exception.InvalidAmountException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for ATM controller operations.
 * Handles exceptions and returns appropriate HTTP status codes with error messages.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private final ConversationService conversationService;

    /**
     * Constructor with dependency injection.
     *
     * @param conversationService the conversation service for error messages
     */
    public GlobalExceptionHandler(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    /**
     * Handle AccountNotFoundException.
     *
     * @param ex the exception
     * @return response with error message and 404 status
     */
    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAccountNotFoundException(AccountNotFoundException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Handle InsufficientFundsException.
     *
     * @param ex the exception
     * @return response with error message and 400 status
     */
    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientFundsException(InsufficientFundsException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle InvalidAmountException.
     *
     * @param ex the exception
     * @return response with error message and 400 status
     */
    @ExceptionHandler(InvalidAmountException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidAmountException(InvalidAmountException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle generic exceptions.
     *
     * @param ex the exception
     * @return response with generic error message and 500 status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", conversationService.getErrorMessage());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
