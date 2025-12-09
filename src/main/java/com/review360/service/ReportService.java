package com.review360.service;

import com.review360.dto.AggregatedResults;

public interface ReportService {
    
    AggregatedResults generateRevieweeReport(String revieweeId, String cycleId);
}
