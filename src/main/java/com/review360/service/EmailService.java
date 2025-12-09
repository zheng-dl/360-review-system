package com.review360.service;

import com.review360.entity.EmailLog;

import java.util.List;

public interface EmailService {
    
    void sendReviewInvitation(String email, String token, String revieweeName);
    
    void resendInvitation(String tokenId);
    
    List<EmailLog> getEmailLogs();
    
    List<EmailLog> getFailedEmails();
}
