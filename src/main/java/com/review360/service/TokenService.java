package com.review360.service;

import com.review360.entity.RelationshipType;
import com.review360.entity.ReviewToken;

public interface TokenService {

    ReviewToken generateToken(String participationId, RelationshipType relationshipType, String reviewerEmail);

    void invalidateToken(String tokenId);

    void invalidateExpiredTokens();

    void invalidateUnusedTokensForCycle(String cycleId);
}
