package com.example.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Job chạy nền – tương tự IHostedService / BackgroundService bên ASP.NET Core.
 * Dùng ThreadPoolTaskScheduler (SchedulingConfig) + @Async cho job bất đồng bộ.
 */
@Service
public class BackgroundJobService {

    private static final Logger log = LoggerFactory.getLogger(BackgroundJobService.class);

    @Scheduled(fixedRate = 30_000)
    public void runEvery30Seconds() {
        log.debug("[Background] Job chạy mỗi 30s (scheduler pool) – {}", java.time.Instant.now());
    }

    @Scheduled(cron = "0 * * * * *")
    public void runEveryMinute() {
        log.info("[Background] Job chạy mỗi phút – {}", java.time.LocalDateTime.now());
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    public void runWithDelay() {
        log.debug("[Background] Job fixedDelay 60s – {}", java.time.Instant.now());
    }

    /**
     * @Async + @Scheduled: lịch chạy trên scheduler pool, thân method chạy trên async pool (taskExecutor).
     * Method trả về ngay, công việc nặng chạy bất đồng bộ.
     */
    @Async("taskExecutor")
    @Scheduled(fixedRate = 45_000, initialDelay = 5_000)
    public void runAsyncScheduled() {
        String thread = Thread.currentThread().getName();
        log.info("[Async-Scheduled] Chạy bất đồng bộ trên thread {} – {}", thread, java.time.Instant.now());
    }

    /**
     * Gọi từ code bất kỳ – chạy async, không block.
     */
    @Async("taskExecutor")
    public CompletableFuture<String> runAsyncTask(String input) {
        String thread = Thread.currentThread().getName();
        log.info("[Async] runAsyncTask trên thread {} – input={}", thread, input);
        return CompletableFuture.completedFuture("done: " + input);
    }
}
