package com.hdec.ai.chatbot.service;

import com.hdec.ai.chatbot.mapper.ChatHistoryMapper;
import com.hdec.ai.chatbot.model.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatHistoryMapper chatHistoryMapper;
    private final AiService aiService;

    /**
     * AI 응답 생성 (AiService 사용)
     */
    public ChatMessage processMessage(String sessionId, Long complexId, String userMessage) {
        // AI 응답 생성
        String aiResponse = aiService.generateResponse(userMessage);

        ChatMessage message = ChatMessage.builder()
                .sessionId(sessionId)
                .complexId(complexId)
                .userMessage(userMessage)
                .aiResponse(aiResponse)
                .build();

        chatHistoryMapper.insert(message);

        return message;
    }

    public List<ChatMessage> getChatHistory(String sessionId) {
        return chatHistoryMapper.findBySessionId(sessionId);
    }

    public String generateSessionId() {
        return UUID.randomUUID().toString();
    }
}
