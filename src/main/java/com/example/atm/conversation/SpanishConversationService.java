package com.example.atm.conversation;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Spanish language implementation of ConversationService.
 * Provides all user-facing messages in Spanish.
 */
public class SpanishConversationService implements ConversationService {
    
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));
    
    @Override
    public String getWelcomeMessage() {
        return "¡Bienvenido al cajero automático!";
    }
    
    @Override
    public String getBalanceMessage(BigDecimal balance) {
        return "Su saldo actual es: " + currencyFormat.format(balance);
    }
    
    @Override
    public String getWithdrawalSuccessMessage(BigDecimal amount, BigDecimal newBalance) {
        return "Retiro exitoso. Cantidad: " + currencyFormat.format(amount) + 
               ". Nuevo saldo: " + currencyFormat.format(newBalance);
    }
    
    @Override
    public String getDepositSuccessMessage(BigDecimal amount, BigDecimal newBalance) {
        return "Depósito exitoso. Cantidad: " + currencyFormat.format(amount) + 
               ". Nuevo saldo: " + currencyFormat.format(newBalance);
    }
    
    @Override
    public String getInsufficientFundsMessage() {
        return "Fondos insuficientes para esta transacción.";
    }
    
    @Override
    public String getInvalidAmountMessage() {
        return "Cantidad inválida. La cantidad debe ser positiva.";
    }
    
    @Override
    public String getAccountNotFoundMessage() {
        return "Cuenta no encontrada.";
    }
    
    @Override
    public String getErrorMessage() {
        return "Ocurrió un error. Por favor, inténtelo de nuevo.";
    }
}
