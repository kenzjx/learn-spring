package com.example.demo.infrastructure.config;

import com.example.demo.infrastructure.quartz.DemoQuartzJob;
import com.example.demo.infrastructure.quartz.HealthCheckQuartzJob;
import com.example.demo.infrastructure.quartz.OutboxPublisherJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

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

    @Bean
    public Trigger healthCheckQuartzJobTrigger(JobDetail healthCheckQuartzJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(healthCheckQuartzJobDetail)
                .withIdentity("healthCheckQuartzTrigger", "demo")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 * * * * ?"))
                .build();
    }

    @Bean
    @ConditionalOnBean(KafkaTemplate.class)
    public JobDetail outboxPublisherJobDetail() {
        return JobBuilder.newJob(OutboxPublisherJob.class)
                .withIdentity("outboxPublisherJob", "demo")
                .withDescription("Outbox pattern – đọc PENDING, publish lên Kafka")
                .storeDurably()
                .build();
    }

    @Bean
    @ConditionalOnBean(KafkaTemplate.class)
    public Trigger outboxPublisherJobTrigger(JobDetail outboxPublisherJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(outboxPublisherJobDetail)
                .withIdentity("outboxPublisherTrigger", "demo")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(10)
                        .repeatForever())
                .build();
    }
}
