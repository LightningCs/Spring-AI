package com.spring_ai.service;

import com.spring_ai.domain.Scene;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IChatService {
    Object chatPDF(String question, MultipartFile[] file, Long conversationId);

    String saveVectorStore(String text, String regex);
}
