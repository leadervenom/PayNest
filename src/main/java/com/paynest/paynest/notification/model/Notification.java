package com.paynest.paynest.notification.model;

import java.time.LocalDateTime;

/**
 * An in-app notification (table "notifications" in Phase 2). Owner: Member A (Sai), M7.
 */
public class Notification {

	private Long id;
	private Long userId;
	private String title;
	private String message;
	private String type; // PAYOUT / WITHDRAWAL / REINVEST / DONATION / ANNOUNCEMENT / SYSTEM
	private String linkUrl;
	private boolean read;
	private LocalDateTime createdAt;

	public Notification() {
	}

	public Notification(Long id, Long userId, String title, String message, String type,
			String linkUrl, boolean read, LocalDateTime createdAt) {
		this.id = id;
		this.userId = userId;
		this.title = title;
		this.message = message;
		this.type = type;
		this.linkUrl = linkUrl;
		this.read = read;
		this.createdAt = createdAt;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
	public String getType() { return type; }
	public void setType(String type) { this.type = type; }
	public String getLinkUrl() { return linkUrl; }
	public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }
	public boolean isRead() { return read; }
	public void setRead(boolean read) { this.read = read; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
