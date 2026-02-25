package com.example.demo.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Exposes Jackson 2 ObjectMapper as a bean (e.g. for DualWriteController).
 * Spring Boot 4 may auto-configure Jackson 3 only; this provides the legacy type when needed.
 */
@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
