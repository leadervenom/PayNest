package com.paynest.paynest.user.model;

import com.paynest.paynest.common.model.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The admin's "New user" / "Edit user" form (admin/users/form.jsp).
 * One class for both: id == null means "new". The starting password is only asked for
 * when creating; the controller checks that (an annotation can't know which mode we're in).
 * Owner: Member A (Sai), M1.
 */
public class UserForm {

	private Long id;   // null = creating a new user; set = editing that user

	@NotNull(message = "Choose a role.")
	private Role role;

	@NotBlank(message = "Enter the full name.")
	@Size(max = 100, message = "Name is too long (max 100 characters).")
	private String fullName;

	@NotBlank(message = "Enter the NRIC number.")
	@Pattern(regexp = "^$|\\d{6}-\\d{2}-\\d{4}", message = "Use the format 720415-10-5566.")
	private String nric;

	@NotBlank(message = "Enter the email address.")
	@Email(message = "Enter a valid email address.")
	private String email;

	@NotBlank(message = "Enter the mobile number.")
	@Pattern(regexp = "^$|01\\d[- ]?\\d{3,4}[ ]?\\d{4}", message = "Use a Malaysian mobile number, e.g. 012-345 6789.")
	private String phone;

	// Only used when creating. Empty is allowed here; the controller requires it for new users.
	@Pattern(regexp = "^$|.{8,}", message = "Use at least 8 characters.")
	private String password;

	/** True when the form is for a new user (no id yet). Used by the JSP and the controller. */
	public boolean isNew() {
		return id == null;
	}

	/** Pre-fills the edit form with the saved values. The password is never copied back. */
	public static UserForm from(User user) {
		UserForm f = new UserForm();
		f.setId(user.getId());
		f.setRole(user.getRole());
		f.setFullName(user.getFullName());
		f.setNric(user.getNric());
		f.setEmail(user.getEmail());
		f.setPhone(user.getPhone());
		return f;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Role getRole() { return role; }
	public void setRole(Role role) { this.role = role; }
	public String getFullName() { return fullName; }
	public void setFullName(String fullName) { this.fullName = fullName; }
	public String getNric() { return nric; }
	public void setNric(String nric) { this.nric = nric; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
