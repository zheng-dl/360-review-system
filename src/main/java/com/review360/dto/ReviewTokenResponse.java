package com.review360.dto;

import com.review360.entity.RelationshipType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewTokenResponse {
    private String id;
    private String token;
    private RelationshipType relationshipType;
    private Boolean isUsed;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private String reviewerEmail;
    private Boolean emailSent;
    private String error; // 错误信息字段
}
