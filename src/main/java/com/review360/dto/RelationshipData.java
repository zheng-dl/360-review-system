package com.review360.dto;

import com.review360.entity.RelationshipType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelationshipData {
    private RelationshipType relationshipType;
    private Integer count;
    private List<DimensionScore> dimensionScores;
    private List<String> textFeedback;
    private Boolean shouldHide;
}
