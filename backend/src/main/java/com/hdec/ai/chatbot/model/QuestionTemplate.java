package com.hdec.ai.chatbot.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionTemplate {
    private Long id;
    private String category;
    private String title;
    private String content;
    private Integer sortOrder;
    private Boolean isActive;
}
