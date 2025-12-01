package com.example.atm.config;

import com.example.atm.conversation.ConversationService;
import com.example.atm.conversation.EnglishConversationService;
import com.example.atm.conversation.SpanishConversationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for the ATM application.
 * Configures the ConversationService bean based on the language property.
 */
@Configuration
public class ATMConfiguration {
    
    @Value("${atm.language:english}")
    private String language;
    
    /**
     * Creates a ConversationService bean based on the configured language.
     * Defaults to EnglishConversationService if language is not specified or unrecognized.
     *
     * @return the appropriate ConversationService implementation
     */
    @Bean
    public ConversationService conversationService() {
        if ("spanish".equalsIgnoreCase(language)) {
            return new SpanishConversationService();
        }
        // Default to English
        return new EnglishConversationService();
    }
}
