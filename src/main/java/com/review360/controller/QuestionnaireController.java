package com.review360.controller;

import com.review360.dto.QuestionRequest;
import com.review360.dto.QuestionResponse;
import com.review360.dto.QuestionnaireRequest;
import com.review360.dto.QuestionnaireResponse;
import com.review360.service.QuestionnaireService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/questionnaires")
@RequiredArgsConstructor
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    @PostMapping
    public ResponseEntity<QuestionnaireResponse> createQuestionnaire(
            @Valid @RequestBody QuestionnaireRequest request) {
        QuestionnaireResponse response = questionnaireService.createQuestionnaire(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/questions")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable String id,
            @Valid @RequestBody QuestionRequest request) {
        QuestionResponse response = questionnaireService.addQuestion(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/questions/{id}")
    public ResponseEntity<QuestionResponse> updateQuestion(
            @PathVariable String id,
            @Valid @RequestBody QuestionRequest request) {
        QuestionResponse response = questionnaireService.updateQuestion(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable String id) {
        questionnaireService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestionnaire(@PathVariable String id) {
        questionnaireService.deleteQuestionnaire(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuestionnaireResponse> getQuestionnaireById(@PathVariable String id) {
        QuestionnaireResponse response = questionnaireService.getQuestionnaireById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<QuestionnaireResponse>> getAllQuestionnaires() {
        List<QuestionnaireResponse> questionnaires = questionnaireService.getAllQuestionnaires();
        return ResponseEntity.ok(questionnaires);
    }

}
