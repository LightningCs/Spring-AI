package com.spring_ai.controller;

import com.spring_ai.service.IChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class AIController {
    private final IChatService iChatService;

    @GetMapping
    public String chat(@RequestParam("question") String question, @RequestParam("userId") Long userId) {
        return iChatService.chat(question, userId);
    }
}
