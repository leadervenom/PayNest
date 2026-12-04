package com.paynest.paynest.user.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * What the customer types on the Register page (auth/register.jsp).
 * Spring fills these fields from the form inputs with the same name, then checks the
 * annotations below. A failed rule shows its message under that field.
 * Owner: Member A (Sai), M1.
 */
public class RegisterForm {

	@NotBlank(message = "Enter your full name as on your MyKad.")
	@Size(max = 100, message = "Name is too long (max 100 characters).")
	private String fullName;

	// Malaysian NRIC: 6 digits, dash, 2 digits, dash, 4 digits, e.g. 720415-10-5566
	@NotBlank(message = "Enter your NRIC number.")
	// "^$|" lets an empty value pass here, so @NotBlank alone reports it (one message, not two)
	@Pattern(regexp = "^$|\\d{6}-\\d{2}-\\d{4}", message = "Use the format 720415-10-5566.")
	private String nric;

	// The policy number Etiqa already holds proves the person is a real policyholder
	@NotBlank(message = "Enter a policy number from your Etiqa documents.")
	// "^$|" lets an empty value pass here, so @NotBlank alone reports it (one message, not two)
	@Pattern(regexp = "^$|[A-Za-z]{1,3}-?\\d{6,10}", message = "Use the format on your policy, e.g. MT-20240123.")
	private String policyNo;

	@NotBlank(message = "Enter your email address.")
	@Email(message = "Enter a valid email address.")
	private String email;

	// Malaysian mobile: 01x then 7-8 digits; spaces and a dash are allowed
	@NotBlank(message = "Enter your mobile number.")
	// "^$|" lets an empty value pass here, so @NotBlank alone reports it (one message, not two)
	@Pattern(regexp = "^$|01\\d[- ]?\\d{3,4}[ ]?\\d{4}", message = "Use a Malaysian mobile number, e.g. 012-345 6789.")
	private String phone;

	@NotBlank(message = "Choose a password.")
	// empty OR 8+ characters; empty is already reported by @NotBlank
	@Pattern(regexp = "^$|.{8,}", message = "Use at least 8 characters.")
	private String password;

	@NotBlank(message = "Type your password again.")
	private String confirmPassword;

	// ---- getters and setters (Spring needs these to fill and read the form) ----

	public String getFullName() { return fullName; }
	public void setFullName(String fullName) { this.fullName = fullName; }
	public String getNric() { return nric; }
	public void setNric(String nric) { this.nric = nric; }
	public String getPolicyNo() { return policyNo; }
	public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
	public String getConfirmPassword() { return confirmPassword; }
	public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
