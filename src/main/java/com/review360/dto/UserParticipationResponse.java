package com.review360.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserParticipationResponse {
    private String participationId;
    private String userId;
    private String username;
    private String email;
    private String questionnaireId;
    private String questionnaireName;
    private Integer reviewerCount;
}
