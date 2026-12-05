package com.paynest.paynest.compliance.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.compliance.model.AuditEntry;

@Service
public class AuditServiceImpl implements AuditService {
    private static final Logger LOG = LoggerFactory.getLogger(AuditServiceImpl.class);
    private final List<AuditEntry> entries = new ArrayList<>(List.of(
            new AuditEntry(DemoData.FARID_ID, "PAYOUT_CREATED", "PAYOUT", DemoData.GOLDEN_PAYOUT_NO,
                    "CLAIM RM 820.00", LocalDateTime.of(2026, 11, 20, 8, 0)),
            new AuditEntry(DemoData.SARA_ID, "PAYOUT_APPROVED", "PAYOUT", DemoData.GOLDEN_PAYOUT_NO,
                    "CREDITED", LocalDateTime.of(2026, 11, 20, 9, 0))));

    @Override
    public synchronized void log(Long actorId, String action, String entityType, String entityId, String details) {
        entries.add(new AuditEntry(actorId, action, entityType, entityId, details,
                LocalDateTime.now(ZoneId.of("Asia/Kuala_Lumpur"))));
        LOG.info("AUDIT actor={} action={} entity={}:{} {}", actorId, action, entityType, entityId, details);
    }

    @Override
    public synchronized List<AuditEntry> findAll() {
        return List.copyOf(entries.reversed());
    }
}
