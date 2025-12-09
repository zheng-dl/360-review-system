package com.review360.service.impl;

import com.review360.entity.RelationshipType;
import com.review360.entity.ReviewToken;
import com.review360.entity.RevieweeParticipation;
import com.review360.exception.ResourceNotFoundException;
import com.review360.repository.ReviewTokenRepository;
import com.review360.repository.RevieweeParticipationRepository;
import com.review360.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final ReviewTokenRepository reviewTokenRepository;
    private final RevieweeParticipationRepository participationRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional
    public ReviewToken generateToken(String participationId, RelationshipType relationshipType, String reviewerEmail) {
        RevieweeParticipation participation = participationRepository.findById(participationId)
                .orElseThrow(() -> new ResourceNotFoundException("RevieweeParticipation", participationId));

        // Generate unique token
        String token = generateUniqueToken();

        // Set expiration to cycle end date
        LocalDateTime expiresAt = participation.getCycle().getEndDate().atTime(23, 59, 59);

        ReviewToken reviewToken = ReviewToken.builder()
                .token(token)
                .participation(participation)
                .relationshipType(relationshipType)
                .isUsed(false)
                .expiresAt(expiresAt)
                .reviewerEmail(reviewerEmail)
                .build();

        reviewToken = reviewTokenRepository.save(reviewToken);
        log.info("Generated review token: {} for participation: {}", reviewToken.getId(), participationId);
        return reviewToken;
    }

    @Override
    @Transactional
    public void invalidateToken(String tokenId) {
        ReviewToken token = reviewTokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewToken", tokenId));

        token.setIsUsed(true);
        reviewTokenRepository.save(token);
        log.info("Invalidated token: {}", tokenId);
    }

    @Override
    @Transactional
    public void invalidateExpiredTokens() {
        List<ReviewToken> expiredTokens = reviewTokenRepository.findExpiredUnusedTokens(LocalDateTime.now());
        for (ReviewToken token : expiredTokens) {
            token.setIsUsed(true);
        }
        reviewTokenRepository.saveAll(expiredTokens);
        log.info("Invalidated {} expired tokens", expiredTokens.size());
    }

    @Override
    @Transactional
    public void invalidateUnusedTokensForCycle(String cycleId) {
        List<ReviewToken> unusedTokens = reviewTokenRepository.findUnusedTokensByCycle(cycleId);
        for (ReviewToken token : unusedTokens) {
            token.setIsUsed(true);
        }
        reviewTokenRepository.saveAll(unusedTokens);
        log.info("Invalidated {} unused tokens for cycle: {}", unusedTokens.size(), cycleId);
    }

    private String generateUniqueToken() {
        String token;
        do {
            byte[] randomBytes = new byte[32];
            secureRandom.nextBytes(randomBytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        } while (reviewTokenRepository.existsByToken(token));

        return token;
    }
}
