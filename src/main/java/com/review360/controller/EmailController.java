package com.review360.controller;

import com.review360.entity.EmailLog;
import com.review360.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/emails")
@RequiredArgsConstructor
public class EmailController {
    
    private final EmailService emailService;
    
    @PostMapping("/tokens/{tokenId}/resend")
    public ResponseEntity<Void> resendInvitation(@PathVariable String tokenId) {
        emailService.resendInvitation(tokenId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/logs")
    public ResponseEntity<List<EmailLog>> getEmailLogs() {
        List<EmailLog> logs = emailService.getEmailLogs();
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/logs/failed")
    public ResponseEntity<List<EmailLog>> getFailedEmails() {
        List<EmailLog> logs = emailService.getFailedEmails();
        return ResponseEntity.ok(logs);
    }
}
