package com.review360.service.impl;

import com.review360.dto.ReviewTokenResponse;
import com.review360.dto.UserParticipationResponse;
import com.review360.entity.*;
import com.review360.exception.BusinessException;
import com.review360.exception.ErrorCode;
import com.review360.exception.ResourceNotFoundException;
import com.review360.repository.QuestionnaireRepository;
import com.review360.repository.ReviewCycleRepository;
import com.review360.repository.ReviewTokenRepository;
import com.review360.repository.RevieweeParticipationRepository;
import com.review360.repository.UserRepository;
import com.review360.service.ReviewRelationshipService;
import com.review360.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewRelationshipServiceImpl implements ReviewRelationshipService {

        private final RevieweeParticipationRepository participationRepository;
        private final ReviewTokenRepository reviewTokenRepository;
        private final TokenService tokenService;
        private final UserRepository userRepository;
        private final ReviewCycleRepository reviewCycleRepository;
        private final QuestionnaireRepository questionnaireRepository;

        @Override
        @Transactional
        public ReviewToken addReviewer(String revieweeId, String cycleId, String reviewerEmail,
                        RelationshipType relationshipType) {
                // Get or create participation
                RevieweeParticipation participation = participationRepository
                                .findByCycleIdAndRevieweeId(cycleId, revieweeId)
                                .orElseGet(() -> {
                                        // Auto-create participation if not exists
                                        User reviewee = userRepository.findById(revieweeId)
                                                        .orElseThrow(() -> new ResourceNotFoundException("User",
                                                                        revieweeId));
                                        ReviewCycle cycle = reviewCycleRepository.findById(cycleId)
                                                        .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle",
                                                                        cycleId));

                                        RevieweeParticipation newParticipation = RevieweeParticipation.builder()
                                                        .reviewee(reviewee)
                                                        .cycle(cycle)
                                                        .build();
                                        return participationRepository.save(newParticipation);
                                });

                // Check for duplicate relationship - same email + same relationship type
                List<ReviewToken> existingTokens = reviewTokenRepository.findByParticipationId(participation.getId());
                boolean duplicateExists = existingTokens.stream()
                                .anyMatch(token -> token.getRelationshipType() == relationshipType
                                                && reviewerEmail.equals(token.getReviewerEmail())
                                                && !token.getIsUsed());

                if (duplicateExists) {
                        throw new BusinessException(
                                        ErrorCode.BUSINESS_DUPLICATE_RELATIONSHIP,
                                        "Duplicate relationship already exists for this email and relationship type");
                }

                // Generate token with reviewer email
                ReviewToken token = tokenService.generateToken(participation.getId(), relationshipType, reviewerEmail);

                log.info("Added reviewer for reviewee {} in cycle {}: relationship type {}",
                                revieweeId, cycleId, relationshipType);
                return token;
        }

        @Override
        @Transactional
        public void removeReviewer(String tokenId) {
                ReviewToken token = reviewTokenRepository.findById(tokenId)
                                .orElseThrow(() -> new ResourceNotFoundException("ReviewToken", tokenId));

                if (token.getIsUsed()) {
                        throw new BusinessException(
                                        ErrorCode.BUSINESS_TOKEN_ALREADY_USED,
                                        "Cannot remove reviewer - evaluation has already been submitted");
                }

                if (Boolean.TRUE.equals(token.getEmailSent())) {
                        throw new BusinessException(
                                        ErrorCode.BUSINESS_EMAIL_ALREADY_SENT,
                                        "Cannot remove reviewer - invitation email has already been sent");
                }

                // 真正删除记录而不是标记为已使用
                reviewTokenRepository.delete(token);
                log.info("Deleted reviewer token: {}", tokenId);
        }

        @Override
        @Transactional(readOnly = true)
        public List<ReviewTokenResponse> getReviewersForReviewee(String revieweeId, String cycleId) {
                return participationRepository
                                .findByCycleIdAndRevieweeId(cycleId, revieweeId)
                                .map(participation -> reviewTokenRepository
                                                .findByParticipationId(participation.getId())
                                                .stream()
                                                .map(this::toResponse)
                                                .collect(Collectors.toList()))
                                .orElse(List.of());
        }

        private ReviewTokenResponse toResponse(ReviewToken token) {
                return ReviewTokenResponse.builder()
                                .id(token.getId())
                                .token(token.getToken())
                                .relationshipType(token.getRelationshipType())
                                .isUsed(token.getIsUsed())
                                .createdAt(token.getCreatedAt())
                                .expiresAt(token.getExpiresAt())
                                .reviewerEmail(token.getReviewerEmail())
                                .emailSent(token.getEmailSent())
                                .build();
        }

        @Override
        @Transactional(readOnly = true)
        public void validateSelfReviewExists(String revieweeId, String cycleId) {
                List<ReviewTokenResponse> tokens = getReviewersForReviewee(revieweeId, cycleId);

                boolean hasSelfReview = tokens.stream()
                                .anyMatch(token -> token.getRelationshipType() == RelationshipType.SELF);

                if (!hasSelfReview) {
                        throw new BusinessException(
                                        ErrorCode.BUSINESS_MISSING_SELF_REVIEW,
                                        "At least one self-review relationship is required");
                }
        }

        @Override
        @Transactional(readOnly = true)
        public List<UserParticipationResponse> getUsersWithParticipation(String cycleId) {
                // Get all users
                List<User> allUsers = userRepository.findAll();

                // Get cycle for default questionnaire
                ReviewCycle cycle = reviewCycleRepository.findById(cycleId)
                                .orElseThrow(() -> new ResourceNotFoundException("ReviewCycle", cycleId));

                // Get all participations for this cycle
                List<RevieweeParticipation> participations = participationRepository.findByCycleId(cycleId);
                Map<String, RevieweeParticipation> participationMap = participations.stream()
                                .collect(Collectors.toMap(p -> p.getReviewee().getId(), p -> p));

                // Build response list
                List<UserParticipationResponse> result = new ArrayList<>();
                for (User user : allUsers) {
                        RevieweeParticipation participation = participationMap.get(user.getId());

                        int reviewerCount = 0;
                        String questionnaireId = null;
                        String questionnaireName = null;
                        String participationId = null;

                        if (participation != null) {
                                participationId = participation.getId();
                                List<ReviewToken> tokens = reviewTokenRepository
                                                .findByParticipationId(participation.getId());
                                reviewerCount = tokens.size();

                                if (participation.getQuestionnaire() != null) {
                                        questionnaireId = participation.getQuestionnaire().getId();
                                        questionnaireName = participation.getQuestionnaire().getName();
                                } else if (cycle.getDefaultQuestionnaire() != null) {
                                        // Use default questionnaire if participation doesn't have one
                                        questionnaireId = cycle.getDefaultQuestionnaire().getId();
                                        questionnaireName = cycle.getDefaultQuestionnaire().getName();
                                }
                        } else if (cycle.getDefaultQuestionnaire() != null) {
                                // Even if no participation yet, show default questionnaire
                                questionnaireId = cycle.getDefaultQuestionnaire().getId();
                                questionnaireName = cycle.getDefaultQuestionnaire().getName();
                        }

                        result.add(UserParticipationResponse.builder()
                                        .participationId(participationId)
                                        .userId(user.getId())
                                        .username(user.getUsername())
                                        .email(user.getEmail())
                                        .questionnaireId(questionnaireId)
                                        .questionnaireName(questionnaireName)
                                        .reviewerCount(reviewerCount)
                                        .build());
                }

                return result;
        }

        @Override
        @Transactional
        public void updateParticipationQuestionnaire(String participationId, String questionnaireId) {
                RevieweeParticipation participation = participationRepository.findById(participationId)
                                .orElseThrow(() -> new ResourceNotFoundException("RevieweeParticipation",
                                                participationId));

                // Check if any emails have been sent for this participation
                List<ReviewToken> tokens = reviewTokenRepository.findByParticipationId(participationId);
                boolean emailSent = tokens.stream().anyMatch(token -> Boolean.TRUE.equals(token.getEmailSent()));

                if (emailSent) {
                        throw new BusinessException(
                                        ErrorCode.BUSINESS_CANNOT_CHANGE_QUESTIONNAIRE_AFTER_SEND,
                                        "Cannot change questionnaire after invitation emails have been sent");
                }

                if (questionnaireId != null && !questionnaireId.isEmpty()) {
                        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                                        .orElseThrow(() -> new ResourceNotFoundException("Questionnaire",
                                                        questionnaireId));
                        participation.setQuestionnaire(questionnaire);
                } else {
                        participation.setQuestionnaire(null);
                }

                participationRepository.save(participation);
                log.info("Updated questionnaire for participation {}: {}", participationId, questionnaireId);
        }
}
