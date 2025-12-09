package com.review360.dto;

import com.review360.entity.RelationshipType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewerRequest {

    @NotBlank(message = "Reviewer email is required")
    @Email(message = "Invalid email format")
    private String reviewerEmail;

    @NotNull(message = "Relationship type is required")
    private RelationshipType relationshipType;

    @Builder.Default
    private Boolean sendEmail = false;

    // 自定义 setter，自动去除邮箱首尾空格
    public void setReviewerEmail(String reviewerEmail) {
        this.reviewerEmail = reviewerEmail != null ? reviewerEmail.trim() : null;
    }
}
