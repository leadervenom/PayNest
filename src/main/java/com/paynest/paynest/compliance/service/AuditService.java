package com.paynest.paynest.compliance.service;

/**
 * INTEGRATION CONTRACT: every state change writes one audit entry (BR-10).
 * Owner: Member C (Tarin). Every module's service calls log(...).
 */
public interface AuditService {

	/** e.g. log(farid.getId(), "PAYOUT_CREATED", "PAYOUT", "PN-PO-000123", "CLAIM RM 820.00") */
	void log(Long actorId, String action, String entityType, String entityId, String details);
}
