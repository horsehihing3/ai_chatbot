package com.hdec.ai.chatbot.controller;

import com.hdec.ai.chatbot.model.Complex;
import com.hdec.ai.chatbot.model.DashboardStats;
import com.hdec.ai.chatbot.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 모든 분양 단지 목록 조회
     */
    @GetMapping("/complexes")
    public ResponseEntity<List<Complex>> getAllComplexes() {
        return ResponseEntity.ok(dashboardService.getAllComplexes());
    }

    /**
     * 특정 단지 정보 조회
     */
    @GetMapping("/complexes/{id}")
    public ResponseEntity<Complex> getComplexById(@PathVariable Long id) {
        Complex complex = dashboardService.getComplexById(id);
        if (complex == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(complex);
    }

    /**
     * 특정 단지의 통계 조회
     */
    @GetMapping("/stats/{complexId}")
    public ResponseEntity<DashboardStats> getStatsByComplexId(@PathVariable Long complexId) {
        DashboardStats stats = dashboardService.getStatsByComplexId(complexId);
        if (stats == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(stats);
    }

    /**
     * 전체 요약 통계
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        List<Complex> complexes = dashboardService.getAllComplexes();
        List<DashboardStats> stats = dashboardService.getAllStats();

        int totalConsultations = stats.stream()
                .mapToInt(DashboardStats::getConsultationCount)
                .sum();
        int totalSubscriptions = stats.stream()
                .mapToInt(DashboardStats::getSubscriptionCount)
                .sum();
        int totalContracts = stats.stream()
                .mapToInt(DashboardStats::getContractCount)
                .sum();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalComplexes", complexes.size());
        summary.put("totalConsultations", totalConsultations);
        summary.put("totalSubscriptions", totalSubscriptions);
        summary.put("totalContracts", totalContracts);

        return ResponseEntity.ok(summary);
    }
}
