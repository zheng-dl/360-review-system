package com.review360.repository;

import com.review360.entity.CycleStatus;
import com.review360.entity.ReviewCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReviewCycleRepository extends JpaRepository<ReviewCycle, String> {
    
    List<ReviewCycle> findByStatus(CycleStatus status);
    
    @Query("SELECT rc FROM ReviewCycle rc WHERE rc.startDate <= :date AND rc.endDate >= :date")
    List<ReviewCycle> findActiveCyclesOnDate(@Param("date") LocalDate date);
    
    @Query("SELECT rc FROM ReviewCycle rc WHERE rc.startDate <= :today AND rc.status = 'DRAFT'")
    List<ReviewCycle> findCyclesToActivate(@Param("today") LocalDate today);
    
    @Query("SELECT rc FROM ReviewCycle rc WHERE rc.endDate < :today AND rc.status = 'ACTIVE'")
    List<ReviewCycle> findCyclesToClose(@Param("today") LocalDate today);
    
    List<ReviewCycle> findByManagerId(String managerId);
}
