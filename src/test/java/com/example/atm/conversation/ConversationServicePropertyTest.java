package com.example.atm.conversation;

import net.jqwik.api.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property-based tests for ConversationService implementations using jqwik.
 * Tests universal properties that should hold across all valid inputs.
 */
class ConversationServicePropertyTest {
    
    /**
     * Feature: atm-demo, Property 6: Language consistency within implementation
     * Validates: Requirements 4.2, 4.3
     * 
     * For any Conversation Service implementation, all messages returned should be 
     * in the same language throughout the session.
     */
    @Property(tries = 100)
    void languageConsistencyWithinImplementation(
            @ForAll("conversationServices") ConversationService conversationService,
            @ForAll("amounts") BigDecimal amount,
            @ForAll("balances") BigDecimal balance) {
        
        // Act: Get all messages from the conversation service
        String welcomeMessage = conversationService.getWelcomeMessage();
        String balanceMessage = conversationService.getBalanceMessage(balance);
        String withdrawalMessage = conversationService.getWithdrawalSuccessMessage(amount, balance);
        String depositMessage = conversationService.getDepositSuccessMessage(amount, balance);
        String insufficientFundsMessage = conversationService.getInsufficientFundsMessage();
        String invalidAmountMessage = conversationService.getInvalidAmountMessage();
        String accountNotFoundMessage = conversationService.getAccountNotFoundMessage();
        String errorMessage = conversationService.getErrorMessage();
        
        List<String> allMessages = Arrays.asList(
            welcomeMessage,
            balanceMessage,
            withdrawalMessage,
            depositMessage,
            insufficientFundsMessage,
            invalidAmountMessage,
            accountNotFoundMessage,
            errorMessage
        );
        
        // Assert: Detect the language of the first message and verify all others match
        String detectedLanguage = detectLanguage(welcomeMessage);
        
        for (String message : allMessages) {
            String messageLanguage = detectLanguage(message);
            assertEquals(detectedLanguage, messageLanguage,
                    "All messages should be in the same language. Expected: " + detectedLanguage + 
                    ", but found: " + messageLanguage + " in message: " + message);
        }
        
        // Additional check: Verify no mixing of language-specific keywords
        if ("English".equals(detectedLanguage)) {
            for (String message : allMessages) {
                assertFalse(containsSpanishKeywords(message),
                        "English implementation should not contain Spanish keywords in message: " + message);
            }
        } else if ("Spanish".equals(detectedLanguage)) {
            for (String message : allMessages) {
                assertFalse(containsEnglishKeywords(message),
                        "Spanish implementation should not contain English keywords in message: " + message);
            }
        }
    }
    
    /**
     * Provides ConversationService implementations for property testing.
     */
    @Provide
    Arbitrary<ConversationService> conversationServices() {
        return Arbitraries.of(
            new EnglishConversationService(),
            new SpanishConversationService()
        );
    }
    
    /**
     * Provides valid monetary amounts for property testing.
     */
    @Provide
    Arbitrary<BigDecimal> amounts() {
        return Arbitraries.bigDecimals()
                .between(new BigDecimal("0.01"), new BigDecimal("10000.00"))
                .ofScale(2);
    }
    
    /**
     * Provides valid balance amounts for property testing.
     */
    @Provide
    Arbitrary<BigDecimal> balances() {
        return Arbitraries.bigDecimals()
                .between(BigDecimal.ZERO, new BigDecimal("100000.00"))
                .ofScale(2);
    }
    
    /**
     * Detects the language of a message based on characteristic keywords.
     */
    private String detectLanguage(String message) {
        String lowerMessage = message.toLowerCase();
        
        // English keywords
        Set<String> englishKeywords = new HashSet<>(Arrays.asList(
            "welcome", "atm", "balance", "current", "withdrawal", "successful",
            "deposit", "amount", "new", "insufficient", "funds", "transaction",
            "invalid", "must", "positive", "account", "not", "found", "error",
            "occurred", "please", "try", "again"
        ));
        
        // Spanish keywords
        Set<String> spanishKeywords = new HashSet<>(Arrays.asList(
            "bienvenido", "cajero", "automático", "saldo", "actual", "retiro",
            "exitoso", "depósito", "cantidad", "nuevo", "fondos", "insuficientes",
            "transacción", "inválida", "debe", "ser", "positiva", "cuenta",
            "encontrada", "ocurrió", "error", "favor", "inténtelo"
        ));
        
        int englishMatches = 0;
        int spanishMatches = 0;
        
        for (String keyword : englishKeywords) {
            if (lowerMessage.contains(keyword)) {
                englishMatches++;
            }
        }
        
        for (String keyword : spanishKeywords) {
            if (lowerMessage.contains(keyword)) {
                spanishMatches++;
            }
        }
        
        if (englishMatches > spanishMatches) {
            return "English";
        } else if (spanishMatches > englishMatches) {
            return "Spanish";
        } else {
            // If no clear match, check for specific patterns
            if (lowerMessage.contains("welcome") || lowerMessage.contains("your")) {
                return "English";
            } else if (lowerMessage.contains("¡") || lowerMessage.contains("ó") || lowerMessage.contains("á")) {
                return "Spanish";
            }
            return "Unknown";
        }
    }
    
    /**
     * Checks if a message contains Spanish-specific keywords.
     */
    private boolean containsSpanishKeywords(String message) {
        String lowerMessage = message.toLowerCase();
        List<String> spanishKeywords = Arrays.asList(
            "bienvenido", "cajero", "saldo", "retiro", "exitoso", "depósito",
            "fondos", "insuficientes", "inválida", "cuenta", "encontrada",
            "ocurrió", "favor", "inténtelo"
        );
        
        for (String keyword : spanishKeywords) {
            if (lowerMessage.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Checks if a message contains English-specific keywords.
     * Excludes words that appear in both languages like "error".
     */
    private boolean containsEnglishKeywords(String message) {
        String lowerMessage = message.toLowerCase();
        List<String> englishKeywords = Arrays.asList(
            "welcome", "balance", "withdrawal", "successful", "deposit",
            "insufficient", "funds", "invalid", "account", "found",
            "occurred", "please", "try", "your", "current", "must", "positive"
        );
        
        for (String keyword : englishKeywords) {
            if (lowerMessage.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
