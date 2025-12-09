package com.review360.service.impl;

import com.review360.dto.QuestionRequest;
import com.review360.dto.QuestionResponse;
import com.review360.dto.QuestionnaireRequest;
import com.review360.dto.QuestionnaireResponse;
import com.review360.entity.Question;
import com.review360.entity.QuestionType;
import com.review360.entity.Questionnaire;
import com.review360.entity.ReviewCycle;
import com.review360.exception.BusinessException;
import com.review360.exception.ErrorCode;
import com.review360.exception.ResourceNotFoundException;
import com.review360.repository.QuestionRepository;
import com.review360.repository.QuestionnaireRepository;
import com.review360.repository.ReviewCycleRepository;
import com.review360.service.QuestionnaireService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionnaireServiceImpl implements QuestionnaireService {

    private final QuestionnaireRepository questionnaireRepository;
    private final QuestionRepository questionRepository;
    private final ReviewCycleRepository reviewCycleRepository;

    @Override
    @Transactional
    public QuestionnaireResponse createQuestionnaire(QuestionnaireRequest request) {
        Questionnaire questionnaire = Questionnaire.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        questionnaire = questionnaireRepository.save(questionnaire);
        log.info("Created questionnaire: {}", questionnaire.getId());
        return toResponse(questionnaire);
    }

    @Override
    @Transactional
    public QuestionResponse addQuestion(String questionnaireId, QuestionRequest request) {
        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                .orElseThrow(() -> new ResourceNotFoundException("Questionnaire", questionnaireId));

        // Validate score range for rating questions
        if (request.getType() == QuestionType.RATING) {
            if (request.getMinScore() == null || request.getMaxScore() == null) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_REQUIRED_FIELD,
                        "Min and max scores are required for rating questions");
            }
            if (request.getMinScore() >= request.getMaxScore()) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_MIN_MAX_SCORE,
                        "Min score must be less than max score");
            }
        }

        Question question = Question.builder()
                .questionnaire(questionnaire)
                .text(request.getText())
                .type(request.getType())
                .dimension(request.getDimension())
                .minScore(request.getMinScore())
                .maxScore(request.getMaxScore())
                .required(request.getRequired())
                .orderNum(request.getOrderNum())
                .options(request.getOptions())
                .build();

        question = questionRepository.save(question);
        log.info("Added question to questionnaire {}: {}", questionnaireId, question.getId());
        return toQuestionResponse(question);
    }

    @Override
    @Transactional
    public QuestionResponse updateQuestion(String questionId, QuestionRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question", questionId));

        // Validate score range for rating questions
        if (request.getType() == QuestionType.RATING) {
            if (request.getMinScore() == null || request.getMaxScore() == null) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_REQUIRED_FIELD,
                        "Min and max scores are required for rating questions");
            }
            if (request.getMinScore() >= request.getMaxScore()) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_MIN_MAX_SCORE,
                        "Min score must be less than max score");
            }
        }

        question.setText(request.getText());
        question.setType(request.getType());
        question.setDimension(request.getDimension());
        question.setMinScore(request.getMinScore());
        question.setMaxScore(request.getMaxScore());
        question.setRequired(request.getRequired());
        question.setOrderNum(request.getOrderNum());
        question.setOptions(request.getOptions());

        question = questionRepository.save(question);
        log.info("Updated question: {}", questionId);
        return toQuestionResponse(question);
    }

    @Override
    @Transactional
    public void deleteQuestion(String questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question", questionId));

        questionRepository.delete(question);
        log.info("Deleted question: {}", questionId);
    }

    @Override
    @Transactional
    public void deleteQuestionnaire(String id) {
        Questionnaire questionnaire = questionnaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Questionnaire", id));

        // Cascade delete will handle questions
        questionnaireRepository.delete(questionnaire);
        log.info("Deleted questionnaire: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionnaireResponse getQuestionnaireById(String id) {
        Questionnaire questionnaire = questionnaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Questionnaire", id));
        return toResponse(questionnaire);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionnaireResponse> getAllQuestionnaires() {
        return questionnaireRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private QuestionnaireResponse toResponse(Questionnaire questionnaire) {
        List<Question> questions = questionRepository.findByQuestionnaireIdOrderByOrderNumAsc(questionnaire.getId());

        return QuestionnaireResponse.builder()
                .id(questionnaire.getId())
                .name(questionnaire.getName())
                .description(questionnaire.getDescription())
                .createdAt(questionnaire.getCreatedAt())
                .questions(questions.stream()
                        .map(this::toQuestionResponse)
                        .collect(Collectors.toList()))
                .build();
    }

    private QuestionResponse toQuestionResponse(Question question) {
        return QuestionResponse.builder()
                .id(question.getId())
                .text(question.getText())
                .type(question.getType())
                .dimension(question.getDimension())
                .minScore(question.getMinScore())
                .maxScore(question.getMaxScore())
                .required(question.getRequired())
                .orderNum(question.getOrderNum())
                .options(question.getOptions())
                .build();
    }
}
