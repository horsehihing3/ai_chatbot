package com.hdec.ai.chatbot.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private Long id;
    private Long complexId;
    private LocalDate statDate;
    private Integer consultationCount;
    private Integer subscriptionCount;
    private Integer contractCount;
}
