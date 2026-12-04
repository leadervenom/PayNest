package com.paynest.paynest.user.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.user.model.User;

/**
 * Checks who someone is, using UserService for the account data.
 * Phase 2 adds: 5 failed attempts lock the account (BR-12) and a login_history row per attempt.
 */
@Service
public class AuthServiceImpl implements AuthService {

	private final UserService userService;

	public AuthServiceImpl(UserService userService) {
		this.userService = userService;
	}

	@Override
	public Optional<User> authenticate(String email, String password) {
		return userService.findByEmail(email)
				.filter(u -> "ACTIVE".equals(u.getStatus()))
				.filter(u -> userService.passwordMatches(u, password));
	}

	@Override
	public Optional<User> findDemoUser(String email) {
		return userService.findByEmail(email);
	}
}
