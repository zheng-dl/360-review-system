package com.review360.scheduler;

import com.review360.entity.CycleStatus;
import com.review360.entity.ReviewCycle;
import com.review360.repository.ReviewCycleRepository;
import com.review360.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenExpirationScheduler {
    
    private final TokenService tokenService;
    private final ReviewCycleRepository cycleRepository;
    
    /**
     * Runs every hour to invalidate expired tokens
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void invalidateExpiredTokens() {
        log.info("Running scheduled task to invalidate expired tokens");
        tokenService.invalidateExpiredTokens();
    }
    
    /**
     * Runs every day at midnight to invalidate unused tokens for closed cycles
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void invalidateTokensForClosedCycles() {
        log.info("Running scheduled task to invalidate tokens for closed cycles");
        
        List<ReviewCycle> closedCycles = cycleRepository.findByStatus(CycleStatus.CLOSED);
        for (ReviewCycle cycle : closedCycles) {
            tokenService.invalidateUnusedTokensForCycle(cycle.getId());
        }
        
        log.info("Invalidated tokens for {} closed cycles", closedCycles.size());
    }
}
