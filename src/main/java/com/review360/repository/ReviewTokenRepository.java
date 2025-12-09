package com.review360.repository;

import com.review360.entity.ReviewToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewTokenRepository extends JpaRepository<ReviewToken, String> {

    Optional<ReviewToken> findByToken(String token);

    List<ReviewToken> findByParticipationId(String participationId);

    boolean existsByToken(String token);

    @Query("SELECT rt FROM ReviewToken rt WHERE rt.expiresAt < :now AND rt.isUsed = false")
    List<ReviewToken> findExpiredUnusedTokens(@Param("now") LocalDateTime now);

    @Query("SELECT rt FROM ReviewToken rt JOIN rt.participation p WHERE p.cycle.id = :cycleId AND rt.isUsed = false")
    List<ReviewToken> findUnusedTokensByCycle(@Param("cycleId") String cycleId);

    @Query("SELECT rt FROM ReviewToken rt JOIN FETCH rt.participation p JOIN FETCH p.reviewee WHERE p.cycle.id = :cycleId AND rt.emailSent = false AND rt.isUsed = false")
    List<ReviewToken> findPendingEmailsByCycle(@Param("cycleId") String cycleId);
}
