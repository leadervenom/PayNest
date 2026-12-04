package com.paynest.paynest.notification.service;

import java.util.List;
import java.util.Optional;

import com.paynest.paynest.notification.model.Notification;

/**
 * INTEGRATION CONTRACT: every module tells the customer something through notify(...).
 * Owner: Member A (Sai), M7.
 */
public interface NotificationService {

	/** e.g. notify(aminahId, "Payout credited", "RM 820.00 is in your wallet", "/payouts/PN-PO-000123") */
	void notify(Long userId, String title, String message, String link);

	/** All notifications for a user, newest first. */
	List<Notification> findForUser(Long userId);

	/** The latest few, for the bell dropdown. */
	List<Notification> latestForUser(Long userId, int limit);

	long countUnread(Long userId);

	Optional<Notification> findForUser(Long userId, Long notificationId);

	void markRead(Long userId, Long notificationId);

	void markAllRead(Long userId);
}
