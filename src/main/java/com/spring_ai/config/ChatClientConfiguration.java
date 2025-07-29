package com.spring_ai.config;

import com.spring_ai.tool.ChatTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfiguration {
    @Value("${ai.chat.system}")
    private String system;

    @Bean
    public ChatClient chatClient(
            OpenAiChatModel model
    ) {
        return ChatClient.builder(model)
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(new InMemoryChatMemory()), // 会话记忆
                        new SimpleLoggerAdvisor() // 会话日志
                )
                .defaultSystem(system)
//                .defaultTools(new ChatTools())
                .build();
    }
}
