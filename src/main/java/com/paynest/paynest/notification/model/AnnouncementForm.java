package com.paynest.paynest.notification.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The admin's New / Edit announcement form (admin/announcements/form.jsp).
 * Owner: Member A (Sai), M7.
 */
public class AnnouncementForm {

	private Long id;   // null = new

	@NotBlank(message = "Enter a title.")
	@Size(max = 120, message = "Keep the title under 120 characters.")
	private String title;

	@NotBlank(message = "Enter the message.")
	@Size(max = 1000, message = "Keep the message under 1,000 characters.")
	private String message;

	@NotBlank(message = "Choose who receives it.")
	@Pattern(regexp = "^$|ALL|CUSTOMERS|STAFF", message = "Choose who receives it.")
	private String audience = "ALL";

	public boolean isNew() {
		return id == null;
	}

	public static AnnouncementForm from(Announcement a) {
		AnnouncementForm f = new AnnouncementForm();
		f.setId(a.getId());
		f.setTitle(a.getTitle());
		f.setMessage(a.getMessage());
		f.setAudience(a.getAudience());
		return f;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
	public String getAudience() { return audience; }
	public void setAudience(String audience) { this.audience = audience; }
}
