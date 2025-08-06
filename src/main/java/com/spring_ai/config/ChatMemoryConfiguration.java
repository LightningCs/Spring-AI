package com.spring_ai.config;

import com.spring_ai.domain.memory.JdbcChatMemory;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatMemoryConfiguration {

    @Bean
    public ChatMemory chatMemory(JdbcChatMemory jdbcChatMemory) {
        return jdbcChatMemory;
    }
}
