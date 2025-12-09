package com.review360.controller;

import com.review360.dto.DashboardData;
import com.review360.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    @GetMapping("/{cycleId}")
    public ResponseEntity<DashboardData> getDashboard(@PathVariable String cycleId) {
        DashboardData data = dashboardService.getDashboardData(cycleId);
        return ResponseEntity.ok(data);
    }
}
