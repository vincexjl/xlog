package com.blog.xlog.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成 admin123 的哈希
        String password = "admin123";
        String hashed = encoder.encode(password);
        
        System.out.println("原始密码: " + password);
        System.out.println("BCrypt哈希: " + hashed);
        System.out.println("\nSQL更新语句:");
        System.out.println("UPDATE user SET password = '" + hashed + "' WHERE username = 'admin';");
        
        // 验证
        boolean matches = encoder.matches(password, hashed);
        System.out.println("\n验证结果: " + (matches ? "成功" : "失败"));
    }
}
