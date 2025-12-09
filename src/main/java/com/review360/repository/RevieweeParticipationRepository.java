package com.review360.repository;

import com.review360.entity.RevieweeParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RevieweeParticipationRepository extends JpaRepository<RevieweeParticipation, String> {
    
    List<RevieweeParticipation> findByCycleId(String cycleId);
    
    List<RevieweeParticipation> findByRevieweeId(String revieweeId);
    
    Optional<RevieweeParticipation> findByCycleIdAndRevieweeId(String cycleId, String revieweeId);
    
    boolean existsByCycleIdAndRevieweeId(String cycleId, String revieweeId);
}
