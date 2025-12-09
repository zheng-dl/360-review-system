package com.review360.dto;

import com.review360.entity.CycleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewCycleResponse {
    private String id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private CycleStatus status;
    private String managerId;
    private String managerName;
    private LocalDateTime createdAt;
    private String defaultQuestionnaireId;
    private String defaultQuestionnaireName;
}
