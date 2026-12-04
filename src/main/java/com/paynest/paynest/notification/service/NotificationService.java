package com.paynest.paynest.notification.service;

import java.util.List;
import java.util.Optional;

import com.paynest.paynest.notification.model.Notification;
import com.paynest.paynest.notification.model.NotificationPreferences;

/**
 * INTEGRATION CONTRACT: every module tells the customer something through notify(...).
 * Owner: Member A (Sai), M7.
 *
 * Other modules: prefer the 5-argument version with a type, so the customer's email/SMS
 * preferences are applied, e.g.
 *   notificationService.notify(userId, "PAYOUT", "Payout credited", "RM 820.00 is in your wallet", "/payouts/PN-PO-000123");
 * Types: PAYOUT / WITHDRAWAL / REINVEST / DONATION / ANNOUNCEMENT / SYSTEM
 */
public interface NotificationService {

	// ---- sending (used by every module) ----

	/** Original contract, kept so existing calls still compile. Same as notify(userId, "SYSTEM", ...). */
	void notify(Long userId, String title, String message, String link);

	/**
	 * Sends one notification, using the user's preferences for email/SMS copies.
	 * Returns false only if the user switched this kind off (announcements can be switched off;
	 * money movements never can).
	 */
	boolean notify(Long userId, String type, String title, String message, String link);

	// ---- reading (inbox, bell) ----

	/** All notifications for a user, newest first. */
	List<Notification> findForUser(Long userId);

	/** Only the unread ones, newest first (inbox "Unread" tab). */
	List<Notification> findUnreadForUser(Long userId);

	/** The latest few, for the bell dropdown. */
	List<Notification> latestForUser(Long userId, int limit);

	long countUnread(Long userId);

	/** One notification, but only if it belongs to this user (BR-06). */
	Optional<Notification> findForUser(Long userId, Long notificationId);

	void markRead(Long userId, Long notificationId);

	void markAllRead(Long userId);

	// ---- preferences ----

	/** The saved preferences, or the defaults if the user never changed them. Always a copy. */
	NotificationPreferences getPreferences(Long userId);

	void savePreferences(Long userId, NotificationPreferences preferences);
}
