package com.review360.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerRequest {
    private String questionId;
    private String textValue;
    private Integer scoreValue;
    private List<String> multipleChoiceValues;
}
