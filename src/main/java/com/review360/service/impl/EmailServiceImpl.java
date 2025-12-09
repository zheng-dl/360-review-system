package com.review360.service.impl;

import com.review360.entity.EmailLog;
import com.review360.entity.RelationshipType;
import com.review360.entity.ReviewToken;
import com.review360.exception.ResourceNotFoundException;
import com.review360.repository.EmailLogRepository;
import com.review360.repository.ReviewTokenRepository;
import com.review360.service.EmailService;
import com.review360.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;
    private final ReviewTokenRepository reviewTokenRepository;
    private final TokenService tokenService;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.review-link-path}")
    private String reviewLinkPath;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    @Transactional
    public void sendReviewInvitation(String email, String token, String revieweeName) {
        try {
            String reviewLink = baseUrl + reviewLinkPath + "/" + token;
            String htmlContent = loadEmailTemplate(revieweeName, reviewLink);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, "360评估系统");
            helper.setTo(email);
            helper.setSubject("360评估邀请 - " + revieweeName);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            // Log success
            ReviewToken reviewToken = reviewTokenRepository.findByToken(token).orElse(null);
            logEmail(email, reviewToken, true, null);

            log.info("Sent review invitation to: {}", email);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", email, e);
            ReviewToken reviewToken = reviewTokenRepository.findByToken(token).orElse(null);
            logEmail(email, reviewToken, false, e.getMessage());
        }
    }

    @Override
    @Transactional
    public void resendInvitation(String tokenId) {
        ReviewToken token = reviewTokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("ReviewToken", tokenId));

        if (token.getIsUsed()) {
            throw new IllegalStateException("Cannot resend invitation for used token");
        }

        String reviewerEmail = token.getReviewerEmail();
        if (reviewerEmail == null || reviewerEmail.isEmpty()) {
            throw new IllegalStateException("Reviewer email not stored for this token");
        }

        // Generate new token with same email
        ReviewToken newToken = tokenService.generateToken(
                token.getParticipation().getId(),
                token.getRelationshipType(),
                reviewerEmail);

        // Invalidate old token
        tokenService.invalidateToken(tokenId);

        // Get reviewee name and send email
        String revieweeName = token.getParticipation().getReviewee().getUsername();
        sendReviewInvitation(reviewerEmail, newToken.getToken(), revieweeName);

        log.info("Resent invitation for token: {}. New token generated: {}", tokenId, newToken.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmailLog> getEmailLogs() {
        return emailLogRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmailLog> getFailedEmails() {
        return emailLogRepository.findBySuccess(false);
    }

    private void logEmail(String email, ReviewToken token, boolean success, String errorMessage) {
        EmailLog log = EmailLog.builder()
                .recipientEmail(email)
                .token(token)
                .sentAt(LocalDateTime.now())
                .success(success)
                .errorMessage(errorMessage)
                .build();
        emailLogRepository.save(log);
    }

    private String loadEmailTemplate(String revieweeName, String reviewLink) {
        try {
            String template = Files.readString(Paths.get("src/main/resources/templates/review-invitation.html"));
            return template
                    .replace("{{revieweeName}}", revieweeName)
                    .replace("{{reviewLink}}", reviewLink);
        } catch (Exception e) {
            log.error("Failed to load email template", e);
            // Fallback to simple text
            return String.format(
                    "<html><body><h1>360度评估邀请</h1><p>您被邀请评估 %s</p><p><a href='%s'>点击这里开始评估</a></p></body></html>",
                    revieweeName, reviewLink);
        }
    }
}
