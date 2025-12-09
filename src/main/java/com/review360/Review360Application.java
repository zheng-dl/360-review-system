package com.review360;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class Review360Application {
    
    public static void main(String[] args) {
        SpringApplication.run(Review360Application.class, args);
    }
}
