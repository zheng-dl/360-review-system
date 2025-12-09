package com.review360.dto;

import com.review360.entity.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResponse {
    private String id;
    private String text;
    private QuestionType type;
    private String dimension;
    private Integer minScore;
    private Integer maxScore;
    private Boolean required;
    private Integer orderNum;
    private List<String> options;
}
