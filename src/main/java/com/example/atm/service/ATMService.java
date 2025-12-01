package com.example.atm.service;

import com.example.atm.conversation.ConversationService;
import com.example.atm.exception.AccountNotFoundException;
import com.example.atm.exception.InsufficientFundsException;
import com.example.atm.exception.InvalidAmountException;
import com.example.atm.model.Account;
import com.example.atm.model.TransactionResult;
import com.example.atm.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Service class for ATM operations.
 * Handles balance inquiries, withdrawals, and deposits.
 */
@Service
public class ATMService {

    private final AccountRepository accountRepository;
    private final ConversationService conversationService;

    /**
     * Constructor with dependency injection.
     *
     * @param accountRepository the account repository
     * @param conversationService the conversation service for messages
     */
    public ATMService(AccountRepository accountRepository, ConversationService conversationService) {
        this.accountRepository = accountRepository;
        this.conversationService = conversationService;
    }

    /**
     * Check the balance of an account.
     *
     * @param accountNumber the account number to check
     * @return the current balance
     * @throws AccountNotFoundException if the account is not found
     */
    public BigDecimal checkBalance(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(conversationService.getAccountNotFoundMessage()));
        return account.getBalance();
    }

    /**
     * Withdraw money from an account.
     *
     * @param accountNumber the account number
     * @param amount the amount to withdraw
     * @return the transaction result
     * @throws AccountNotFoundException if the account is not found
     * @throws InvalidAmountException if the amount is not positive
     * @throws InsufficientFundsException if the account has insufficient funds
     */
    @Transactional
    public TransactionResult withdraw(String accountNumber, BigDecimal amount) {
        // Validate amount is positive
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(conversationService.getInvalidAmountMessage());
        }

        // Retrieve account
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(conversationService.getAccountNotFoundMessage()));

        // Validate sufficient funds
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(conversationService.getInsufficientFundsMessage());
        }

        // Deduct amount and save
        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);

        // Return success result with message
        String message = conversationService.getWithdrawalSuccessMessage(amount, newBalance);
        return new TransactionResult(true, message, newBalance);
    }

    /**
     * Deposit money into an account.
     *
     * @param accountNumber the account number
     * @param amount the amount to deposit
     * @return the transaction result
     * @throws AccountNotFoundException if the account is not found
     * @throws InvalidAmountException if the amount is not positive
     */
    @Transactional
    public TransactionResult deposit(String accountNumber, BigDecimal amount) {
        // Validate amount is positive
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(conversationService.getInvalidAmountMessage());
        }

        // Retrieve account
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(conversationService.getAccountNotFoundMessage()));

        // Add amount and save
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);

        // Return success result with message
        String message = conversationService.getDepositSuccessMessage(amount, newBalance);
        return new TransactionResult(true, message, newBalance);
    }
}
