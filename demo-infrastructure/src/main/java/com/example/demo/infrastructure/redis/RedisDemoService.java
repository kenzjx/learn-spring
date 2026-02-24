package com.example.demo.infrastructure.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

/**
 * Demo dùng Redis trong dự án demo (cache / key-value đơn giản).
 * Chạy Redis: docker compose up -d (redis)
 */
@Service
public class RedisDemoService {

    private static final String PREFIX = "demo:";
    private static final Duration TTL = Duration.ofHours(1);

    private final StringRedisTemplate redis;

    public RedisDemoService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void set(String key, String value) {
        redis.opsForValue().set(PREFIX + key, value, TTL);
    }

    public Optional<String> get(String key) {
        String v = redis.opsForValue().get(PREFIX + key);
        return Optional.ofNullable(v);
    }

    public void delete(String key) {
        redis.delete(PREFIX + key);
    }
}
