package com.paynest.paynest.compliance.model;

import java.time.LocalDateTime;

public record AuditEntry(Long actorId,
        String action, String entityType, String entityId, String details, LocalDateTime occurredAt) {
    public Long getActorId() { return actorId; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public String getDetails() { return details; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
}
