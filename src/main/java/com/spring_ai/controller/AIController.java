package com.spring_ai.controller;

import com.spring_ai.service.IChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class AIController {
    private final IChatService iChatService;

    @GetMapping
    public String chat(@RequestParam("question") String question, @RequestParam("userId") Long userId) {
        return iChatService.chatQuestion(question, userId);
    }

    @PostMapping("/pdf")
    public String chat(@RequestParam("question") String question, @RequestParam("file") MultipartFile file, @RequestParam("userId") Long userId) {
        return iChatService.chatPDF(question, file, userId);
    }

    @PostMapping()
    public String file(@RequestBody MultipartFile file) {
        return "success";
    }
}
