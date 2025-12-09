package com.review360.service.impl;

import com.review360.dto.AnswerRequest;
import com.review360.dto.QuestionnaireResponse;
import com.review360.dto.ReviewSubmissionRequest;
import com.review360.entity.*;
import com.review360.exception.BusinessException;
import com.review360.exception.ErrorCode;
import com.review360.exception.ResourceNotFoundException;
import com.review360.repository.*;
import com.review360.service.AnonymousReviewService;
import com.review360.service.QuestionnaireService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnonymousReviewServiceImpl implements AnonymousReviewService {

    private final ReviewTokenRepository reviewTokenRepository;
    private final ReviewSubmissionRepository submissionRepository;
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final QuestionnaireService questionnaireService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public QuestionnaireResponse getReviewForm(String token) {
        ReviewToken reviewToken = validateAndGetToken(token);
        RevieweeParticipation participation = reviewToken.getParticipation();

        // 先检查被评审人的个人问卷设置，如果没有再使用评审周期的默认问卷
        Questionnaire questionnaire = participation.getQuestionnaire();
        if (questionnaire == null) {
            questionnaire = participation.getCycle().getDefaultQuestionnaire();
        }

        if (questionnaire == null) {
            throw new ResourceNotFoundException("未找到问卷：请先为该被评估人或评审周期配置问卷");
        }

        return questionnaireService.getQuestionnaireById(questionnaire.getId());
    }

    @Override
    @Transactional
    public void submitReview(String token, ReviewSubmissionRequest request) {
        ReviewToken reviewToken = validateAndGetToken(token);

        // Check if already submitted
        if (reviewToken.getIsUsed()) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_TOKEN_ALREADY_USED,
                    "This review has already been submitted");
        }

        // 先检查被评审人的个人问卷设置，如果没有再使用评审周期的默认问卷
        RevieweeParticipation participation = reviewToken.getParticipation();
        Questionnaire questionnaire = participation.getQuestionnaire();
        if (questionnaire == null) {
            questionnaire = participation.getCycle().getDefaultQuestionnaire();
        }

        if (questionnaire == null) {
            throw new ResourceNotFoundException("未找到问卷：请先为该被评估人或评审周期配置问卷");
        }

        List<Question> questions = questionRepository.findByQuestionnaireIdOrderByOrderNumAsc(questionnaire.getId());

        // Validate all required questions are answered
        validateRequiredQuestions(questions, request.getAnswers());

        // Validate score ranges
        validateScoreRanges(questions, request.getAnswers());

        // Create submission
        ReviewSubmission submission = ReviewSubmission.builder()
                .token(reviewToken)
                .submittedAt(LocalDateTime.now())
                .build();
        submission = submissionRepository.save(submission);

        // Save answers
        Map<String, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        for (AnswerRequest answerReq : request.getAnswers()) {
            Question question = questionMap.get(answerReq.getQuestionId());
            if (question == null) {
                continue;
            }

            String multipleChoiceJson = null;
            if (answerReq.getMultipleChoiceValues() != null && !answerReq.getMultipleChoiceValues().isEmpty()) {
                try {
                    multipleChoiceJson = objectMapper.writeValueAsString(answerReq.getMultipleChoiceValues());
                } catch (Exception e) {
                    log.error("Failed to serialize multiple choice values", e);
                }
            }

            Answer answer = Answer.builder()
                    .submission(submission)
                    .question(question)
                    .textValue(answerReq.getTextValue())
                    .scoreValue(answerReq.getScoreValue())
                    .multipleChoiceValues(multipleChoiceJson)
                    .build();
            answerRepository.save(answer);
        }

        // Mark token as used
        reviewToken.setIsUsed(true);
        reviewTokenRepository.save(reviewToken);

        log.info("Review submitted for token: {}", reviewToken.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTokenValid(String token) {
        try {
            validateAndGetToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private ReviewToken validateAndGetToken(String token) {
        ReviewToken reviewToken = reviewTokenRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.AUTH_INVALID_TOKEN,
                        "Invalid review token"));

        // Check if already used
        if (reviewToken.getIsUsed()) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_TOKEN_ALREADY_USED,
                    "This review has already been submitted");
        }

        // Check if expired
        if (reviewToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(
                    ErrorCode.AUTH_INVALID_TOKEN,
                    "Review token has expired");
        }

        // Check if cycle is active
        CycleStatus cycleStatus = reviewToken.getParticipation().getCycle().getStatus();
        if (cycleStatus != CycleStatus.ACTIVE) {
            throw new BusinessException(
                    cycleStatus == CycleStatus.CLOSED ? ErrorCode.BUSINESS_CYCLE_CLOSED
                            : ErrorCode.BUSINESS_CYCLE_NOT_ACTIVE,
                    "Review cycle is not active");
        }

        return reviewToken;
    }

    private void validateRequiredQuestions(List<Question> questions, List<AnswerRequest> answers) {
        List<String> answeredQuestionIds = answers.stream()
                .map(AnswerRequest::getQuestionId)
                .collect(Collectors.toList());

        List<String> missingRequired = questions.stream()
                .filter(Question::getRequired)
                .filter(q -> !answeredQuestionIds.contains(q.getId()))
                .map(Question::getText)
                .collect(Collectors.toList());

        if (!missingRequired.isEmpty()) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_REQUIRED_FIELD,
                    "Required questions not answered: " + String.join(", ", missingRequired));
        }
    }

    private void validateScoreRanges(List<Question> questions, List<AnswerRequest> answers) {
        Map<String, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        for (AnswerRequest answer : answers) {
            Question question = questionMap.get(answer.getQuestionId());
            if (question == null || question.getType() != QuestionType.RATING) {
                continue;
            }

            if (answer.getScoreValue() == null) {
                if (question.getRequired()) {
                    throw new BusinessException(
                            ErrorCode.VALIDATION_REQUIRED_FIELD,
                            "Score is required for question: " + question.getText());
                }
                continue;
            }

            if (answer.getScoreValue() < question.getMinScore() ||
                    answer.getScoreValue() > question.getMaxScore()) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_SCORE_OUT_OF_RANGE,
                        String.format("Score must be between %d and %d for question: %s",
                                question.getMinScore(), question.getMaxScore(), question.getText()));
            }
        }
    }
}
