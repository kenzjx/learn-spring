package com.example.demo.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topic.outbox:outbox-events}")
    private String outboxTopic;

    /** Topic name cho OutboxPublisherJob (có thể override trong yml). */
    public String getOutboxTopic() {
        return outboxTopic;
    }
}
