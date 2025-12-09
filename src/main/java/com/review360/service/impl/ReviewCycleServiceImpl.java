package com.review360.service.impl;

import com.review360.dto.ReviewCycleRequest;
import com.review360.dto.ReviewCycleResponse;
import com.review360.entity.CycleStatus;
import com.review360.entity.ReviewCycle;
import com.review360.entity.RevieweeParticipation;
import com.review360.entity.User;
import com.review360.exception.BusinessException;
import com.review360.exception.ErrorCode;
import com.review360.exception.ResourceNotFoundException;
import com.review360.entity.Questionnaire;
import com.review360.repository.ReviewCycleRepository;
import com.review360.repository.QuestionnaireRepository;
import com.review360.repository.RevieweeParticipationRepository;
import com.review360.repository.UserRepository;
import com.review360.service.ReviewCycleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewCycleServiceImpl implements ReviewCycleService {

    private final ReviewCycleRepository reviewCycleRepository;
    private final RevieweeParticipationRepository participationRepository;
    private final UserRepository userRepository;

    private final QuestionnaireRepository questionnaireRepository;

    @Override
    @Transactional
    public ReviewCycleResponse createCycle(ReviewCycleRequest request, String managerId) {
        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_INVALID_FORMAT,
                    "End date must be after start date");
        }

        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", managerId));

        Questionnaire defaultQuestionnaire = null;
        if (request.getDefaultQuestionnaireId() != null) {
            defaultQuestionnaire = questionnaireRepository.findById(request.getDefaultQuestionnaireId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Questionnaire", request.getDefaultQuestionnaireId()));
        }

        ReviewCycle cycle = ReviewCycle.builder()
                .name(request.getName())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(CycleStatus.DRAFT)
                .manager(manager)
                .defaultQuestionnaire(defaultQuestionnaire)
                .build();

        cycle = reviewCycleRepository.save(cycle);

        // Add reviewee participations if provided
        if (request.getRevieweeIds() != null && !request.getRevieweeIds().isEmpty()) {
            for (String revieweeId : request.getRevieweeIds()) {
                User reviewee = userRepository.findById(revieweeId)
                        .orElseThrow(() -> new ResourceNotFoundException("User", revieweeId));

                // 默认使用周期的问卷，这里不需要额外设置，留空即代表继承默认
                RevieweeParticipation participation = RevieweeParticipation.builder()
                        .cycle(cycle)
                        .reviewee(reviewee)
                        .build();
                participationRepository.save(participation);
            }
        }

        log.info("Created review cycle: {}", cycle.getId());
        return toResponse(cycle);
    }

    @Override
    @Transactional
    public ReviewCycleResponse updateCycle(String id, ReviewCycleRequest request) {
        ReviewCycle cycle = reviewCycleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", id));

        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_INVALID_FORMAT,
                    "End date must be after start date");
        }

        if (request.getDefaultQuestionnaireId() != null) {
            Questionnaire defaultQuestionnaire = questionnaireRepository.findById(request.getDefaultQuestionnaireId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Questionnaire", request.getDefaultQuestionnaireId()));
            cycle.setDefaultQuestionnaire(defaultQuestionnaire);
        } else {
            cycle.setDefaultQuestionnaire(null);
        }

        cycle.setName(request.getName());
        cycle.setDescription(request.getDescription());
        cycle.setStartDate(request.getStartDate());
        cycle.setEndDate(request.getEndDate());

        // Update reviewee participations if provided
        if (request.getRevieweeIds() != null) {
            // Remove existing participations
            List<RevieweeParticipation> existing = participationRepository.findByCycleId(id);
            participationRepository.deleteAll(existing);

            // Add new participations
            for (String revieweeId : request.getRevieweeIds()) {
                User reviewee = userRepository.findById(revieweeId)
                        .orElseThrow(() -> new ResourceNotFoundException("User", revieweeId));

                RevieweeParticipation participation = RevieweeParticipation.builder()
                        .cycle(cycle)
                        .reviewee(reviewee)
                        .build();
                participationRepository.save(participation);
            }
        }

        cycle = reviewCycleRepository.save(cycle);
        log.info("Updated review cycle: {}", id);
        return toResponse(cycle);
    }

    @Override
    @Transactional
    public void deleteCycle(String id) {
        ReviewCycle cycle = reviewCycleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", id));

        // Cascade delete will handle related entities
        reviewCycleRepository.delete(cycle);
        log.info("Deleted review cycle: {}", id);
    }

    @Override
    @Transactional
    public ReviewCycleResponse activateCycle(String id) {
        ReviewCycle cycle = reviewCycleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", id));

        if (cycle.getStatus() == CycleStatus.CLOSED) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_CYCLE_CLOSED,
                    "Cannot activate a closed cycle");
        }

        cycle.setStatus(CycleStatus.ACTIVE);
        cycle = reviewCycleRepository.save(cycle);
        log.info("Activated review cycle: {}", id);
        return toResponse(cycle);
    }

    @Override
    @Transactional
    public ReviewCycleResponse closeCycle(String id) {
        ReviewCycle cycle = reviewCycleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", id));

        cycle.setStatus(CycleStatus.CLOSED);
        cycle = reviewCycleRepository.save(cycle);
        log.info("Closed review cycle: {}", id);
        return toResponse(cycle);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewCycleResponse getCycleById(String id) {
        ReviewCycle cycle = reviewCycleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", id));
        return toResponse(cycle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewCycleResponse> getAllCycles() {
        return reviewCycleRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewCycleResponse> getCyclesByManager(String managerId) {
        return reviewCycleRepository.findByManagerId(managerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ReviewCycleResponse toResponse(ReviewCycle cycle) {
        String defaultQuestionnaireId = null;
        String defaultQuestionnaireName = null;

        if (cycle.getDefaultQuestionnaire() != null) {
            defaultQuestionnaireId = cycle.getDefaultQuestionnaire().getId();
            defaultQuestionnaireName = cycle.getDefaultQuestionnaire().getName();
        }

        return ReviewCycleResponse.builder()
                .id(cycle.getId())
                .name(cycle.getName())
                .description(cycle.getDescription())
                .startDate(cycle.getStartDate())
                .endDate(cycle.getEndDate())
                .status(cycle.getStatus())
                .managerId(cycle.getManager().getId())
                .managerName(cycle.getManager().getUsername())
                .createdAt(cycle.getCreatedAt())
                .defaultQuestionnaireId(defaultQuestionnaireId)
                .defaultQuestionnaireName(defaultQuestionnaireName)
                .build();
    }
}
