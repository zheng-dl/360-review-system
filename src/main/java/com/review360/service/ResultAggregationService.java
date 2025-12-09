package com.review360.service;

import com.review360.dto.AggregatedResults;

public interface ResultAggregationService {
    
    AggregatedResults aggregateResults(String revieweeId, String cycleId);
}
