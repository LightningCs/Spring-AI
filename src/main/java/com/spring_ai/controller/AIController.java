package com.spring_ai.controller;

import com.spring_ai.domain.Scene;
import com.spring_ai.service.IChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Slf4j
public class AIController {
    private final IChatService iChatService;

    @PostMapping("/pdf")
    public Scene chat(@RequestParam("question") String question, @RequestParam(name = "file", required = false) MultipartFile[] file, @RequestParam("conversationId") Long conversationId) {
        log.info("询问大模型。问题: {}, 文件: {}, 会话id: {}", question, file, conversationId);
        return iChatService.chatPDF(question, file, conversationId);
    }

    @PostMapping("/save")
    public String saveVectorStore(@RequestParam("text") String text, @RequestParam("regex") String regex) {
        log.info("写入知识库。文本: {}, 分隔符: {}", text, regex);
        return iChatService.saveVectorStore(text, regex);
    }
}
