package com.review360.service;

import com.review360.dto.QuestionnaireResponse;
import com.review360.dto.ReviewSubmissionRequest;

public interface AnonymousReviewService {
    
    QuestionnaireResponse getReviewForm(String token);
    
    void submitReview(String token, ReviewSubmissionRequest request);
    
    boolean isTokenValid(String token);
}
