package com.example.demo.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Chạy job Batch mẫu 1 lần sau khi app khởi động (có thể đổi thành @Scheduled).
 */
@Component
public class BatchJobRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BatchJobRunner.class);

    private final JobLauncher jobLauncher;
    private final Job demoJob;

    public BatchJobRunner(JobLauncher jobLauncher, Job demoJob) {
        this.jobLauncher = jobLauncher;
        this.demoJob = demoJob;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            jobLauncher.run(demoJob, new JobParametersBuilder()
                    .addLong("runId", System.currentTimeMillis())
                    .toJobParameters());
            log.info("[Batch] demoJob đã chạy xong.");
        } catch (Exception e) {
            log.warn("[Batch] Không chạy được demoJob (có thể chưa có bảng BATCH_*): {}", e.getMessage());
        }
    }
}
