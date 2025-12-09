package com.review360.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密工具类
 * 用于生成BCrypt加密的密码
 */
public class PasswordEncoderUtil {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 示例：加密密码 "admin123"
        String rawPassword = "admin123";
        String encodedPassword = encoder.encode(rawPassword);
        
        System.out.println("原始密码: " + rawPassword);
        System.out.println("加密后的密码: " + encodedPassword);
        System.out.println();
        System.out.println("将以下SQL插入到数据库中创建管理员账户：");
        System.out.println("INSERT INTO users (id, username, password_hash, email, role, created_at)");
        System.out.println("VALUES (");
        System.out.println("  UUID(),");
        System.out.println("  'admin',");
        System.out.println("  '" + encodedPassword + "',");
        System.out.println("  'admin@example.com',");
        System.out.println("  'ADMIN',");
        System.out.println("  NOW()");
        System.out.println(");");
    }
}
