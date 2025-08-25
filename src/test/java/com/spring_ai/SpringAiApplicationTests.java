package com.spring_ai;

import com.spring_ai.domain.Scene;
import com.spring_ai.mapper.SceneMapper;
import com.spring_ai.tool.ChatTools;
import org.apache.pdfbox.multipdf.Splitter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.model.Media;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.util.MimeTypeUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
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
    @Autowired
    private SceneMapper sceneMapper;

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

    @Test
    void testTools() {
        String content = chatClient.prompt()
                .user("我上传图片给你你能不能处理")
                .call()
                .content();

        System.out.println(content);
    }

    @Test
    void testImg() {
        // 文件路径
        List<String> path = List.of(
                "E:\\铁塔一体化图纸\\2025_07_23_鹿寨中渡马安山高铁\\鹿寨县中渡林村南高铁三管塔\\23A12GXLZ0201220-柳州鹿寨中渡六洛隧道北口高铁站9-4基站无线机房_电信_改造_动力配套图.pdf",
                "E:\\铁塔一体化图纸\\2025_07_23_鹿寨中渡马安山高铁\\鹿寨县中渡林村南高铁三管塔\\23A12GXLZ0201220-柳州鹿寨中渡六洛隧道北口高铁站9-4基站无线机房_电信_改造_现场布置图.pdf"
        );
        // media 集合
        List<Media> media = new ArrayList<>();

        try {
            // 处理文件
            for (String p : path) {
                // 当前pdf文档
                PDDocument document = PDDocument.load(new File(p));
                PDFRenderer pdfRenderer = new PDFRenderer(document);

                int n = document.getNumberOfPages();

                // 读取pdf的每一页
                for (int i = 0; i < n; i++) {
                    BufferedImage image = pdfRenderer.renderImageWithDPI(i, 144, ImageType.RGB);
                    System.out.println("第 " + (i + 1) + " 张图纸：长：" + image.getHeight() + "宽：" + image.getWidth());

                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    ImageIO.write(image, "png", out);
                    byte[] arr = out.toByteArray();

                    Resource resource = new ByteArrayResource(arr);

                    media.add(new Media(MimeTypeUtils.IMAGE_PNG, resource));
                }

                document.close();
            }

            UserMessage message = new UserMessage("识别分析一下这些图纸", media);

            String result = chatClient.prompt()
                    .messages(message)
                    .call()
                    .content();

            System.out.println(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testMybatisSave() {
        Scene s = new Scene();

        s.setConversationId(1L);
        s.setScene(List.of("跨河作业", "涉电作业"));
        s.setCategory(List.of("管线类", "设备类"));
        s.setIsPunishment(1);
        s.setIsElectric(1);

        sceneMapper.insert(s);
    }

    @Test
    void testMybatisQuery() {
        List<Scene> scenes = sceneMapper.selectList(null);

        for (Scene scene : scenes) {
            System.out.println(scene);
        }
    }
}
