package com.review360.dto;

import com.review360.entity.RelationshipType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AggregatedResults {
    private String revieweeId;
    private String revieweeName;
    private String cycleId;
    private String cycleName;
    private Map<RelationshipType, RelationshipData> byRelationship;
    private List<DimensionScore> overallScores;
}
