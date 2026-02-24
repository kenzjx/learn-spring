package com.example.demo.quartz;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Job Quartz mẫu thứ hai – ví dụ cron mỗi phút (giây 0).
 */
@Component
public class HealthCheckQuartzJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckQuartzJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.debug("[Quartz] HealthCheckQuartzJob – {}", context.getFireTime());
    }
}
