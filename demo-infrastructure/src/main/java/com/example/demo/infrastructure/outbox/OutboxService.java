package com.example.demo.infrastructure.outbox;

import com.example.demo.infrastructure.persistence.entity.OutboxEventEntity;
import com.example.demo.infrastructure.persistence.jpa.OutboxEventJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ghi event vào outbox (gọi trong cùng transaction với nghiệp vụ).
 * Quartz job sẽ đọc PENDING và publish lên Kafka.
 */
@Service
public class OutboxService {

    private final OutboxEventJpaRepository repository;

    public OutboxService(OutboxEventJpaRepository repository) {
        this.repository = repository;
    }

    @Transactional(rollbackFor = Exception.class)
    public OutboxEventEntity append(String aggregateType, String aggregateId, String eventType, String payload) {
        OutboxEventEntity e = new OutboxEventEntity();
        e.setAggregateType(aggregateType);
        e.setAggregateId(aggregateId);
        e.setEventType(eventType);
        e.setPayload(payload);
        e.setStatus("PENDING");
        return repository.save(e);
    }
}
