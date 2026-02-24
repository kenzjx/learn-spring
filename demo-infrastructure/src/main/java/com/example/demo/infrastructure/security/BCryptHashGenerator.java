package com.example.demo.infrastructure.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Chạy main() để in BCrypt hash cho seed Flyway (copy vào V5__seed_sample_data.sql).
 * Usage: run main hoặc từ test.
 */
public class BCryptHashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        System.out.println("admin123 => " + encoder.encode("admin123"));
        System.out.println("user123  => " + encoder.encode("user123"));
    }
}
