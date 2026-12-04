package com.paynest.paynest.user.service;

import java.util.List;
import java.util.Optional;

import com.paynest.paynest.common.model.Role;
import com.paynest.paynest.user.model.ProfileForm;
import com.paynest.paynest.user.model.RegisterForm;
import com.paynest.paynest.user.model.User;
import com.paynest.paynest.user.model.UserForm;

/**
 * Everything about PayNest user accounts. Controllers call this; they never touch the data directly.
 * Owner: Member A (Sai), M1.
 */
public interface UserService {

	// ---- finding users ----

	List<User> findAll();

	Optional<User> findById(Long id);

	Optional<User> findByEmail(String email);

	/**
	 * Admin users list. Every argument is optional (null/blank = no filter):
	 * text matches name, email or the last 4 NRIC digits; role and status must match exactly.
	 */
	List<User> search(String text, Role role, String status);

	/** The newest accounts first, at most {@code limit} of them (admin dashboard). */
	List<User> newest(int limit);

	long countByRole(Role role);

	long countByStatus(String status);

	// ---- uniqueness checks ----

	boolean emailExists(String email);

	boolean nricExists(String nric);

	/** Like emailExists, but ignores the user with this id (so editing yourself isn't a clash). */
	boolean emailUsedByOther(String email, Long exceptUserId);

	boolean nricUsedByOther(String nric, Long exceptUserId);

	// ---- changes ----

	/** Creates a CUSTOMER account from the Register form and returns it. */
	User register(RegisterForm form);

	/** Admin creates any kind of user (customer, officer, admin) with a starting password. */
	User createByAdmin(UserForm form);

	/** Admin edits name, NRIC, email, phone and role. */
	User updateByAdmin(Long userId, UserForm form);

	/** ACTIVE or LOCKED. A locked user cannot log in. */
	void setStatus(Long userId, String status);

	/** Saves the editable profile fields (name, phone) and returns the updated user. */
	User updateProfile(Long userId, ProfileForm form);

	/** Replaces the user's password with a BCrypt hash of the new one. */
	void changePassword(Long userId, String newRawPassword);

	/** True if the raw password matches what is stored for this user. */
	boolean passwordMatches(User user, String rawPassword);
}
