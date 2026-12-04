package com.paynest.paynest.user.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The editable part of "My profile" (user/profile.jsp).
 * Only name and phone can change here. Email and NRIC identify the person, so they are shown
 * read-only; changing them would need an officer to verify documents.
 * Owner: Member A (Sai), M1.
 */
public class ProfileForm {

	@NotBlank(message = "Enter your full name.")
	@Size(max = 100, message = "Name is too long (max 100 characters).")
	private String fullName;

	// Same phone rule as RegisterForm; "^$|" lets @NotBlank report an empty box (one message only)
	@NotBlank(message = "Enter your mobile number.")
	@Pattern(regexp = "^$|01\\d[- ]?\\d{3,4}[ ]?\\d{4}", message = "Use a Malaysian mobile number, e.g. 012-345 6789.")
	private String phone;

	public ProfileForm() {
	}

	/** Pre-fills the form with what is saved now, so the page opens with the current values. */
	public static ProfileForm from(User user) {
		ProfileForm f = new ProfileForm();
		f.setFullName(user.getFullName());
		f.setPhone(user.getPhone());
		return f;
	}

	public String getFullName() { return fullName; }
	public void setFullName(String fullName) { this.fullName = fullName; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
}
