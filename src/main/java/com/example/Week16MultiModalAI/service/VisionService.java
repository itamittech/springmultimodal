package com.example.Week16MultiModalAI.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;

@Service
public class VisionService {

    private final ChatClient chatClient;

    public VisionService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String describeImage(Resource image) {
        return chatClient.prompt()
                .user(u -> u.text("Please provide a detailed description of this image.")
                        .media(MimeTypeUtils.IMAGE_JPEG, image))
                .call()
                .content();
    }
}
