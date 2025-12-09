package com.review360.service.impl;

import com.review360.dto.AuthResponse;
import com.review360.dto.LoginRequest;
import com.review360.entity.LoginAttempt;
import com.review360.entity.User;
import com.review360.exception.AuthenticationException;
import com.review360.exception.ErrorCode;
import com.review360.repository.LoginAttemptRepository;
import com.review360.repository.UserRepository;
import com.review360.service.AuthService;
import com.review360.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    @Value("${jwt.expiration}")
    private Long jwtExpiration;
    
    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final int LOCK_DURATION_MINUTES = 15;
    
    // In-memory store for locked accounts (in production, use Redis or database)
    private final Map<String, LocalDateTime> lockedAccounts = new HashMap<>();
    
    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthenticationException(
                        ErrorCode.AUTH_INVALID_CREDENTIALS,
                        "Invalid username or password"
                ));
        
        // Check if account is locked
        if (isAccountLocked(user.getId())) {
            throw new AuthenticationException(
                    ErrorCode.AUTH_ACCOUNT_LOCKED,
                    "Account is temporarily locked due to multiple failed login attempts"
            );
        }
        
        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            recordFailedAttempt(user);
            checkAndLockAccount(user);
            throw new AuthenticationException(
                    ErrorCode.AUTH_INVALID_CREDENTIALS,
                    "Invalid username or password"
            );
        }
        
        // Record successful attempt
        recordSuccessfulAttempt(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        
        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .expiresIn(jwtExpiration)
                .build();
    }
    
    @Override
    public User validateToken(String token) {
        try {
            String username = jwtUtil.extractUsername(token);
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new AuthenticationException(
                            ErrorCode.AUTH_INVALID_TOKEN,
                            "Invalid token"
                    ));
            
            if (!jwtUtil.validateToken(token, username)) {
                throw new AuthenticationException(
                        ErrorCode.AUTH_INVALID_TOKEN,
                        "Token is expired or invalid"
                );
            }
            
            return user;
        } catch (Exception e) {
            throw new AuthenticationException(
                    ErrorCode.AUTH_INVALID_TOKEN,
                    "Invalid token",
                    e
            );
        }
    }
    
    @Override
    public void logout(String token) {
        // In a production system, you would add the token to a blacklist
        // For now, we just log the logout
        log.info("User logged out");
    }
    
    @Override
    public void lockAccount(String userId, int durationMinutes) {
        LocalDateTime unlockTime = LocalDateTime.now().plusMinutes(durationMinutes);
        lockedAccounts.put(userId, unlockTime);
        log.warn("Account {} locked until {}", userId, unlockTime);
    }
    
    @Override
    public boolean isAccountLocked(String userId) {
        LocalDateTime unlockTime = lockedAccounts.get(userId);
        if (unlockTime == null) {
            return false;
        }
        
        if (LocalDateTime.now().isAfter(unlockTime)) {
            lockedAccounts.remove(userId);
            return false;
        }
        
        return true;
    }
    
    private void recordFailedAttempt(User user) {
        LoginAttempt attempt = LoginAttempt.builder()
                .user(user)
                .attemptTime(LocalDateTime.now())
                .success(false)
                .build();
        loginAttemptRepository.save(attempt);
    }
    
    private void recordSuccessfulAttempt(User user) {
        LoginAttempt attempt = LoginAttempt.builder()
                .user(user)
                .attemptTime(LocalDateTime.now())
                .success(true)
                .build();
        loginAttemptRepository.save(attempt);
    }
    
    private void checkAndLockAccount(User user) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(LOCK_DURATION_MINUTES);
        long failedAttempts = loginAttemptRepository.countFailedAttemptsSince(user, since);
        
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            lockAccount(user.getId(), LOCK_DURATION_MINUTES);
        }
    }
}
