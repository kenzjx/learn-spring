package com.example.demo.infrastructure.quartz;

import com.example.demo.infrastructure.config.KafkaConfig;
import com.example.demo.infrastructure.persistence.entity.OutboxEventEntity;
import com.example.demo.infrastructure.persistence.jpa.OutboxEventJpaRepository;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Outbox pattern: đọc event PENDING từ bảng OUTBOX_EVENT, gửi lên Kafka, đánh dấu PUBLISHED.
 */
@Component
public class OutboxPublisherJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisherJob.class);

    private final OutboxEventJpaRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final KafkaConfig kafkaConfig;

    public OutboxPublisherJob(OutboxEventJpaRepository repository,
                              KafkaTemplate<String, String> kafkaTemplate,
                              KafkaConfig kafkaConfig) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaConfig = kafkaConfig;
    }

    @Override
    @Transactional
    public void execute(JobExecutionContext context) throws JobExecutionException {
        List<OutboxEventEntity> pending = repository.findByStatusOrderByCreatedAtAsc("PENDING");
        if (pending.isEmpty()) {
            return;
        }
        String topic = kafkaConfig.getOutboxTopic();
        for (OutboxEventEntity event : pending) {
            try {
                String key = event.getAggregateId() != null ? event.getAggregateId() : String.valueOf(event.getId());
                String value = event.getPayload() != null ? event.getPayload() : "";
                kafkaTemplate.send(topic, key, value).get();
                repository.markPublished(event.getId(), Instant.now());
                log.debug("[Outbox] Đã publish event id={} lên topic {}", event.getId(), topic);
            } catch (Exception e) {
                log.warn("[Outbox] Lỗi publish event id={}: {}", event.getId(), e.getMessage());
            }
        }
    }
}
