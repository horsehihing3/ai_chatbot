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
public class Complex {
    private Long id;
    private String name;
    private String location;
    private Integer totalUnits;
    private Integer availableUnits;
    private String status;
    private LocalDateTime createdAt;
}
