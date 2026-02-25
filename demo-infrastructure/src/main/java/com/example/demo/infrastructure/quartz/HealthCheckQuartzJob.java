package com.example.demo.infrastructure.quartz;

import org.springframework.lang.Nullable;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class HealthCheckQuartzJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckQuartzJob.class);

    @Override
    public void execute(@Nullable JobExecutionContext context) throws JobExecutionException {
        if (context == null) return;
        log.debug("[Quartz] HealthCheckQuartzJob – {}", context.getFireTime());
    }
}
