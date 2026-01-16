package com.hdec.ai.chatbot.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private Long id;
    private String sessionId;
    private Long complexId;
    private String userMessage;
    private String aiResponse;
    private LocalDateTime createdAt;
}
