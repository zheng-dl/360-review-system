package com.review360.controller;

import com.review360.dto.ReviewCycleRequest;
import com.review360.dto.ReviewCycleResponse;
import com.review360.entity.User;
import com.review360.service.ReviewCycleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/cycles")
@RequiredArgsConstructor
public class ReviewCycleController {
    
    private final ReviewCycleService reviewCycleService;
    
    @PostMapping
    public ResponseEntity<ReviewCycleResponse> createCycle(
            @Valid @RequestBody ReviewCycleRequest request,
            @AuthenticationPrincipal User currentUser) {
        ReviewCycleResponse response = reviewCycleService.createCycle(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ReviewCycleResponse> updateCycle(
            @PathVariable String id,
            @Valid @RequestBody ReviewCycleRequest request) {
        ReviewCycleResponse response = reviewCycleService.updateCycle(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCycle(@PathVariable String id) {
        reviewCycleService.deleteCycle(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping
    public ResponseEntity<List<ReviewCycleResponse>> getAllCycles() {
        List<ReviewCycleResponse> cycles = reviewCycleService.getAllCycles();
        return ResponseEntity.ok(cycles);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ReviewCycleResponse> getCycleById(@PathVariable String id) {
        ReviewCycleResponse response = reviewCycleService.getCycleById(id);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/activate")
    public ResponseEntity<ReviewCycleResponse> activateCycle(@PathVariable String id) {
        ReviewCycleResponse response = reviewCycleService.activateCycle(id);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/close")
    public ResponseEntity<ReviewCycleResponse> closeCycle(@PathVariable String id) {
        ReviewCycleResponse response = reviewCycleService.closeCycle(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/my-cycles")
    public ResponseEntity<List<ReviewCycleResponse>> getMyCycles(
            @AuthenticationPrincipal User currentUser) {
        List<ReviewCycleResponse> cycles = reviewCycleService.getCyclesByManager(currentUser.getId());
        return ResponseEntity.ok(cycles);
    }
}
