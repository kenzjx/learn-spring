package com.example.demo.config;

import com.example.demo.quartz.DemoQuartzJob;
import com.example.demo.quartz.HealthCheckQuartzJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình Quartz – đăng ký JobDetail và Trigger.
 * Spring Boot tự đưa các bean JobDetail/Trigger vào Scheduler.
 */
@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail demoQuartzJobDetail() {
        return JobBuilder.newJob(DemoQuartzJob.class)
                .withIdentity("demoQuartzJob", "demo")
                .withDescription("Job Quartz mẫu – chạy mỗi 30 giây")
                .storeDurably()
                .build();
    }

    /** Trigger: chạy mỗi 30 giây. */
    @Bean
    public Trigger demoQuartzJobTrigger(JobDetail demoQuartzJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(demoQuartzJobDetail)
                .withIdentity("demoQuartzTrigger", "demo")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(30)
                        .repeatForever())
                .build();
    }

    @Bean
    public JobDetail healthCheckQuartzJobDetail() {
        return JobBuilder.newJob(HealthCheckQuartzJob.class)
                .withIdentity("healthCheckQuartzJob", "demo")
                .withDescription("Job Quartz cron – mỗi phút")
                .storeDurably()
                .build();
    }

    /** Trigger: cron mỗi phút (giây thứ 0). */
    @Bean
    public Trigger healthCheckQuartzJobTrigger(JobDetail healthCheckQuartzJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(healthCheckQuartzJobDetail)
                .withIdentity("healthCheckQuartzTrigger", "demo")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 * * * * ?"))
                .build();
    }
}
