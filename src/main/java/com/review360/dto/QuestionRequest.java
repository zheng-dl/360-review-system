package com.review360.dto;

import com.review360.entity.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionRequest {

    @NotBlank(message = "Question text is required")
    private String text;

    @NotNull(message = "Question type is required")
    private QuestionType type;

    @NotBlank(message = "Dimension is required")
    private String dimension;

    private Integer minScore;

    private Integer maxScore;

    @NotNull(message = "Required field must be specified")
    private Boolean required;

    @NotNull(message = "Order number is required")
    private Integer orderNum;

    private List<String> options;
}
