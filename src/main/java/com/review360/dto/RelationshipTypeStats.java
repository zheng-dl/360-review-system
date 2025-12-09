package com.review360.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelationshipTypeStats {
    private String relationshipType;
    private String relationshipTypeName;
    private Integer count;
    private Double averageScore;
}
