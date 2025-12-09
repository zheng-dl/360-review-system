package com.review360.controller;

import com.review360.dto.AggregatedResults;
import com.review360.entity.User;
import com.review360.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviewee/reports")
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportService reportService;
    
    @GetMapping("/{cycleId}")
    public ResponseEntity<AggregatedResults> getMyReport(
            @PathVariable String cycleId,
            @AuthenticationPrincipal User currentUser) {
        AggregatedResults report = reportService.generateRevieweeReport(currentUser.getId(), cycleId);
        return ResponseEntity.ok(report);
    }
}
