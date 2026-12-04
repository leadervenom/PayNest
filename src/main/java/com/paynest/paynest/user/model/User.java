package com.paynest.paynest.user.model;

import java.time.LocalDateTime;

import com.paynest.paynest.common.model.Role;
import com.paynest.paynest.common.util.Mask;

/**
 * A PayNest user (table "users" in Phase 2). Owner: Member A (Sai), M1.
 */
public class User {

	private Long id;
	private Role role;
	private String fullName;
	private String nric;
	private String email;
	private String phone;
	private String passwordHash;
	private String status; // ACTIVE / LOCKED
	private int failedAttempts;
	private LocalDateTime createdAt;
	private LocalDateTime lastLoginAt;

	public User() {
	}

	public User(Long id, Role role, String fullName, String nric, String email, String phone,
			String status, LocalDateTime createdAt, LocalDateTime lastLoginAt) {
		this.id = id;
		this.role = role;
		this.fullName = fullName;
		this.nric = nric;
		this.email = email;
		this.phone = phone;
		this.status = status;
		this.createdAt = createdAt;
		this.lastLoginAt = lastLoginAt;
	}

	/** NRIC as shown on screen: ******-**-1234 (BR-13). */
	public String getMaskedNric() {
		return Mask.nric(nric);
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
	public String getPasswordHash() { return passwordHash; }
	public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public int getFailedAttempts() { return failedAttempts; }
	public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	public LocalDateTime getLastLoginAt() { return lastLoginAt; }
	public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
}
