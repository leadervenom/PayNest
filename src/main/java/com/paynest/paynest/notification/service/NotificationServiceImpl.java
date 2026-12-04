package com.paynest.paynest.notification.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.notification.model.Notification;

/**
 * Phase 1: notifications live in memory, seeded with demo data.
 * Phase 2: the same methods call NotificationDao instead. Owner: Member A (Sai).
 */
@Service
public class NotificationServiceImpl implements NotificationService {

	private final List<Notification> store = new CopyOnWriteArrayList<>();
	private final AtomicLong nextId = new AtomicLong(1);

	public NotificationServiceImpl() {
		LocalDateTime t = LocalDateTime.of(2026, 12, 1, 10, 15);
		seed(DemoData.AMINAH_ID, "Welcome to PayNest",
				"Your Etiqa payouts will land here. Activate your wallet to start using them.",
				"SYSTEM", "/wallet", true, t.minusDays(20));
		seed(DemoData.AMINAH_ID, "Payout approved",
				"Your hospitalisation claim " + DemoData.GOLDEN_PAYOUT_NO + " has been approved.",
				"PAYOUT", "/payouts/" + DemoData.GOLDEN_PAYOUT_NO, true, t.minusMinutes(5));
		seed(DemoData.AMINAH_ID, "RM 820.00 credited to your wallet",
				"Claim payout " + DemoData.GOLDEN_PAYOUT_NO + " is now in your PayNest wallet. "
						+ "You can withdraw, reinvest or donate it.",
				"PAYOUT", "/payouts/" + DemoData.GOLDEN_PAYOUT_NO, false, t);
		seed(DemoData.DANIEL_ID, "Cashback for Driving Less",
				"Your quarterly cashback has been submitted for approval.",
				"PAYOUT", "/payouts", false, t.minusDays(2));
		seed(DemoData.SARA_ID, "Payout awaiting your approval",
				DemoData.GOLDEN_PAYOUT_NO + " (CLAIM, RM 820.00) was created by Farid.",
				"PAYOUT", "/officer/approvals", false, t.minusMinutes(30));
		seed(DemoData.LIM_ID, "Reconciliation mismatch",
				"Yesterday's reconciliation run found 1 mismatch.",
				"SYSTEM", "/compliance/reconciliation", false, t.minusHours(3));
	}

	private void seed(Long userId, String title, String message, String type, String link,
			boolean read, LocalDateTime at) {
		store.add(new Notification(nextId.getAndIncrement(), userId, title, message, type, link, read, at));
	}

	@Override
	public void notify(Long userId, String title, String message, String link) {
		seed(userId, title, message, "SYSTEM", link, false, LocalDateTime.now());
	}

	@Override
	public List<Notification> findForUser(Long userId) {
		return store.stream()
				.filter(n -> n.getUserId().equals(userId))
				.sorted(Comparator.comparing(Notification::getCreatedAt).reversed())
				.toList();
	}

	@Override
	public List<Notification> latestForUser(Long userId, int limit) {
		return findForUser(userId).stream().limit(limit).toList();
	}

	@Override
	public long countUnread(Long userId) {
		return store.stream().filter(n -> n.getUserId().equals(userId) && !n.isRead()).count();
	}

	/** Only returns the notification if it belongs to this user (BR-06). */
	@Override
	public Optional<Notification> findForUser(Long userId, Long notificationId) {
		return store.stream()
				.filter(n -> n.getId().equals(notificationId) && n.getUserId().equals(userId))
				.findFirst();
	}

	@Override
	public void markRead(Long userId, Long notificationId) {
		findForUser(userId, notificationId).ifPresent(n -> n.setRead(true));
	}

	@Override
	public void markAllRead(Long userId) {
		findForUser(userId).forEach(n -> n.setRead(true));
	}
}
