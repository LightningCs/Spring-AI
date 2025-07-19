package com.spring_ai.config;

import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DocumentRetrieverConfiguration {
    @Value("${ai.retriever.similarityThreshold}")
    private Double threshold;
    @Value("${ai.retriever.topK}")
    private Integer topK;

    @Bean
    public DocumentRetriever documentRetriever(VectorStore vectorStore) {
        VectorStoreDocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
                                                                            .vectorStore(vectorStore)
                                                                            .similarityThreshold(threshold)
                                                                            .topK(topK)
                                                                            .build();

        return retriever;
    }
}
