package com.paynest.paynest.user.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * The Change password form (user/change-password.jsp).
 * The annotations check each box on its own. Checks that compare boxes or need the saved
 * password (current password correct, new = confirm, new != current) are in ProfileController.
 * Owner: Member A (Sai), M1.
 */
public class ChangePasswordForm {

	@NotBlank(message = "Enter your current password.")
	private String currentPassword;

	@NotBlank(message = "Choose a new password.")
	@Pattern(regexp = "^$|.{8,}", message = "Use at least 8 characters.")
	private String newPassword;

	@NotBlank(message = "Type the new password again.")
	private String confirmPassword;

	public String getCurrentPassword() { return currentPassword; }
	public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
	public String getNewPassword() { return newPassword; }
	public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
	public String getConfirmPassword() { return confirmPassword; }
	public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
