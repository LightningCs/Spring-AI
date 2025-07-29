package com.spring_ai.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IChatService {
    String chatQuestion(String question, Long userId);
    String chatPDF(String question, MultipartFile file, Long userId);
}
