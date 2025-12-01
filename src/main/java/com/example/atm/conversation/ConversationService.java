package com.example.atm.conversation;

import java.math.BigDecimal;

/**
 * Interface for providing language-specific messages to users.
 * Implementations of this interface provide messages in different languages.
 */
public interface ConversationService {
    
    /**
     * Get a welcome message for the user.
     *
     * @return the welcome message
     */
    String getWelcomeMessage();
    
    /**
     * Get a message displaying the account balance.
     *
     * @param balance the current account balance
     * @return the balance message
     */
    String getBalanceMessage(BigDecimal balance);
    
    /**
     * Get a success message for a withdrawal operation.
     *
     * @param amount the withdrawal amount
     * @param newBalance the new account balance after withdrawal
     * @return the withdrawal success message
     */
    String getWithdrawalSuccessMessage(BigDecimal amount, BigDecimal newBalance);
    
    /**
     * Get a success message for a deposit operation.
     *
     * @param amount the deposit amount
     * @param newBalance the new account balance after deposit
     * @return the deposit success message
     */
    String getDepositSuccessMessage(BigDecimal amount, BigDecimal newBalance);
    
    /**
     * Get an error message for insufficient funds.
     *
     * @return the insufficient funds message
     */
    String getInsufficientFundsMessage();
    
    /**
     * Get an error message for invalid amount.
     *
     * @return the invalid amount message
     */
    String getInvalidAmountMessage();
    
    /**
     * Get an error message for account not found.
     *
     * @return the account not found message
     */
    String getAccountNotFoundMessage();
    
    /**
     * Get a generic error message.
     *
     * @return the generic error message
     */
    String getErrorMessage();
}
