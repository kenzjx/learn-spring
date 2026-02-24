package com.example.demo.infrastructure.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class BackgroundJobService {

    private static final Logger log = LoggerFactory.getLogger(BackgroundJobService.class);

    @Scheduled(fixedRate = 30_000)
    public void runEvery30Seconds() {
        log.debug("[Background] Job chạy mỗi 30s – {}", java.time.Instant.now());
    }

    @Scheduled(cron = "0 * * * * *")
    public void runEveryMinute() {
        log.info("[Background] Job chạy mỗi phút – {}", java.time.LocalDateTime.now());
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    public void runWithDelay() {
        log.debug("[Background] Job fixedDelay 60s – {}", java.time.Instant.now());
    }

    @Async("taskExecutor")
    @Scheduled(fixedRate = 45_000, initialDelay = 5_000)
    public void runAsyncScheduled() {
        String thread = Thread.currentThread().getName();
        log.info("[Async-Scheduled] Chạy bất đồng bộ trên thread {} – {}", thread, java.time.Instant.now());
    }

    @Async("taskExecutor")
    public CompletableFuture<String> runAsyncTask(String input) {
        String thread = Thread.currentThread().getName();
        log.info("[Async] runAsyncTask trên thread {} – input={}", thread, input);
        return CompletableFuture.completedFuture("done: " + input);
    }
}
