package com.spring_ai.domain.memory;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spring_ai.domain.Memory;
import com.spring_ai.mapper.ChatMemoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JdbcChatMemory implements ChatMemory {
    private final ChatMemoryMapper mapper;

    @Override
    public void add(String conversationId, Message message) {

        mapper.insert(initiate(conversationId, message));
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        List<Memory> list = new ArrayList<>();

        for (Message cur : messages) {
            list.add(initiate(conversationId, cur));
        }

        mapper.insert(list);
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        Page<Memory> page = new Page<>(1, lastN);

        // 分页查询
        page = mapper.selectPage(page, new LambdaQueryWrapper<Memory>()
                .eq(Memory::getConversationId, conversationId)
                .orderByDesc(Memory::getCreateTime)
        );

        // 查询结果
        List<Memory> memories = page.getRecords();

        List<Message> messages = new ArrayList<>();

        for (Memory memory : memories) {
            String type = memory.getType();

            switch (type) {
                case "user" -> messages.add(new UserMessage(memory.getContent()));
                case "assistant" -> messages.add(new AssistantMessage(memory.getContent()));
                case "system" -> messages.add(new SystemMessage(memory.getContent()));
                default -> throw new IllegalArgumentException("未知类型：" + type);
            }
        }

        return messages;
    }

    @Override
    public void clear(String conversationId) {
        mapper.delete(
                new LambdaQueryWrapper<Memory>()
                        .eq(Memory::getConversationId, conversationId)
        );
    }

    private Memory initiate(String conversationId, Message message) {
        return Memory.builder()
                .conversationId(conversationId) // 会话 id
                .type(message.getMessageType().getValue()) // 会话类型
                .content(message.getText()) // 会话内容
                .createTime(LocalDateTime.now()) // 当前时间
                .build();
    }
}
