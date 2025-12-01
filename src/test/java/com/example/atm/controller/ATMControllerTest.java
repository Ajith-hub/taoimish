package com.example.atm.controller;

import com.example.atm.conversation.ConversationService;
import com.example.atm.exception.AccountNotFoundException;
import com.example.atm.exception.InsufficientFundsException;
import com.example.atm.exception.InvalidAmountException;
import com.example.atm.model.TransactionResult;
import com.example.atm.service.ATMService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for ATMController.
 * Tests successful operations, error responses, and HTTP status codes.
 */
@WebMvcTest(ATMController.class)
class ATMControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ATMService atmService;

    @MockBean
    private ConversationService conversationService;

    @Test
    void testCheckBalance_Success() throws Exception {
        // Arrange
        String accountNumber = "12345";
        BigDecimal balance = new BigDecimal("1000.00");
        when(atmService.checkBalance(accountNumber)).thenReturn(balance);
        when(conversationService.getBalanceMessage(balance)).thenReturn("Your balance is $1000.00");

        // Act & Assert
        mockMvc.perform(get("/api/atm/balance/{accountNumber}", accountNumber))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.message").value("Your balance is $1000.00"));
    }

    @Test
    void testCheckBalance_AccountNotFound() throws Exception {
        // Arrange
        String accountNumber = "99999";
        when(atmService.checkBalance(accountNumber))
                .thenThrow(new AccountNotFoundException("Account not found"));

        // Act & Assert
        mockMvc.perform(get("/api/atm/balance/{accountNumber}", accountNumber))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Account not found"));
    }

    @Test
    void testWithdraw_Success() throws Exception {
        // Arrange
        String accountNumber = "12345";
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal newBalance = new BigDecimal("900.00");
        TransactionResult result = new TransactionResult(true, "Withdrawal successful", newBalance);
        
        when(atmService.withdraw(accountNumber, amount)).thenReturn(result);

        // Act & Assert
        mockMvc.perform(post("/api/atm/withdraw")
                        .param("accountNumber", accountNumber)
                        .param("amount", amount.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Withdrawal successful"))
                .andExpect(jsonPath("$.newBalance").value(900.00));
    }

    @Test
    void testWithdraw_InsufficientFunds() throws Exception {
        // Arrange
        String accountNumber = "12345";
        BigDecimal amount = new BigDecimal("2000.00");
        when(atmService.withdraw(accountNumber, amount))
                .thenThrow(new InsufficientFundsException("Insufficient funds"));

        // Act & Assert
        mockMvc.perform(post("/api/atm/withdraw")
                        .param("accountNumber", accountNumber)
                        .param("amount", amount.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Insufficient funds"));
    }

    @Test
    void testWithdraw_InvalidAmount() throws Exception {
        // Arrange
        String accountNumber = "12345";
        BigDecimal amount = new BigDecimal("-50.00");
        when(atmService.withdraw(accountNumber, amount))
                .thenThrow(new InvalidAmountException("Invalid amount"));

        // Act & Assert
        mockMvc.perform(post("/api/atm/withdraw")
                        .param("accountNumber", accountNumber)
                        .param("amount", amount.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid amount"));
    }

    @Test
    void testWithdraw_AccountNotFound() throws Exception {
        // Arrange
        String accountNumber = "99999";
        BigDecimal amount = new BigDecimal("100.00");
        when(atmService.withdraw(accountNumber, amount))
                .thenThrow(new AccountNotFoundException("Account not found"));

        // Act & Assert
        mockMvc.perform(post("/api/atm/withdraw")
                        .param("accountNumber", accountNumber)
                        .param("amount", amount.toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Account not found"));
    }

    @Test
    void testDeposit_Success() throws Exception {
        // Arrange
        String accountNumber = "12345";
        BigDecimal amount = new BigDecimal("500.00");
        BigDecimal newBalance = new BigDecimal("1500.00");
        TransactionResult result = new TransactionResult(true, "Deposit successful", newBalance);
        
        when(atmService.deposit(accountNumber, amount)).thenReturn(result);

        // Act & Assert
        mockMvc.perform(post("/api/atm/deposit")
                        .param("accountNumber", accountNumber)
                        .param("amount", amount.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Deposit successful"))
                .andExpect(jsonPath("$.newBalance").value(1500.00));
    }

    @Test
    void testDeposit_InvalidAmount() throws Exception {
        // Arrange
        String accountNumber = "12345";
        BigDecimal amount = new BigDecimal("0.00");
        when(atmService.deposit(accountNumber, amount))
                .thenThrow(new InvalidAmountException("Invalid amount"));

        // Act & Assert
        mockMvc.perform(post("/api/atm/deposit")
                        .param("accountNumber", accountNumber)
                        .param("amount", amount.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid amount"));
    }

    @Test
    void testDeposit_AccountNotFound() throws Exception {
        // Arrange
        String accountNumber = "99999";
        BigDecimal amount = new BigDecimal("100.00");
        when(atmService.deposit(accountNumber, amount))
                .thenThrow(new AccountNotFoundException("Account not found"));

        // Act & Assert
        mockMvc.perform(post("/api/atm/deposit")
                        .param("accountNumber", accountNumber)
                        .param("amount", amount.toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Account not found"));
    }

    @Test
    void testGenericException_ReturnsInternalServerError() throws Exception {
        // Arrange
        String accountNumber = "12345";
        when(atmService.checkBalance(accountNumber))
                .thenThrow(new RuntimeException("Unexpected error"));
        when(conversationService.getErrorMessage()).thenReturn("An error occurred");

        // Act & Assert
        mockMvc.perform(get("/api/atm/balance/{accountNumber}", accountNumber))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("An error occurred"));
    }
}
