package com.hdec.ai.chatbot.controller;

import com.hdec.ai.chatbot.model.QuestionTemplate;
import com.hdec.ai.chatbot.service.TemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TemplateController {

    private final TemplateService templateService;

    /**
     * 모든 활성화된 추천 질문 템플릿 조회
     */
    @GetMapping
    public ResponseEntity<List<QuestionTemplate>> getAllTemplates() {
        return ResponseEntity.ok(templateService.getAllActiveTemplates());
    }

    /**
     * 카테고리별 추천 질문 템플릿 조회
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<QuestionTemplate>> getTemplatesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(templateService.getTemplatesByCategory(category));
    }
}
