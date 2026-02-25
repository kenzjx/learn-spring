package com.example.demo.api;

import com.example.demo.api.config.FlywayRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.example.demo")
@EntityScan("com.example.demo.infrastructure.persistence.entity")
@EnableJpaRepositories("com.example.demo.infrastructure.persistence.jpa")
@EnableMongoRepositories("com.example.demo.infrastructure.persistence.mongodb")
@EnableScheduling
@EnableAsync
public class DemoApplication {

    public static void main(String[] args) {
        FlywayRunner.run();
        SpringApplication.run(DemoApplication.class, args);
    }
}
