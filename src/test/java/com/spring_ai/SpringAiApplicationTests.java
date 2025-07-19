package com.spring_ai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
class SpringAiApplicationTests {
    @Autowired
    private ChatClient chatClient;
    @Autowired
    private VectorStore vectorStore;
    @Autowired
    private DocumentRetriever documentRetriever;
    @Autowired
    private EmbeddingModel embeddingModel;

    @Test
    void testVectorStore() {
        List<float[]> list = embeddingModel.embed(List.of("你好", "你好，我是xxx"));

        for (float[] cur : list)
            System.out.println(Arrays.toString(cur));
    }

    @Test
    void testDocumentRetriever() {
        String text = "Java 框架推荐";

        Query query = Query.builder()
                .text(text)
                .build();

        // 利用大语言模型将对话历史和后续查询压缩为捕获对话本质的独立查询
        QueryTransformer queryTransformer = CompressionQueryTransformer.builder()
                .chatClientBuilder(chatClient.mutate())
                .build();

        query = queryTransformer.transform(query);
        System.out.println(query.text());

        // 利用大语言模型重写用户查询，从而在查询向量数据库或搜索引擎等目标系统时获得更好结果
        queryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(chatClient.mutate())
                .build();

        query = queryTransformer.transform(query);
        System.out.println(query.text());

        // 利用大语言模型将查询翻译为目标语言（需与生成文档嵌入的嵌入模型支持的语言匹配）。若查询已是目标语言则原样返回，若语言未知同样不作修改
//        queryTransformer = TranslationQueryTransformer.builder()
//                .chatClientBuilder(chatClient.mutate())
//                .build();
//
//        query = queryTransformer.transform(query);

        List<Document> list = documentRetriever.retrieve(query);
        for (Document document : list) {
            System.out.println(document.toString());
        }

        String prompt = "基于以下知识：" + list + "\n请回答" + query.text();

        String result = chatClient.prompt(prompt).call().content();

        System.out.println(result);
    }

    // 文档嵌入
    @Test
    void testRedisStack() {
        List<Document> list = List.of(
                new Document("Spring Boot"),
                new Document("MyBatis"),
                new Document("Spring Cloud"),
                new Document("Spring AI")
        );

        vectorStore.add(list);
    }

    // 文档查询
    @Test
    void testGet() {
        List<Document> list = vectorStore.similaritySearch("Spring");

        for (Document document : list) {
            System.out.println(document);
        }
    }
}
