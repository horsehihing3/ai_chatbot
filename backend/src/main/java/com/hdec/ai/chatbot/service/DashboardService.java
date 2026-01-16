package com.hdec.ai.chatbot.service;

import com.hdec.ai.chatbot.mapper.ComplexMapper;
import com.hdec.ai.chatbot.mapper.DashboardStatsMapper;
import com.hdec.ai.chatbot.model.Complex;
import com.hdec.ai.chatbot.model.DashboardStats;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ComplexMapper complexMapper;
    private final DashboardStatsMapper dashboardStatsMapper;

    public List<Complex> getAllComplexes() {
        return complexMapper.findAllActive();
    }

    public Complex getComplexById(Long id) {
        return complexMapper.findById(id);
    }

    public DashboardStats getStatsByComplexId(Long complexId) {
        return dashboardStatsMapper.findLatestByComplexId(complexId);
    }

    public List<DashboardStats> getAllStats() {
        return dashboardStatsMapper.findAll();
    }
}
