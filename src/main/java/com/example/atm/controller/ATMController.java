package com.example.atm.controller;

import com.example.atm.conversation.ConversationService;
import com.example.atm.service.ATMService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for ATM operations.
 * Provides endpoints for balance inquiry, withdrawals, and deposits.
 */
@RestController
@RequestMapping("/api/atm")
public class ATMController {

    private final ATMService atmService;
    private final ConversationService conversationService;

    /**
     * Constructor with dependency injection.
     *
     * @param atmService the ATM service
     * @param conversationService the conversation service for messages
     */
    public ATMController(ATMService atmService, ConversationService conversationService) {
        this.atmService = atmService;
        this.conversationService = conversationService;
    }

    /**
     * Check the balance of an account.
     *
     * @param accountNumber the account number
     * @return response with balance and message
     */
    @GetMapping("/balance/{accountNumber}")
    public ResponseEntity<Map<String, Object>> checkBalance(@PathVariable String accountNumber) {
        BigDecimal balance = atmService.checkBalance(accountNumber);
        String message = conversationService.getBalanceMessage(balance);
        
        Map<String, Object> response = new HashMap<>();
        response.put("balance", balance);
        response.put("message", message);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Withdraw money from an account.
     *
     * @param accountNumber the account number
     * @param amount the amount to withdraw
     * @return response with transaction result
     */
    @PostMapping("/withdraw")
    public ResponseEntity<Map<String, Object>> withdraw(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        var result = atmService.withdraw(accountNumber, amount);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result.isSuccess());
        response.put("message", result.getMessage());
        response.put("newBalance", result.getNewBalance());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Deposit money into an account.
     *
     * @param accountNumber the account number
     * @param amount the amount to deposit
     * @return response with transaction result
     */
    @PostMapping("/deposit")
    public ResponseEntity<Map<String, Object>> deposit(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        var result = atmService.deposit(accountNumber, amount);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result.isSuccess());
        response.put("message", result.getMessage());
        response.put("newBalance", result.getNewBalance());
        
        return ResponseEntity.ok(response);
    }
}
