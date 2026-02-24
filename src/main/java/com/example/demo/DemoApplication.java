package com.example.demo;

import com.example.demo.config.FlywayRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        // Chạy Flyway trước mọi thứ (đọc config từ yml, không phụ thuộc Spring)
        FlywayRunner.run();
        SpringApplication.run(DemoApplication.class, args);
    }
}
