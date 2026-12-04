package com.paynest.paynest.notification.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.model.Role;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.notification.model.Announcement;
import com.paynest.paynest.notification.model.AnnouncementForm;
import com.paynest.paynest.user.model.User;
import com.paynest.paynest.user.service.UserService;

/**
 * Phase 1: announcements live in memory. Phase 2: AnnouncementDao.
 * Publishing re-uses NotificationService.notify(...), so announcements appear in the bell and inbox
 * like any other notification. Owner: Member A (Sai), M7.
 */
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

	private final List<Announcement> store = new CopyOnWriteArrayList<>();
	private final AtomicLong nextId = new AtomicLong(1);
	private final UserService userService;
	private final NotificationService notificationService;

	public AnnouncementServiceImpl(UserService userService, NotificationService notificationService) {
		this.userService = userService;
		this.notificationService = notificationService;

		// Demo data: one already sent, one draft waiting
		Announcement sent = new Announcement(nextId.getAndIncrement(), "PayNest is live",
				"You can now receive Etiqa payouts straight into your PayNest wallet.",
				"ALL", "Ms Lim Siew Hoon", LocalDateTime.of(2026, 11, 20, 9, 0));
		sent.setStatus("PUBLISHED");
		sent.setPublishedAt(LocalDateTime.of(2026, 11, 20, 9, 5));
		sent.setRecipientCount(5);
		store.add(sent);
		store.add(new Announcement(nextId.getAndIncrement(), "Scheduled maintenance",
				"PayNest will be unavailable on Sunday 13 Dec 2026 from 1:00 AM to 3:00 AM.",
				"ALL", "Ms Lim Siew Hoon", LocalDateTime.of(2026, 12, 3, 16, 30)));
	}

	@Override
	public List<Announcement> findAll() {
		return store.stream().sorted(Comparator.comparing(Announcement::getCreatedAt).reversed()).toList();
	}

	@Override
	public Optional<Announcement> findById(Long id) {
		return store.stream().filter(a -> a.getId().equals(id)).findFirst();
	}

	@Override
	public Announcement create(AnnouncementForm form, String createdBy) {
		Announcement a = new Announcement(nextId.getAndIncrement(), form.getTitle().trim(), form.getMessage().trim(),
				form.getAudience(), createdBy, LocalDateTime.now());
		store.add(a);
		return a;
	}

	@Override
	public Announcement update(Long id, AnnouncementForm form) {
		Announcement a = getOrThrow(id);
		if (!a.isDraft()) {
			throw new IllegalStateException("Announcement " + id + " is already published");
		}
		a.setTitle(form.getTitle().trim());
		a.setMessage(form.getMessage().trim());
		a.setAudience(form.getAudience());
		return a;
	}

	@Override
	public int publish(Long id) {
		Announcement a = getOrThrow(id);
		if (!a.isDraft()) {
			throw new IllegalStateException("Announcement " + id + " is already published");
		}
		int delivered = 0;
		for (User u : userService.findAll()) {
			if ("ACTIVE".equals(u.getStatus()) && inAudience(u, a.getAudience())
					&& notificationService.notify(u.getId(), "ANNOUNCEMENT", a.getTitle(), a.getMessage(), null)) {
				delivered++;
			}
		}
		a.setStatus("PUBLISHED");
		a.setPublishedAt(LocalDateTime.now());
		a.setRecipientCount(delivered);
		return delivered;
	}

	private static boolean inAudience(User u, String audience) {
		return switch (audience) {
			case "CUSTOMERS" -> u.getRole() == Role.CUSTOMER;
			case "STAFF" -> u.getRole() != Role.CUSTOMER;
			default -> true;   // ALL
		};
	}

	private Announcement getOrThrow(Long id) {
		return findById(id).orElseThrow(() -> new NotFoundException("Announcement " + id + " not found"));
	}
}
