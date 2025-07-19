package com.spring_ai.service.impl;

import com.spring_ai.service.IChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;


@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements IChatService {
    private final ChatClient chatClient;
    private final DocumentRetriever retriever;

    @Override
    public String chat(String question, Long userId) {
        // 根据问题检索资料
        List<Document> list = retriever.retrieve(Query.builder()
                        .text(question)
                        .build());

        StringBuilder sb = new StringBuilder();

        if (list.size() > 0) {
            sb.append("根据资料:" + "\n");

            for (Document cur : list) {
                sb.append(cur.getText() + ";");
            }
        }

        sb.append("\n回答问题:\n" + question);

        String result = chatClient.prompt()
                .user(sb.toString())
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, userId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .content();

        return result;
    }
}
