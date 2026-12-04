package com.paynest.paynest.notification.service;

import java.util.List;
import java.util.Optional;

import com.paynest.paynest.notification.model.Announcement;
import com.paynest.paynest.notification.model.AnnouncementForm;

/**
 * Admin announcements: write a draft, then publish it to an audience.
 * Owner: Member A (Sai), M7.
 */
public interface AnnouncementService {

	/** Newest first. */
	List<Announcement> findAll();

	Optional<Announcement> findById(Long id);

	Announcement create(AnnouncementForm form, String createdBy);

	/** Only drafts can be edited; throws IllegalStateException for a published one. */
	Announcement update(Long id, AnnouncementForm form);

	/**
	 * Sends it as a notification to every ACTIVE user in the audience and marks it PUBLISHED.
	 * Returns how many users received it (customers who turned announcements off are skipped).
	 */
	int publish(Long id);
}
