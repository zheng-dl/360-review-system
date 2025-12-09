package com.review360.service.impl;

import com.review360.dto.*;
import com.review360.entity.*;
import com.review360.exception.ResourceNotFoundException;
import com.review360.repository.*;
import com.review360.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

        private final ReviewCycleRepository cycleRepository;
        private final RevieweeParticipationRepository participationRepository;
        private final ReviewTokenRepository tokenRepository;
        private final ReviewSubmissionRepository submissionRepository;
        private final AnswerRepository answerRepository;

        @Override
        @Transactional(readOnly = true)
        public DashboardData getDashboardData(String cycleId) {
                ReviewCycle cycle = cycleRepository.findById(cycleId)
                                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", cycleId));

                List<RevieweeParticipation> participations = participationRepository.findByCycleId(cycleId);

                int totalReviews = 0;
                int completedReviews = 0;
                int totalReviewers = 0;
                List<RevieweeStatus> revieweeStatuses = new ArrayList<>();
                List<Double> allScores = new ArrayList<>();

                // 关系类型统计
                Map<RelationshipType, List<Double>> relationshipScores = new EnumMap<>(RelationshipType.class);
                Map<RelationshipType, Integer> relationshipCounts = new EnumMap<>(RelationshipType.class);

                // 维度统计
                Map<String, List<Double>> dimensionScores = new HashMap<>();

                for (RevieweeParticipation participation : participations) {
                        List<ReviewToken> tokens = tokenRepository.findByParticipationId(participation.getId());
                        int reviewerCount = tokens.size();
                        int completedCount = (int) tokens.stream().filter(ReviewToken::getIsUsed).count();

                        totalReviews += reviewerCount;
                        completedReviews += completedCount;
                        totalReviewers += reviewerCount;

                        // 计算该被评估者的平均分
                        List<Double> revieweeScores = new ArrayList<>();

                        for (ReviewToken token : tokens) {
                                // 统计关系类型
                                relationshipCounts.merge(token.getRelationshipType(), 1, Integer::sum);

                                if (token.getIsUsed()) {
                                        // 获取提交的答案
                                        submissionRepository.findByTokenId(token.getId()).ifPresent(submission -> {
                                                List<Answer> answers = answerRepository
                                                                .findBySubmissionId(submission.getId());
                                                for (Answer answer : answers) {
                                                        if (answer.getScoreValue() != null) {
                                                                double score = answer.getScoreValue().doubleValue();
                                                                revieweeScores.add(score);
                                                                allScores.add(score);

                                                                // 关系类型评分
                                                                relationshipScores
                                                                                .computeIfAbsent(token
                                                                                                .getRelationshipType(),
                                                                                                k -> new ArrayList<>())
                                                                                .add(score);

                                                                // 维度评分
                                                                String dimension = answer.getQuestion().getDimension();
                                                                if (dimension != null && !dimension.isEmpty()) {
                                                                        dimensionScores.computeIfAbsent(dimension,
                                                                                        k -> new ArrayList<>())
                                                                                        .add(score);
                                                                }
                                                        }
                                                }
                                        });
                                }
                        }

                        double completionRate = reviewerCount > 0 ? (double) completedCount / reviewerCount * 100 : 0.0;

                        Double avgScore = revieweeScores.isEmpty() ? null
                                        : revieweeScores.stream().mapToDouble(Double::doubleValue).average()
                                                        .orElse(0.0);

                        RevieweeStatus status = RevieweeStatus.builder()
                                        .revieweeId(participation.getReviewee().getId())
                                        .revieweeName(participation.getReviewee().getUsername())
                                        .totalReviewers(reviewerCount)
                                        .completedReviews(completedCount)
                                        .completionRate(completionRate)
                                        .averageScore(avgScore != null ? Math.round(avgScore * 100.0) / 100.0 : null)
                                        .build();

                        revieweeStatuses.add(status);
                }

                // 计算排名（按平均分降序）
                revieweeStatuses.sort((a, b) -> {
                        if (a.getAverageScore() == null && b.getAverageScore() == null)
                                return 0;
                        if (a.getAverageScore() == null)
                                return 1;
                        if (b.getAverageScore() == null)
                                return -1;
                        return Double.compare(b.getAverageScore(), a.getAverageScore());
                });

                for (int i = 0; i < revieweeStatuses.size(); i++) {
                        if (revieweeStatuses.get(i).getAverageScore() != null) {
                                revieweeStatuses.get(i).setRank(i + 1);
                        }
                }

                // 整体完成率
                double overallCompletionRate = totalReviews > 0 ? (double) completedReviews / totalReviews * 100 : 0.0;

                // 整体评分统计
                Double avgScore = allScores.isEmpty() ? null
                                : allScores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                Double maxScore = allScores.isEmpty() ? null
                                : allScores.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
                Double minScore = allScores.isEmpty() ? null
                                : allScores.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);

                // 构建关系类型统计
                List<RelationshipTypeStats> relationshipStats = new ArrayList<>();
                for (RelationshipType type : RelationshipType.values()) {
                        List<Double> scores = relationshipScores.getOrDefault(type, Collections.emptyList());
                        int count = relationshipCounts.getOrDefault(type, 0);
                        Double typeAvg = scores.isEmpty() ? null
                                        : scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

                        relationshipStats.add(RelationshipTypeStats.builder()
                                        .relationshipType(type.name())
                                        .relationshipTypeName(getRelationshipTypeName(type))
                                        .count(count)
                                        .averageScore(typeAvg != null ? Math.round(typeAvg * 100.0) / 100.0 : null)
                                        .build());
                }

                // 构建维度统计
                List<DimensionStats> dimensionStatsList = dimensionScores.entrySet().stream()
                                .map(entry -> DimensionStats.builder()
                                                .dimension(entry.getKey())
                                                .count(entry.getValue().size())
                                                .averageScore(Math.round(entry.getValue().stream()
                                                                .mapToDouble(Double::doubleValue).average().orElse(0.0)
                                                                * 100.0) / 100.0)
                                                .build())
                                .sorted((a, b) -> Double.compare(b.getAverageScore(), a.getAverageScore()))
                                .collect(Collectors.toList());

                return DashboardData.builder()
                                .cycleId(cycleId)
                                .cycleName(cycle.getName())
                                .completionRate(Math.round(overallCompletionRate * 10.0) / 10.0)
                                .totalReviews(totalReviews)
                                .completedReviews(completedReviews)
                                .totalReviewees(participations.size())
                                .revieweeStatuses(revieweeStatuses)
                                .averageScore(avgScore != null ? Math.round(avgScore * 100.0) / 100.0 : null)
                                .maxScore(maxScore != null ? Math.round(maxScore * 100.0) / 100.0 : null)
                                .minScore(minScore != null ? Math.round(minScore * 100.0) / 100.0 : null)
                                .totalReviewers(totalReviewers)
                                .relationshipStats(relationshipStats)
                                .dimensionStats(dimensionStatsList)
                                .build();
        }

        private String getRelationshipTypeName(RelationshipType type) {
                switch (type) {
                        case SUPERVISOR:
                                return "上级";
                        case PEER:
                                return "同事";
                        case SUBORDINATE:
                                return "下属";
                        case SELF:
                                return "自评";
                        default:
                                return type.name();
                }
        }
}
