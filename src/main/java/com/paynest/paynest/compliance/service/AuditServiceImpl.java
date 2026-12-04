package com.paynest.paynest.compliance.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * PLACEHOLDER from the skeleton: writes audit entries to the console only.
 * Member C (Tarin): replace with the real Phase 1 demo implementation.
 */
@Service
public class AuditServiceImpl implements AuditService {

	private static final Logger log = LoggerFactory.getLogger(AuditServiceImpl.class);

	@Override
	public void log(Long actorId, String action, String entityType, String entityId, String details) {
		log.info("AUDIT actor={} action={} entity={}:{} {}", actorId, action, entityType, entityId, details);
	}
}
