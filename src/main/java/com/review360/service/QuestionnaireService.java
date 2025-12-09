package com.review360.service;

import com.review360.dto.QuestionRequest;
import com.review360.dto.QuestionResponse;
import com.review360.dto.QuestionnaireRequest;
import com.review360.dto.QuestionnaireResponse;

import java.util.List;

public interface QuestionnaireService {

    QuestionnaireResponse createQuestionnaire(QuestionnaireRequest request);

    QuestionResponse addQuestion(String questionnaireId, QuestionRequest request);

    QuestionResponse updateQuestion(String questionId, QuestionRequest request);

    void deleteQuestion(String questionId);

    void deleteQuestionnaire(String id);

    QuestionnaireResponse getQuestionnaireById(String id);

    List<QuestionnaireResponse> getAllQuestionnaires();
}
