package com.review360.service;

import com.review360.dto.ReviewTokenResponse;
import com.review360.dto.UserParticipationResponse;
import com.review360.entity.RelationshipType;
import com.review360.entity.ReviewToken;

import java.util.List;

public interface ReviewRelationshipService {

    ReviewToken addReviewer(String revieweeId, String cycleId, String reviewerEmail, RelationshipType relationshipType);

    void removeReviewer(String tokenId);

    List<ReviewTokenResponse> getReviewersForReviewee(String revieweeId, String cycleId);

    void validateSelfReviewExists(String revieweeId, String cycleId);

    List<UserParticipationResponse> getUsersWithParticipation(String cycleId);

    void updateParticipationQuestionnaire(String participationId, String questionnaireId);
}
