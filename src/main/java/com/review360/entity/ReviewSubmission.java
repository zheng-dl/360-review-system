package com.review360.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "review_submissions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewSubmission {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "token_id", nullable = false, unique = true)
    private ReviewToken token;
    
    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;
}
