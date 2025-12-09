package com.review360.scheduler;

import com.review360.entity.CycleStatus;
import com.review360.entity.ReviewCycle;
import com.review360.repository.ReviewCycleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewCycleScheduler {
    
    private final ReviewCycleRepository reviewCycleRepository;
    
    /**
     * Runs every day at midnight to check and update cycle statuses
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void updateCycleStatuses() {
        log.info("Running scheduled task to update review cycle statuses");
        
        LocalDate today = LocalDate.now();
        
        // Activate cycles that should start today
        List<ReviewCycle> cyclesToActivate = reviewCycleRepository.findCyclesToActivate(today);
        for (ReviewCycle cycle : cyclesToActivate) {
            cycle.setStatus(CycleStatus.ACTIVE);
            reviewCycleRepository.save(cycle);
            log.info("Activated review cycle: {} - {}", cycle.getId(), cycle.getName());
        }
        
        // Close cycles that should end today
        List<ReviewCycle> cyclesToClose = reviewCycleRepository.findCyclesToClose(today);
        for (ReviewCycle cycle : cyclesToClose) {
            cycle.setStatus(CycleStatus.CLOSED);
            reviewCycleRepository.save(cycle);
            log.info("Closed review cycle: {} - {}", cycle.getId(), cycle.getName());
        }
        
        log.info("Completed cycle status update. Activated: {}, Closed: {}", 
                cyclesToActivate.size(), cyclesToClose.size());
    }
}
