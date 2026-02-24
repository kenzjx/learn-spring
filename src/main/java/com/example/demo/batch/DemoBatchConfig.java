package com.example.demo.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

/**
 * Spring Batch job mẫu: chunk với Reader → Processor → Writer.
 * Chạy 1 lần sau khi app start (xem BatchJobRunner).
 */
@Configuration
public class DemoBatchConfig {

    @Bean
    public ItemReader<Integer> demoItemReader() {
        return new ListItemReader<>(List.of(1, 2, 3, 4, 5));
    }

    @Bean
    public ItemProcessor<Integer, String> demoItemProcessor() {
        return item -> "Processed(" + item + ") = " + (item * 2);
    }

    @Bean
    public ItemWriter<String> demoItemWriter() {
        return chunk -> chunk.getItems().forEach(
                item -> org.slf4j.LoggerFactory.getLogger(DemoBatchConfig.class)
                        .info("[Batch Writer] {}", item));
    }

    @Bean
    public Step demoStep(JobRepository jobRepository, PlatformTransactionManager txManager,
                         ItemReader<Integer> demoItemReader,
                         ItemProcessor<Integer, String> demoItemProcessor,
                         ItemWriter<String> demoItemWriter) {
        return new StepBuilder("demoStep", jobRepository)
                .<Integer, String>chunk(2, txManager)
                .reader(demoItemReader)
                .processor(demoItemProcessor)
                .writer(demoItemWriter)
                .build();
    }

    @Bean
    public Job demoJob(JobRepository jobRepository, Step demoStep) {
        return new JobBuilder("demoJob", jobRepository)
                .start(demoStep)
                .build();
    }
}
