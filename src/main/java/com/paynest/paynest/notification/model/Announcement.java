package com.paynest.paynest.notification.model;

import java.time.LocalDateTime;

/**
 * A message an admin sends to many users at once (table "announcements" in Phase 2).
 * Life cycle: DRAFT (can still be edited) -> PUBLISHED (sent; read-only from then on).
 * Owner: Member A (Sai), M7.
 */
public class Announcement {

	private Long id;
	private String title;
	private String message;
	private String audience;        // ALL / CUSTOMERS / STAFF
	private String status;          // DRAFT / PUBLISHED
	private String createdBy;       // admin's name
	private LocalDateTime createdAt;
	private LocalDateTime publishedAt;
	private int recipientCount;     // how many users got it when published

	public Announcement() {
	}

	public Announcement(Long id, String title, String message, String audience, String createdBy,
			LocalDateTime createdAt) {
		this.id = id;
		this.title = title;
		this.message = message;
		this.audience = audience;
		this.status = "DRAFT";
		this.createdBy = createdBy;
		this.createdAt = createdAt;
	}

	public boolean isDraft() {
		return "DRAFT".equals(status);
	}

	/** Text shown on screen for the audience code. */
	public String getAudienceLabel() {
		return audienceLabel(audience);
	}

	public static String audienceLabel(String audience) {
		return switch (audience == null ? "" : audience) {
			case "ALL" -> "Everyone";
			case "CUSTOMERS" -> "Customers";
			case "STAFF" -> "Staff (officers and admins)";
			default -> "";
		};
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
	public String getAudience() { return audience; }
	public void setAudience(String audience) { this.audience = audience; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getCreatedBy() { return createdBy; }
	public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	public LocalDateTime getPublishedAt() { return publishedAt; }
	public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
	public int getRecipientCount() { return recipientCount; }
	public void setRecipientCount(int recipientCount) { this.recipientCount = recipientCount; }
}
