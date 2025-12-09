package com.review360.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DimensionScore {
    private String dimension;
    private Double averageScore;
    private Integer count;
    private Map<Integer, Integer> distribution;
}
