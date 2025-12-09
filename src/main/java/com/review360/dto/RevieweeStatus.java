package com.review360.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevieweeStatus {
    private String revieweeId;
    private String revieweeName;
    private Integer totalReviewers;
    private Integer completedReviews;
    private Double completionRate;

    // 新增评分字段
    private Double averageScore;
    private Integer rank;
}
