package com.review360.service.impl;

import com.review360.dto.AggregatedResults;
import com.review360.dto.DimensionScore;
import com.review360.dto.RelationshipData;
import com.review360.entity.*;
import com.review360.exception.ResourceNotFoundException;
import com.review360.repository.*;
import com.review360.service.ResultAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResultAggregationServiceImpl implements ResultAggregationService {
    
    private final ReviewSubmissionRepository submissionRepository;
    private final AnswerRepository answerRepository;
    private final RevieweeParticipationRepository participationRepository;
    private final UserRepository userRepository;
    private final ReviewCycleRepository cycleRepository;
    
    private static final int MIN_COUNT_TO_SHOW = 3;
    
    @Override
    @Transactional(readOnly = true)
    public AggregatedResults aggregateResults(String revieweeId, String cycleId) {
        User reviewee = userRepository.findById(revieweeId)
                .orElseThrow(() -> new ResourceNotFoundException("User", revieweeId));
        
        ReviewCycle cycle = cycleRepository.findById(cycleId)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", cycleId));
        
        // Get all submissions for this reviewee in this cycle
        List<ReviewSubmission> submissions = submissionRepository.findByRevieweeAndCycle(revieweeId, cycleId);
        
        if (submissions.isEmpty()) {
            return AggregatedResults.builder()
                    .revieweeId(revieweeId)
                    .revieweeName(reviewee.getUsername())
                    .cycleId(cycleId)
                    .cycleName(cycle.getName())
                    .byRelationship(new HashMap<>())
                    .overallScores(new ArrayList<>())
                    .build();
        }
        
        // Group submissions by relationship type
        Map<RelationshipType, List<ReviewSubmission>> submissionsByRelationship = submissions.stream()
                .collect(Collectors.groupingBy(s -> s.getToken().getRelationshipType()));
        
        // Aggregate by relationship
        Map<RelationshipType, RelationshipData> relationshipDataMap = new HashMap<>();
        for (Map.Entry<RelationshipType, List<ReviewSubmission>> entry : submissionsByRelationship.entrySet()) {
            RelationshipType type = entry.getKey();
            List<ReviewSubmission> relSubmissions = entry.getValue();
            
            RelationshipData data = aggregateForRelationship(type, relSubmissions);
            relationshipDataMap.put(type, data);
        }
        
        // Calculate overall scores
        List<DimensionScore> overallScores = calculateOverallScores(submissions);
        
        return AggregatedResults.builder()
                .revieweeId(revieweeId)
                .revieweeName(reviewee.getUsername())
                .cycleId(cycleId)
                .cycleName(cycle.getName())
                .byRelationship(relationshipDataMap)
                .overallScores(overallScores)
                .build();
    }
    
    private RelationshipData aggregateForRelationship(RelationshipType type, List<ReviewSubmission> submissions) {
        int count = submissions.size();
        boolean shouldHide = count < MIN_COUNT_TO_SHOW && type != RelationshipType.SELF;
        
        List<DimensionScore> dimensionScores = new ArrayList<>();
        List<String> textFeedback = new ArrayList<>();
        
        if (!shouldHide) {
            // Collect all answers
            List<Answer> allAnswers = submissions.stream()
                    .flatMap(s -> answerRepository.findBySubmissionId(s.getId()).stream())
                    .collect(Collectors.toList());
            
            // Group by dimension
            Map<String, List<Answer>> answersByDimension = allAnswers.stream()
                    .filter(a -> a.getQuestion().getType() == QuestionType.RATING)
                    .collect(Collectors.groupingBy(a -> a.getQuestion().getDimension()));
            
            // Calculate dimension scores
            for (Map.Entry<String, List<Answer>> entry : answersByDimension.entrySet()) {
                String dimension = entry.getKey();
                List<Answer> answers = entry.getValue();
                
                DimensionScore score = calculateDimensionScore(dimension, answers);
                dimensionScores.add(score);
            }
            
            // Collect text feedback
            textFeedback = allAnswers.stream()
                    .filter(a -> a.getQuestion().getType() == QuestionType.TEXT)
                    .map(Answer::getTextValue)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        
        return RelationshipData.builder()
                .relationshipType(type)
                .count(count)
                .dimensionScores(dimensionScores)
                .textFeedback(textFeedback)
                .shouldHide(shouldHide)
                .build();
    }
    
    private DimensionScore calculateDimensionScore(String dimension, List<Answer> answers) {
        List<Integer> scores = answers.stream()
                .map(Answer::getScoreValue)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        if (scores.isEmpty()) {
            return DimensionScore.builder()
                    .dimension(dimension)
                    .averageScore(0.0)
                    .count(0)
                    .distribution(new HashMap<>())
                    .build();
        }
        
        double average = scores.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
        
        Map<Integer, Integer> distribution = scores.stream()
                .collect(Collectors.groupingBy(
                        score -> score,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        
        return DimensionScore.builder()
                .dimension(dimension)
                .averageScore(average)
                .count(scores.size())
                .distribution(distribution)
                .build();
    }
    
    private List<DimensionScore> calculateOverallScores(List<ReviewSubmission> submissions) {
        List<Answer> allAnswers = submissions.stream()
                .flatMap(s -> answerRepository.findBySubmissionId(s.getId()).stream())
                .filter(a -> a.getQuestion().getType() == QuestionType.RATING)
                .collect(Collectors.toList());
        
        Map<String, List<Answer>> answersByDimension = allAnswers.stream()
                .collect(Collectors.groupingBy(a -> a.getQuestion().getDimension()));
        
        return answersByDimension.entrySet().stream()
                .map(entry -> calculateDimensionScore(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
}
