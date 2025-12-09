package com.review360.service;

import com.review360.dto.AuthResponse;
import com.review360.dto.LoginRequest;
import com.review360.entity.User;

public interface AuthService {
    
    AuthResponse login(LoginRequest request);
    
    User validateToken(String token);
    
    void logout(String token);
    
    void lockAccount(String userId, int durationMinutes);
    
    boolean isAccountLocked(String userId);
}
