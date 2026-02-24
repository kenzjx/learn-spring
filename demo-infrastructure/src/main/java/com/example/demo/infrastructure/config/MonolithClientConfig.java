package com.example.demo.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * RestTemplate gọi monolith – cấu hình timeout (connect + read).
 */
@Configuration
public class MonolithClientConfig {

    @Bean(name = "monolithRestTemplate")
    public RestTemplate monolithRestTemplate(
            @Value("${app.monolith.rest-timeout-connect-ms:3000}") int connectTimeoutMs,
            @Value("${app.monolith.rest-timeout-read-ms:5000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return new RestTemplate(factory);
    }
}
