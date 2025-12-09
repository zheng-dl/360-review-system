package com.review360.controller;

import com.review360.dto.ReviewerRequest;
import com.review360.dto.ReviewTokenResponse;
import com.review360.dto.UpdateQuestionnaireRequest;
import com.review360.dto.UserParticipationResponse;
import com.review360.dto.UserResponse;
import com.review360.entity.RevieweeParticipation;
import com.review360.entity.ReviewToken;
import com.review360.repository.ReviewTokenRepository;
import com.review360.service.EmailService;
import com.review360.service.ReviewRelationshipService;
import com.review360.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin/reviewees")
@RequiredArgsConstructor
public class ReviewRelationshipController {

    private final ReviewRelationshipService reviewRelationshipService;
    private final EmailService emailService;
    private final UserService userService;
    private final ReviewTokenRepository reviewTokenRepository;

    @PostMapping("/{revieweeId}/cycles/{cycleId}/reviewers")
    public ResponseEntity<ReviewTokenResponse> addReviewer(
            @PathVariable String revieweeId,
            @PathVariable String cycleId,
            @Valid @RequestBody ReviewerRequest request) {

        ReviewToken token = reviewRelationshipService.addReviewer(
                revieweeId,
                cycleId,
                request.getReviewerEmail(),
                request.getRelationshipType());

        // Only send email if requested
        if (Boolean.TRUE.equals(request.getSendEmail())) {
            // 验证是否配置了问卷（个人问卷或周期默认问卷）
            RevieweeParticipation participation = token.getParticipation();
            boolean hasQuestionnaire = participation.getQuestionnaire() != null
                    || participation.getCycle().getDefaultQuestionnaire() != null;

            if (!hasQuestionnaire) {
                return ResponseEntity.badRequest().body(
                        ReviewTokenResponse.builder()
                                .error("无法发送邮件：该被评估人未配置问卷，且评审周期也未设置默认问卷")
                                .build());
            }

            try {
                UserResponse reviewee = userService.getUserById(revieweeId);
                emailService.sendReviewInvitation(
                        request.getReviewerEmail(),
                        token.getToken(),
                        reviewee.getUsername());
                token.setEmailSent(true);
                reviewTokenRepository.save(token);
                log.info("Sent review invitation to: {}", request.getReviewerEmail());
            } catch (Exception e) {
                log.error("Failed to send email to: {}", request.getReviewerEmail(), e);
            }
        }

        // 返回 DTO 避免序列化问题
        ReviewTokenResponse response = ReviewTokenResponse.builder()
                .id(token.getId())
                .token(token.getToken())
                .relationshipType(token.getRelationshipType())
                .isUsed(token.getIsUsed())
                .createdAt(token.getCreatedAt())
                .expiresAt(token.getExpiresAt())
                .reviewerEmail(token.getReviewerEmail())
                .emailSent(token.getEmailSent())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/tokens/{tokenId}")
    public ResponseEntity<Void> removeReviewer(@PathVariable String tokenId) {
        reviewRelationshipService.removeReviewer(tokenId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{revieweeId}/cycles/{cycleId}/reviewers")
    public ResponseEntity<List<ReviewTokenResponse>> getReviewers(
            @PathVariable String revieweeId,
            @PathVariable String cycleId) {
        List<ReviewTokenResponse> tokens = reviewRelationshipService.getReviewersForReviewee(revieweeId, cycleId);
        return ResponseEntity.ok(tokens);
    }

    @GetMapping("/cycles/{cycleId}/users")
    public ResponseEntity<List<UserParticipationResponse>> getUsersWithParticipation(
            @PathVariable String cycleId) {
        List<UserParticipationResponse> users = reviewRelationshipService.getUsersWithParticipation(cycleId);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/participations/{participationId}/questionnaire")
    public ResponseEntity<Void> updateParticipationQuestionnaire(
            @PathVariable String participationId,
            @RequestBody UpdateQuestionnaireRequest request) {
        reviewRelationshipService.updateParticipationQuestionnaire(participationId, request.getQuestionnaireId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/tokens/{tokenId}/send-email")
    public ResponseEntity<Map<String, String>> sendEmail(@PathVariable String tokenId) {
        ReviewToken token = reviewTokenRepository.findById(tokenId)
                .orElseThrow(() -> new RuntimeException("Token not found"));

        // 验证是否配置了问卷（个人问卷或周期默认问卷）
        RevieweeParticipation participation = token.getParticipation();
        boolean hasQuestionnaire = participation.getQuestionnaire() != null
                || participation.getCycle().getDefaultQuestionnaire() != null;

        if (!hasQuestionnaire) {
            return ResponseEntity.badRequest().body(Map.of("error", "无法发送邮件：该被评估人未配置问卷，且评审周期也未设置默认问卷"));
        }

        if (Boolean.TRUE.equals(token.getEmailSent())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already sent"));
        }

        try {
            String revieweeName = token.getParticipation().getReviewee().getUsername();
            emailService.sendReviewInvitation(
                    token.getReviewerEmail(),
                    token.getToken(),
                    revieweeName);
            token.setEmailSent(true);
            reviewTokenRepository.save(token);
            log.info("Sent review invitation to: {}", token.getReviewerEmail());
            return ResponseEntity.ok(Map.of("message", "Email sent successfully"));
        } catch (Exception e) {
            log.error("Failed to send email", e);
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/cycles/{cycleId}/send-all-emails")
    public ResponseEntity<Map<String, Object>> sendAllPendingEmails(@PathVariable String cycleId) {
        List<ReviewToken> pendingTokens = reviewTokenRepository.findPendingEmailsByCycle(cycleId);

        int successCount = 0;
        int failCount = 0;
        int skippedCount = 0;

        for (ReviewToken token : pendingTokens) {
            // 验证是否配置了问卷（个人问卷或周期默认问卷）
            RevieweeParticipation participation = token.getParticipation();
            boolean hasQuestionnaire = participation.getQuestionnaire() != null
                    || participation.getCycle().getDefaultQuestionnaire() != null;

            if (!hasQuestionnaire) {
                skippedCount++;
                log.warn("跳过发送邮件，被评估人 {} 未配置问卷", participation.getReviewee().getUsername());
                continue;
            }

            try {
                String revieweeName = token.getParticipation().getReviewee().getUsername();
                emailService.sendReviewInvitation(
                        token.getReviewerEmail(),
                        token.getToken(),
                        revieweeName);
                token.setEmailSent(true);
                reviewTokenRepository.save(token);
                successCount++;
                log.info("Sent review invitation to: {}", token.getReviewerEmail());
            } catch (Exception e) {
                failCount++;
                log.error("Failed to send email to: {}", token.getReviewerEmail(), e);
            }
        }

        return ResponseEntity.ok(Map.of(
                "total", pendingTokens.size(),
                "success", successCount,
                "failed", failCount,
                "skipped", skippedCount));
    }
}
