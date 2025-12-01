package com.example.atm.service;

import com.example.atm.conversation.ConversationService;
import com.example.atm.conversation.EnglishConversationService;
import com.example.atm.model.Account;
import com.example.atm.model.TransactionResult;
import com.example.atm.repository.AccountRepository;
import net.jqwik.api.*;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Property-based tests for ATMService using jqwik.
 * Tests universal properties that should hold across all valid inputs.
 */
class ATMServicePropertyTest {
    
    /**
     * Feature: atm-demo, Property 1: Balance inquiry is read-only
     * Validates: Requirements 1.1, 1.3
     * 
     * For any account, checking the balance should return the current balance without modifying it.
     */
    @Property(tries = 100)
    void balanceInquiryIsReadOnly(
            @ForAll("accountNumbers") String accountNumber,
            @ForAll("accountHolderNames") String accountHolderName,
            @ForAll("balances") BigDecimal balance) {
        
        // Arrange: Create an account with the generated values
        Account account = new Account(accountNumber, accountHolderName, balance);
        BigDecimal originalBalance = account.getBalance();
        
        // Create mock repository
        AccountRepository mockRepository = mock(AccountRepository.class);
        when(mockRepository.findByAccountNumber(accountNumber))
                .thenReturn(Optional.of(account));
        
        // Create conversation service
        ConversationService conversationService = new EnglishConversationService();
        
        // Create ATM service
        ATMService atmService = new ATMService(mockRepository, conversationService);
        
        // Act: Check balance
        BigDecimal returnedBalance = atmService.checkBalance(accountNumber);
        
        // Assert: Balance should be returned correctly and account balance should remain unchanged
        assertEquals(originalBalance, returnedBalance, 
                "Returned balance should match the original balance");
        assertEquals(originalBalance, account.getBalance(), 
                "Account balance should remain unchanged after balance inquiry");
        
        // Verify repository was called to retrieve the account
        verify(mockRepository, times(1)).findByAccountNumber(accountNumber);
        
        // Verify repository save was never called (read-only operation)
        verify(mockRepository, never()).save(any(Account.class));
    }
    
    /**
     * Provides valid account numbers for property testing.
     */
    @Provide
    Arbitrary<String> accountNumbers() {
        return Arbitraries.strings()
                .numeric()
                .ofMinLength(6)
                .ofMaxLength(12);
    }
    
