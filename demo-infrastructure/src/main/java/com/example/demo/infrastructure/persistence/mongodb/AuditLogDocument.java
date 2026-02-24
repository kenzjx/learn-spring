package com.example.demo.infrastructure.persistence.mongodb;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Document MongoDB (NoSQL) – audit log, lưu lịch sử thao tác.
 * Oracle (JPA) dùng cho Employee, Department; MongoDB dùng cho audit/event log.
 */
@Document(collection = "audit_logs")
public class AuditLogDocument {

    @Id
    private String id;

    @Indexed
    private String entityType;

    @Indexed
    private String entityId;

    private String action;

    private String payload;

    @Indexed
    private Instant createdAt = Instant.now();

    public AuditLogDocument() {
    }

    public AuditLogDocument(String entityType, String entityId, String action, String payload) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
