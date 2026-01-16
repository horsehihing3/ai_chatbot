package com.hdec.ai.chatbot.controller;

import com.hdec.ai.chatbot.dto.ChatRequest;
import com.hdec.ai.chatbot.dto.ChatResponse;
import com.hdec.ai.chatbot.model.ChatMessage;
import com.hdec.ai.chatbot.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    /**
     * 새 세션 ID 생성
     */
    @GetMapping("/session")
    public ResponseEntity<Map<String, String>> createSession() {
        Map<String, String> response = new HashMap<>();
        response.put("sessionId", chatService.generateSessionId());
        return ResponseEntity.ok(response);
    }

    /**
     * 메시지 전송 및 AI 응답
     */
    @PostMapping("/send")
    public ResponseEntity<ChatResponse> sendMessage(@RequestBody ChatRequest request) {
        ChatMessage message = chatService.processMessage(
                request.getSessionId(),
                request.getComplexId(),
                request.getMessage());

        ChatResponse response = ChatResponse.builder()
                .id(message.getId())
                .sessionId(message.getSessionId())
                .userMessage(message.getUserMessage())
                .aiResponse(message.getAiResponse())
                .createdAt(message.getCreatedAt())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * 대화 이력 조회
     */
    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<ChatResponse>> getChatHistory(@PathVariable String sessionId) {
        List<ChatMessage> messages = chatService.getChatHistory(sessionId);

        List<ChatResponse> responses = messages.stream()
                .map(m -> ChatResponse.builder()
                        .id(m.getId())
                        .sessionId(m.getSessionId())
                        .userMessage(m.getUserMessage())
                        .aiResponse(m.getAiResponse())
                        .createdAt(m.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }
}
