package com.review360.service;

import com.review360.dto.ReviewCycleRequest;
import com.review360.dto.ReviewCycleResponse;
import com.review360.entity.ReviewCycle;

import java.util.List;

public interface ReviewCycleService {
    
    ReviewCycleResponse createCycle(ReviewCycleRequest request, String managerId);
    
    ReviewCycleResponse updateCycle(String id, ReviewCycleRequest request);
    
    void deleteCycle(String id);
    
    ReviewCycleResponse activateCycle(String id);
    
    ReviewCycleResponse closeCycle(String id);
    
    ReviewCycleResponse getCycleById(String id);
    
    List<ReviewCycleResponse> getAllCycles();
    
    List<ReviewCycleResponse> getCyclesByManager(String managerId);
}
