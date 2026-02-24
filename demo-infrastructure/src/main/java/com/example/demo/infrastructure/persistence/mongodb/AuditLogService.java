package com.example.demo.infrastructure.persistence.mongodb;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service ghi/đọc audit log từ MongoDB (NoSQL).
 * Demo: Oracle = Employee/Department, MongoDB = AuditLog.
 */
@Service
public class AuditLogService {

    private final AuditLogMongoRepository repository;

    public AuditLogService(AuditLogMongoRepository repository) {
        this.repository = repository;
    }

    public AuditLogDocument save(String entityType, String entityId, String action, String payload) {
        return repository.save(new AuditLogDocument(entityType, entityId, action, payload));
    }

    public List<AuditLogDocument> findLatest(int size) {
        return repository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, size)).getContent();
    }

    public Page<AuditLogDocument> findAll(Pageable pageable) {
        return repository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public List<AuditLogDocument> findByEntityType(String entityType, int size) {
        return repository.findByEntityTypeOrderByCreatedAtDesc(entityType, PageRequest.of(0, size));
    }
}
