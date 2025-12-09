package com.review360.repository;

import com.review360.entity.ReviewSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewSubmissionRepository extends JpaRepository<ReviewSubmission, String> {
    
    Optional<ReviewSubmission> findByTokenId(String tokenId);
    
    @Query("SELECT rs FROM ReviewSubmission rs JOIN rs.token rt JOIN rt.participation p WHERE p.reviewee.id = :revieweeId AND p.cycle.id = :cycleId")
    List<ReviewSubmission> findByRevieweeAndCycle(@Param("revieweeId") String revieweeId, @Param("cycleId") String cycleId);
    
    @Query("SELECT COUNT(rs) FROM ReviewSubmission rs JOIN rs.token rt JOIN rt.participation p WHERE p.cycle.id = :cycleId")
    long countByCycle(@Param("cycleId") String cycleId);
}
