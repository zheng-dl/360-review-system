package com.review360.service.impl;

import com.review360.dto.AggregatedResults;
import com.review360.service.ReportService;
import com.review360.service.ResultAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    
    private final ResultAggregationService aggregationService;
    
    @Override
    @Transactional(readOnly = true)
    public AggregatedResults generateRevieweeReport(String revieweeId, String cycleId) {
        log.info("Generating report for reviewee: {} in cycle: {}", revieweeId, cycleId);
        return aggregationService.aggregateResults(revieweeId, cycleId);
    }
}
