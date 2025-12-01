package com.example.atm.conversation;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * English language implementation of ConversationService.
 * Provides all user-facing messages in English.
 */
public class EnglishConversationService implements ConversationService {
    
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    
    @Override
    public String getWelcomeMessage() {
        return "Welcome to the ATM!";
    }
    
    @Override
    public String getBalanceMessage(BigDecimal balance) {
        return "Your current balance is: " + currencyFormat.format(balance);
    }
    
    @Override
    public String getWithdrawalSuccessMessage(BigDecimal amount, BigDecimal newBalance) {
        return "Withdrawal successful. Amount: " + currencyFormat.format(amount) + 
               ". New balance: " + currencyFormat.format(newBalance);
    }
    
    @Override
    public String getDepositSuccessMessage(BigDecimal amount, BigDecimal newBalance) {
        return "Deposit successful. Amount: " + currencyFormat.format(amount) + 
               ". New balance: " + currencyFormat.format(newBalance);
    }
    
    @Override
    public String getInsufficientFundsMessage() {
        return "Insufficient funds for this transaction.";
    }
    
    @Override
    public String getInvalidAmountMessage() {
        return "Invalid amount. Amount must be positive.";
    }
    
    @Override
    public String getAccountNotFoundMessage() {
        return "Account not found.";
    }
    
    @Override
    public String getErrorMessage() {
        return "An error occurred. Please try again.";
    }
}
