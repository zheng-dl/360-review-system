package com.review360.config;

import com.review360.entity.User;
import com.review360.entity.UserRole;
import com.review360.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            log.info("Initializing test data...");

            createRevieweeIfNotExists("zhangsan", "zhangsan@example.com", "123456");
            createRevieweeIfNotExists("lisi", "lisi@example.com", "123456");
            createRevieweeIfNotExists("wangwu", "wangwu@example.com", "123456");
            createRevieweeIfNotExists("zhaoliu", "zhaoliu@example.com", "123456");
            createRevieweeIfNotExists("qianqi", "qianqi@example.com", "123456");

            // Ensure config admin exists too
            createAdminIfNotExists("admin", "admin@review360.com", "admin123");

            log.info("Test data initialization completed.");
        };
    }

    private void createRevieweeIfNotExists(String username, String email, String password) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User user = User.builder()
                    .username(username)
                    .email(email)
                    .passwordHash(passwordEncoder.encode(password))
                    .role(UserRole.REVIEWEE)
                    .createdAt(LocalDateTime.now())
                    .build();
            userRepository.save(user);
            log.info("Created test user: {}", username);
        }
    }

    private void createAdminIfNotExists(String username, String email, String password) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User user = User.builder()
                    .username(username)
                    .email(email)
                    .passwordHash(passwordEncoder.encode(password))
                    .role(UserRole.ADMIN)
                    .createdAt(LocalDateTime.now())
                    .build();
            userRepository.save(user);
            log.info("Created admin user: {}", username);
        }
    }
}
