package com.paynest.paynest.user.service;

import java.util.List;
import java.util.Optional;

import com.paynest.paynest.user.model.ProfileForm;
import com.paynest.paynest.user.model.RegisterForm;
import com.paynest.paynest.user.model.User;

/**
 * Everything about PayNest user accounts. Controllers call this; they never touch the data directly.
 * Owner: Member A (Sai), M1.
 */
public interface UserService {

	List<User> findAll();

	Optional<User> findById(Long id);

	Optional<User> findByEmail(String email);

	boolean emailExists(String email);

	boolean nricExists(String nric);

	/** Creates a CUSTOMER account from the Register form and returns it. */
	User register(RegisterForm form);

	/** True if the raw password matches what is stored for this user. */
	boolean passwordMatches(User user, String rawPassword);

	/** Saves the editable profile fields (name, phone) and returns the updated user. */
	User updateProfile(Long userId, ProfileForm form);

	/** Replaces the user's password with a BCrypt hash of the new one. */
	void changePassword(Long userId, String newRawPassword);
}
