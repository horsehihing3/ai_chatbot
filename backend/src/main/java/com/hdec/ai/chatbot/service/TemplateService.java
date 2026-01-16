package com.hdec.ai.chatbot.service;

import com.hdec.ai.chatbot.mapper.QuestionTemplateMapper;
import com.hdec.ai.chatbot.model.QuestionTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final QuestionTemplateMapper questionTemplateMapper;

    public List<QuestionTemplate> getAllActiveTemplates() {
        return questionTemplateMapper.findAllActive();
    }

    public List<QuestionTemplate> getTemplatesByCategory(String category) {
        return questionTemplateMapper.findByCategory(category);
    }
}
