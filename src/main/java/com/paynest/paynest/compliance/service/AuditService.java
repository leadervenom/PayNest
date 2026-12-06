package com.paynest.paynest.compliance.service;

import java.util.List;

import com.paynest.paynest.compliance.model.AuditEntry;

public interface AuditService {
    void log(Long actorId, String action, String entityType, String entityId, String details);

    List<AuditEntry> findAll();
}
