package com.paynest.paynest.user.service;

import java.util.Optional;

import com.paynest.paynest.user.model.User;

/**
 * Checks who someone is. Owner: Member A (Sai), M1.
 */
public interface AuthService {

	/** Returns the user if the email and password match an ACTIVE account. */
	Optional<User> authenticate(String email, String password);

	/** Demo login (Phase 1 only): finds a demo account by email without a password. */
	Optional<User> findDemoUser(String email);
}
