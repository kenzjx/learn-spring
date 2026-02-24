package com.example.demo.quartz;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Job Quartz mẫu – chạy theo lịch do Trigger định nghĩa.
 * Instance được tạo bởi Spring (SpringBeanJobFactory) nên có thể @Autowired các bean khác.
 */
@Component
public class DemoQuartzJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(DemoQuartzJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        String triggerKey = context.getTrigger().getKey().getName();
        log.info("[Quartz] DemoQuartzJob chạy – trigger={}, fireTime={}",
                triggerKey, context.getFireTime());
    }
}
