package com.review360.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardData {
    private String cycleId;
    private String cycleName;
    private Double completionRate;
    private Integer totalReviews;
    private Integer completedReviews;
    private Integer totalReviewees;
    private List<RevieweeStatus> revieweeStatuses;

    // 新增评分统计
    private Double averageScore;
    private Double maxScore;
    private Double minScore;
    private Integer totalReviewers;

    // 关系类型统计
    private List<RelationshipTypeStats> relationshipStats;

    // 维度统计
    private List<DimensionStats> dimensionStats;
}
