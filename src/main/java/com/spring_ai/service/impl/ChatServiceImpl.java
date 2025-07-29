package com.spring_ai.service.impl;

import com.spring_ai.service.IChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.model.Media;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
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
    public String chatQuestion(String question, Long userId) {
        // 根据问题检索资料
//        List<Document> list = retriever.retrieve(Query.builder()
//                        .text(question)
//                        .build());
//
//        StringBuilder sb = new StringBuilder();
//
//        if (list.size() > 0) {
//            sb.append("根据资料:" + "\n");
//
//            for (Document cur : list) {
//                sb.append(cur.getText() + ";");
//            }
//        }
//
//        sb.append("\n回答问题:\n" + question);

        String result = chatClient.prompt()
//                .user(sb.toString())
                .user(question)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, userId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .content();

        return result;
    }

    @Override
    public String chatPDF(String question, MultipartFile file, Long userId) {
        List<Media> media = new ArrayList<>();

        try {
            PDDocument document = PDDocument.load(file.getResource().getFile());
            PDFRenderer pdfRenderer = new PDFRenderer(document);

            for (int i = 0; i < document.getNumberOfPages(); i++) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(i, 144, ImageType.RGB);

                ByteArrayOutputStream b = new ByteArrayOutputStream();
                ImageIO.write(image, "png", b);

                byte[] arr = b.toByteArray();

                Resource resource = new ByteArrayResource(arr);
                media.add(new Media(MimeTypeUtils.IMAGE_PNG, resource));
            }

            // 关闭资源
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return chatClient.prompt()
                .messages(new UserMessage(question, media))
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, userId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .content();
    }
}
