package com.paynest.paynest.user.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.user.model.User;

/**
 * Phase 1: checks the shared demo password against DemoData.
 * Phase 2: loads the user through UserDao and checks a BCrypt hash; 5 failures lock the account (BR-12).
 */
@Service
public class AuthServiceImpl implements AuthService {

	@Override
	public Optional<User> authenticate(String email, String password) {
		return DemoData.findUserByEmail(email)
				.filter(u -> "ACTIVE".equals(u.getStatus()))
				.filter(u -> DemoData.DEMO_PASSWORD.equals(password));
	}

	@Override
	public Optional<User> findDemoUser(String email) {
		return DemoData.findUserByEmail(email);
	}
}
