package com.review360.controller;

import com.review360.dto.QuestionnaireResponse;
import com.review360.dto.ReviewSubmissionRequest;
import com.review360.service.AnonymousReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/review")
@RequiredArgsConstructor
public class AnonymousReviewController {
    
    private final AnonymousReviewService anonymousReviewService;
    
    @GetMapping("/{token}")
    public ResponseEntity<QuestionnaireResponse> getReviewForm(@PathVariable String token) {
        QuestionnaireResponse response = anonymousReviewService.getReviewForm(token);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{token}")
    public ResponseEntity<Void> submitReview(
            @PathVariable String token,
            @Valid @RequestBody ReviewSubmissionRequest request) {
        anonymousReviewService.submitReview(token, request);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{token}/validate")
    public ResponseEntity<Boolean> validateToken(@PathVariable String token) {
        boolean isValid = anonymousReviewService.isTokenValid(token);
        return ResponseEntity.ok(isValid);
    }
}