    /**
     * Provides valid account holder names for property testing.
     */
    @Provide
    Arbitrary<String> accountHolderNames() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(2)
                .ofMaxLength(50)
                .map(s -> s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase());
    }
    
    /**
     * Provides valid balance amounts for property testing.
     * Balances must be non-negative as per account constraints.
     */
    @Provide
    Arbitrary<BigDecimal> balances() {
        return Arbitraries.bigDecimals()
                .between(BigDecimal.ZERO, new BigDecimal("1000000.00"))
                .ofScale(2);
    }

    /**
     * Feature: atm-demo, Property 2: Withdrawal deduction correctness
     * Validates: Requirements 2.2, 2.5
     * 
     * For any account with sufficient balance and valid withdrawal amount, 
     * the new balance should equal the old balance minus the withdrawal amount.
     */
    @Property(tries = 100)
    void withdrawalDeductionCorrectness(
            @ForAll("accountNumbers") String accountNumber,
            @ForAll("accountHolderNames") String accountHolderName,
            @ForAll("balances") BigDecimal initialBalance,
            @ForAll("withdrawalAmounts") BigDecimal withdrawalAmount) {
        
        // Assume: withdrawal amount must be less than or equal to balance
        Assume.that(withdrawalAmount.compareTo(initialBalance) <= 0);
        
        // Arrange: Create an account with the generated values
        Account account = new Account(accountNumber, accountHolderName, initialBalance);
        
        // Create mock repository
        AccountRepository mockRepository = mock(AccountRepository.class);
        when(mockRepository.findByAccountNumber(accountNumber))
                .thenReturn(Optional.of(account));
        when(mockRepository.save(any(Account.class)))
                .thenReturn(account);
        
        // Create conversation service
        ConversationService conversationService = new EnglishConversationService();
        
        // Create ATM service
        ATMService atmService = new ATMService(mockRepository, conversationService);
        
        // Act: Withdraw amount
        TransactionResult result = atmService.withdraw(accountNumber, withdrawalAmount);
        
        // Assert: New balance should equal old balance minus withdrawal amount
        BigDecimal expectedBalance = initialBalance.subtract(withdrawalAmount);
        assertEquals(expectedBalance, result.getNewBalance(), 
                "New balance should equal old balance minus withdrawal amount");
        assertEquals(expectedBalance, account.getBalance(), 
                "Account balance should be updated correctly");
        assertTrue(result.isSuccess(), 
                "Transaction should be successful");
        
        // Verify repository interactions
        verify(mockRepository, times(1)).findByAccountNumber(accountNumber);
        verify(mockRepository, times(1)).save(account);
    }

    /**
     * Provides valid withdrawal amounts for property testing.
     * Withdrawal amounts must be positive.
     */
    @Provide
    Arbitrary<BigDecimal> withdrawalAmounts() {
        return Arbitraries.bigDecimals()
                .between(new BigDecimal("0.01"), new BigDecimal("1000000.00"))
                .ofScale(2);
    }

    /**
     * Feature: atm-demo, Property 3: Insufficient funds rejection
     * Validates: Requirements 2.1, 2.3
     * 
     * For any account and withdrawal amount exceeding the account balance, 
     * the withdrawal should be rejected and the balance should remain unchanged.
     */
    @Property(tries = 100)
    void insufficientFundsRejection(
            @ForAll("accountNumbers") String accountNumber,
            @ForAll("accountHolderNames") String accountHolderName,
            @ForAll("balances") BigDecimal initialBalance,
            @ForAll("withdrawalAmounts") BigDecimal withdrawalAmount) {
        
        // Assume: withdrawal amount must exceed balance
        Assume.that(withdrawalAmount.compareTo(initialBalance) > 0);
        
        // Arrange: Create an account with the generated values
        Account account = new Account(accountNumber, accountHolderName, initialBalance);
        BigDecimal originalBalance = account.getBalance();
        
        // Create mock repository
        AccountRepository mockRepository = mock(AccountRepository.class);
        when(mockRepository.findByAccountNumber(accountNumber))
                .thenReturn(Optional.of(account));
        
        // Create conversation service
        ConversationService conversationService = new EnglishConversationService();
        
        // Create ATM service
        ATMService atmService = new ATMService(mockRepository, conversationService);
        
        // Act & Assert: Withdrawal should throw InsufficientFundsException
        assertThrows(com.example.atm.exception.InsufficientFundsException.class, 
                () -> atmService.withdraw(accountNumber, withdrawalAmount),
                "Withdrawal exceeding balance should throw InsufficientFundsException");
        
        // Assert: Balance should remain unchanged
        assertEquals(originalBalance, account.getBalance(), 
                "Account balance should remain unchanged after failed withdrawal");
        
        // Verify repository was called to retrieve the account but not to save
        verify(mockRepository, times(1)).findByAccountNumber(accountNumber);
        verify(mockRepository, never()).save(any(Account.class));
    }

    /**
     * Feature: atm-demo, Property 4: Deposit addition correctness
     * Validates: Requirements 3.1, 3.3
     * 
     * For any account and positive deposit amount, 
     * the new balance should equal the old balance plus the deposit amount.
     */
    @Property(tries = 100)
    void depositAdditionCorrectness(
            @ForAll("accountNumbers") String accountNumber,
            @ForAll("accountHolderNames") String accountHolderName,
            @ForAll("balances") BigDecimal initialBalance,
            @ForAll("depositAmounts") BigDecimal depositAmount) {
        
        // Arrange: Create an account with the generated values
        Account account = new Account(accountNumber, accountHolderName, initialBalance);
        
        // Create mock repository
        AccountRepository mockRepository = mock(AccountRepository.class);
        when(mockRepository.findByAccountNumber(accountNumber))
                .thenReturn(Optional.of(account));
        when(mockRepository.save(any(Account.class)))
                .thenReturn(account);
        
        // Create conversation service
        ConversationService conversationService = new EnglishConversationService();
        
        // Create ATM service
        ATMService atmService = new ATMService(mockRepository, conversationService);
        
        // Act: Deposit amount
        TransactionResult result = atmService.deposit(accountNumber, depositAmount);
        
        // Assert: New balance should equal old balance plus deposit amount
        BigDecimal expectedBalance = initialBalance.add(depositAmount);
        assertEquals(expectedBalance, result.getNewBalance(), 
                "New balance should equal old balance plus deposit amount");
        assertEquals(expectedBalance, account.getBalance(), 
                "Account balance should be updated correctly");
        assertTrue(result.isSuccess(), 
                "Transaction should be successful");
        
        // Verify repository interactions
        verify(mockRepository, times(1)).findByAccountNumber(accountNumber);
        verify(mockRepository, times(1)).save(account);
    }

    /**
     * Provides valid deposit amounts for property testing.
     * Deposit amounts must be positive.
     */
    @Provide
    Arbitrary<BigDecimal> depositAmounts() {
        return Arbitraries.bigDecimals()
                .between(new BigDecimal("0.01"), new BigDecimal("1000000.00"))
                .ofScale(2);
    }

    /**
     * Feature: atm-demo, Property 5: Messages use conversation service
     * Validates: Requirements 1.2, 4.1
     * 
     * For any ATM operation (balance inquiry, withdrawal, deposit, or error), 
     * the system should request user-facing messages from the Conversation Service.
     */
    @Property(tries = 100)
    void messagesUseConversationService(
            @ForAll("accountNumbers") String accountNumber,
            @ForAll("accountHolderNames") String accountHolderName,
            @ForAll("balances") BigDecimal balance,
            @ForAll("depositAmounts") BigDecimal depositAmount) {
        
        // Arrange: Create an account with the generated values
        Account account = new Account(accountNumber, accountHolderName, balance);
        
        // Create mock repository
        AccountRepository mockRepository = mock(AccountRepository.class);
        when(mockRepository.findByAccountNumber(accountNumber))
                .thenReturn(Optional.of(account));
        when(mockRepository.save(any(Account.class)))
                .thenReturn(account);
        
        // Create mock conversation service to verify it's being called
        ConversationService mockConversationService = mock(ConversationService.class);
        when(mockConversationService.getDepositSuccessMessage(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn("Deposit successful");
        when(mockConversationService.getAccountNotFoundMessage())
                .thenReturn("Account not found");
        
        // Create ATM service
        ATMService atmService = new ATMService(mockRepository, mockConversationService);
        
        // Act: Perform a deposit operation
        TransactionResult result = atmService.deposit(accountNumber, depositAmount);
        
        // Assert: Conversation service should have been called for the success message
        verify(mockConversationService, times(1))
                .getDepositSuccessMessage(eq(depositAmount), any(BigDecimal.class));
        
        // Assert: The result message should come from the conversation service
        assertEquals("Deposit successful", result.getMessage(),
                "Transaction result message should come from conversation service");
        
        // Test error case: invalid account
        when(mockRepository.findByAccountNumber("INVALID"))
                .thenReturn(Optional.empty());
        
        // Act & Assert: Error message should also use conversation service
        try {
            atmService.deposit("INVALID", depositAmount);
            fail("Should have thrown AccountNotFoundException");
        } catch (com.example.atm.exception.AccountNotFoundException e) {
            // Verify conversation service was called for error message
            verify(mockConversationService, times(1)).getAccountNotFoundMessage();
        }
    }

    /**
     * Feature: atm-demo, Property 7: Invalid account rejection
     * Validates: Requirements 6.1, 6.3
     * 
     * For any account number that does not exist in the system, 
     * operations should be rejected with an appropriate error message from the Conversation Service.
     */
    @Property(tries = 100)
    void invalidAccountRejection(
            @ForAll("accountNumbers") String invalidAccountNumber,
            @ForAll("depositAmounts") BigDecimal amount) {
        
        // Arrange: Create mock repository that returns empty for any account
        AccountRepository mockRepository = mock(AccountRepository.class);
        when(mockRepository.findByAccountNumber(invalidAccountNumber))
                .thenReturn(Optional.empty());
        
        // Create conversation service
        ConversationService conversationService = new EnglishConversationService();
        
        // Create ATM service
        ATMService atmService = new ATMService(mockRepository, conversationService);
        
        // Act & Assert: Balance inquiry should throw AccountNotFoundException
        assertThrows(com.example.atm.exception.AccountNotFoundException.class,
                () -> atmService.checkBalance(invalidAccountNumber),
                "Balance inquiry for invalid account should throw AccountNotFoundException");
        
        // Act & Assert: Withdrawal should throw AccountNotFoundException
        assertThrows(com.example.atm.exception.AccountNotFoundException.class,
                () -> atmService.withdraw(invalidAccountNumber, amount),
                "Withdrawal for invalid account should throw AccountNotFoundException");
        
        // Act & Assert: Deposit should throw AccountNotFoundException
        assertThrows(com.example.atm.exception.AccountNotFoundException.class,
                () -> atmService.deposit(invalidAccountNumber, amount),
                "Deposit for invalid account should throw AccountNotFoundException");
        
        // Verify repository was called to find the account (3 times for 3 operations)
        verify(mockRepository, times(3)).findByAccountNumber(invalidAccountNumber);
        
        // Verify repository save was never called
        verify(mockRepository, never()).save(any(Account.class));
    }

    /**
     * Feature: atm-demo, Property 8: Valid account operations succeed
     * Validates: Requirements 6.2, 6.4
     * 
     * For any valid account number, the system should allow balance inquiry, 
     * withdrawal (with sufficient funds), and deposit operations to complete successfully.
     */
    @Property(tries = 100)
    void validAccountOperationsSucceed(
            @ForAll("accountNumbers") String accountNumber,
            @ForAll("accountHolderNames") String accountHolderName,
            @ForAll("balances") BigDecimal balance,
            @ForAll("depositAmounts") BigDecimal depositAmount,
            @ForAll("withdrawalAmounts") BigDecimal withdrawalAmount) {
        
        // Assume: withdrawal amount must be less than or equal to balance
        Assume.that(withdrawalAmount.compareTo(balance) <= 0);
        
        // Arrange: Create an account with the generated values
        Account account = new Account(accountNumber, accountHolderName, balance);
        
        // Create mock repository
        AccountRepository mockRepository = mock(AccountRepository.class);
        when(mockRepository.findByAccountNumber(accountNumber))
                .thenReturn(Optional.of(account));
        when(mockRepository.save(any(Account.class)))
                .thenReturn(account);
        
        // Create conversation service
        ConversationService conversationService = new EnglishConversationService();
        
        // Create ATM service
        ATMService atmService = new ATMService(mockRepository, conversationService);
        
        // Act & Assert: Balance inquiry should succeed
        BigDecimal retrievedBalance = atmService.checkBalance(accountNumber);
        assertEquals(balance, retrievedBalance, 
                "Balance inquiry should return the correct balance");
        
        // Act & Assert: Deposit should succeed
        TransactionResult depositResult = atmService.deposit(accountNumber, depositAmount);
        assertTrue(depositResult.isSuccess(), 
                "Deposit operation should succeed for valid account");
        assertNotNull(depositResult.getNewBalance(), 
                "Deposit result should include new balance");
        
        // Reset account balance for withdrawal test
        account.setBalance(balance);
        
        // Act & Assert: Withdrawal with sufficient funds should succeed
        TransactionResult withdrawalResult = atmService.withdraw(accountNumber, withdrawalAmount);
        assertTrue(withdrawalResult.isSuccess(), 
                "Withdrawal operation should succeed for valid account with sufficient funds");
        assertNotNull(withdrawalResult.getNewBalance(), 
                "Withdrawal result should include new balance");
        
        // Verify repository interactions
        verify(mockRepository, atLeast(3)).findByAccountNumber(accountNumber);
        verify(mockRepository, times(2)).save(account); // Once for deposit, once for withdrawal
    }

    /**
     * Feature: atm-demo, Property 9: Error handling preserves balance integrity
     * Validates: Requirements 7.2, 7.3
     * 
     * For any error condition (invalid amount, insufficient funds, invalid account), 
     * the account balance should remain unchanged after the error.
     */
    @Property(tries = 100)
    void errorHandlingPreservesBalanceIntegrity(
            @ForAll("accountNumbers") String accountNumber,
            @ForAll("accountHolderNames") String accountHolderName,
            @ForAll("balances") BigDecimal balance,
            @ForAll("withdrawalAmounts") BigDecimal excessiveAmount) {
        
        // Assume: withdrawal amount must exceed balance to trigger insufficient funds error
        Assume.that(excessiveAmount.compareTo(balance) > 0);
        
        // Arrange: Create an account with the generated values
        Account account = new Account(accountNumber, accountHolderName, balance);
        BigDecimal originalBalance = account.getBalance();
        
        // Create mock repository
        AccountRepository mockRepository = mock(AccountRepository.class);
        when(mockRepository.findByAccountNumber(accountNumber))
                .thenReturn(Optional.of(account));
        
        // Create conversation service
        ConversationService conversationService = new EnglishConversationService();
        
        // Create ATM service
        ATMService atmService = new ATMService(mockRepository, conversationService);
        
        // Test 1: Insufficient funds error should preserve balance
        try {
            atmService.withdraw(accountNumber, excessiveAmount);
            fail("Should have thrown InsufficientFundsException");
        } catch (com.example.atm.exception.InsufficientFundsException e) {
            // Expected exception
        }
        assertEquals(originalBalance, account.getBalance(), 
                "Balance should remain unchanged after insufficient funds error");
        
        // Test 2: Invalid amount error should preserve balance
        try {
            atmService.withdraw(accountNumber, BigDecimal.ZERO);
            fail("Should have thrown InvalidAmountException");
        } catch (com.example.atm.exception.InvalidAmountException e) {
            // Expected exception
        }
        assertEquals(originalBalance, account.getBalance(), 
                "Balance should remain unchanged after invalid amount error");
        
        // Test 3: Invalid amount (negative) error should preserve balance
        try {
            atmService.deposit(accountNumber, new BigDecimal("-10.00"));
            fail("Should have thrown InvalidAmountException");
        } catch (com.example.atm.exception.InvalidAmountException e) {
            // Expected exception
        }
        assertEquals(originalBalance, account.getBalance(), 
                "Balance should remain unchanged after negative amount error");
        
        // Test 4: Account not found error (different account number)
        when(mockRepository.findByAccountNumber("INVALID"))
                .thenReturn(Optional.empty());
        try {
            atmService.checkBalance("INVALID");
            fail("Should have thrown AccountNotFoundException");
        } catch (com.example.atm.exception.AccountNotFoundException e) {
            // Expected exception
        }
        // Original account balance should still be unchanged
        assertEquals(originalBalance, account.getBalance(), 
                "Balance should remain unchanged after account not found error");
        
        // Verify repository save was never called (no balance changes persisted)
        verify(mockRepository, never()).save(any(Account.class));
    }
}
