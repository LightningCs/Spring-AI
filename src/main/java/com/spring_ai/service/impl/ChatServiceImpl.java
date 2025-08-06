package com.spring_ai.service.impl;

import com.spring_ai.domain.Scene;
import com.spring_ai.mapper.SceneMapper;
import com.spring_ai.service.IChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.model.Media;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;


@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements IChatService {
    private final ChatClient chatClient;
    private final DocumentRetriever retriever;
    private final VectorStore vectorStore;
    private final SceneMapper sceneMapper;

    /**
     * 聊天
     *
     * @param question
     * @param file
     * @param conversationId
     * @return
     */
    @Override
    public Object chatPDF(String question, MultipartFile[] file, Long conversationId) {
        // 1. 判断 file 是否为空
        List<Media> media = file == null ? null : convertPDFToMedia(file);
        Scene result = null;

        // 2. 判断图片集合是否为空且图片数量是否超过 5
        // 2.1 不为空且数量超过 5，进行线程分批处理
        if (media != null) {
            if (media.size() > 5) {
                log.info("图片数量超过 5，进行线程分批处理");
                // 线程处理结果集合
                List<Scene> results = new ArrayList<>();

                int size = (media.size() / 5) + 1;
                CountDownLatch latch = new CountDownLatch(size);

                // 2.1.1 以五张图片为一组创建线程进行处理
                for (int i = 0; i < media.size(); i += 5) {
                    int finalI = i;
                    // 创建线程分批处理
                    new Thread(() -> {
                        log.info("开始处理第 {} 组图片", finalI / 5 + 1);
                        // 分割集合
                        List<Media> sub = media.subList(finalI, Math.min(finalI + 5, media.size()));

                        Scene cur = ai(new UserMessage(question, sub), conversationId, Scene.class);

                        results.add(cur);
                        latch.countDown();
                    }).start();
                }
                // 2.1.2 如果线程还没处理完则等待
                while (latch.getCount() != 0L) {
                    try {
                        log.warn("等待处理完成...");
                        latch.await();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // 2.1.3 处理结果
                result = results.get(0);
                for (int i = 1; i < results.size(); i++) {
                    // 合并识别场景
                    for (String s : results.get(i).getScene()) {
                        if (!result.getScene().contains(s))
                            result.getScene().add(s);
                    }

                    // 合并大类
                    for (String s : results.get(i).getCategory()) {
                        if (!result.getCategory().contains(s))
                            result.getCategory().add(s);
                    }

                    // 是否涉及行政处罚和外市电高压
                    result.setIsPunishment(Math.max(result.getIsPunishment(), results.get(i).getIsPunishment()));
                    result.setIsElectric(Math.max(result.getIsElectric(), results.get(i).getIsElectric()));
                }
            } else {// 2.2 数量不超过 5 直接调用 ai 处理
                log.info("图片数量不超过 5");
                result = ai(new UserMessage(question, media), conversationId, Scene.class);
            }

            result.setConversationId(conversationId);

            // 插入数据
            if (sceneMapper.insert(result) > 0)
                return result;
            else
                throw new RuntimeException("插入数据失败");
        } else {
            log.info("PDF 文件为空");

            return chatClient.prompt()
                    .user(question)
                    .advisors(p -> p.param(CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                    .call()
                    .content();
        }
    }

    /**
     * 将PDF文件转换为图片
     *
     * @param file
     * @return
     */
    public List<Media> convertPDFToMedia(MultipartFile[] file) {
        List<Media> media = new ArrayList<>();
        try {
            for (MultipartFile cur : file) {
                byte[] arr = cur.getBytes();

                // 如果是pdf文档，则进行分页
                if (cur.getContentType().startsWith("application")) {
                    PDDocument document = PDDocument.load(arr);

                    PDFRenderer pdfRenderer = new PDFRenderer(document);

                    for (int i = 0; i < document.getNumberOfPages(); i++) {
                        BufferedImage image = pdfRenderer.renderImageWithDPI(i, 144, ImageType.RGB);

                        ByteArrayOutputStream b = new ByteArrayOutputStream();
                        ImageIO.write(image, "png", b);

                        arr = b.toByteArray();

                        Resource resource = new ByteArrayResource(arr);
                        media.add(new Media(MimeTypeUtils.IMAGE_PNG, resource));
                    }

                    // 关闭资源
                    document.close();
                } else if (cur.getContentType().startsWith("image")) {
                    // 如果是图片，则直接添加至 media
                    Resource resource = new ByteArrayResource(arr);
                    media.add(new Media(MimeTypeUtils.IMAGE_PNG, resource));
                } else
                    throw new RuntimeException("不支持的文件类型");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return media;
    }

    /**
     * 与大模型对话，同时让其放回 clazz 类型数据
     *
     * @param message
     * @param conversationId
     * @param clazz
     * @param <T>
     * @return
     */
    public <T> T ai(Message message, Long conversationId, Class<T> clazz) {
        return chatClient.prompt()
                .messages(message)
                .advisors(p -> p.param(CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                .call()
                .entity(clazz);
    }

    /**
     * 保存知识库
     *
     * @param text
     * @param regex
     * @return
     */
    public String saveVectorStore(String text, String regex) {
        try {
            ArrayList<Document> list = new ArrayList<>();

            for (String cur : text.split(regex)) {
                if (cur.equals(regex))
                    continue;
                list.add(new Document(cur));
            }

            vectorStore.add(list);

            return "Success...";
        } catch (Exception e) {
            throw e;
        }
    }
}
