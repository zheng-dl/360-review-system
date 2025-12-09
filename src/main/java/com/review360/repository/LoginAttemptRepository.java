package com.review360.repository;

import com.review360.entity.LoginAttempt;
import com.review360.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, String> {
    
    @Query("SELECT la FROM LoginAttempt la WHERE la.user = :user AND la.attemptTime > :since ORDER BY la.attemptTime DESC")
    List<LoginAttempt> findRecentAttempts(@Param("user") User user, @Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(la) FROM LoginAttempt la WHERE la.user = :user AND la.success = false AND la.attemptTime > :since")
    long countFailedAttemptsSince(@Param("user") User user, @Param("since") LocalDateTime since);
}
