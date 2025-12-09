package com.review360.repository;

import com.review360.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, String> {
    
    List<EmailLog> findByRecipientEmail(String recipientEmail);
    
    List<EmailLog> findByTokenId(String tokenId);
    
    List<EmailLog> findBySuccess(Boolean success);
}
