package com.example.demo.infrastructure.quartz;

import org.springframework.lang.Nullable;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DemoQuartzJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(DemoQuartzJob.class);

    @Override
    public void execute(@Nullable JobExecutionContext context) throws JobExecutionException {
        if (context == null) return;
        String triggerKey = context.getTrigger().getKey().getName();
        log.info("[Quartz] DemoQuartzJob chạy – trigger={}, fireTime={}",
                triggerKey, context.getFireTime());
    }
}
