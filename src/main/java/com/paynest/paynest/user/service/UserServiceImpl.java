package com.paynest.paynest.user.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.paynest.paynest.common.demo.DemoData;
import com.paynest.paynest.common.model.Role;
import com.paynest.paynest.common.web.NotFoundException;
import com.paynest.paynest.user.model.ProfileForm;
import com.paynest.paynest.user.model.RegisterForm;
import com.paynest.paynest.user.model.User;

/**
 * Phase 1: users live in memory (they reset when the app restarts), starting with the 5 demo accounts.
 * Phase 2: the same methods call UserDao (JdbcTemplate + MySQL). Controllers and JSPs do not change.
 */
@Service
public class UserServiceImpl implements UserService {

	private final List<User> users = new CopyOnWriteArrayList<>(DemoData.USERS);
	private final AtomicLong nextId = new AtomicLong(100);   // new users get IDs 100, 101, ...
	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	@Override
	public List<User> findAll() {
		return List.copyOf(users);
	}

	@Override
	public Optional<User> findById(Long id) {
		return users.stream().filter(u -> u.getId().equals(id)).findFirst();
	}

	@Override
	public Optional<User> findByEmail(String email) {
		if (email == null) {
			return Optional.empty();
		}
		return users.stream().filter(u -> u.getEmail().equalsIgnoreCase(email.trim())).findFirst();
	}

	@Override
	public boolean emailExists(String email) {
		return findByEmail(email).isPresent();
	}

	@Override
	public boolean nricExists(String nric) {
		return users.stream().anyMatch(u -> u.getNric().equals(nric));
	}

	@Override
	public User register(RegisterForm form) {
		User u = new User(nextId.getAndIncrement(), Role.CUSTOMER, form.getFullName().trim(), form.getNric(),
				form.getEmail().trim().toLowerCase(), form.getPhone().trim(), "ACTIVE", LocalDateTime.now(), null);
		u.setPasswordHash(encoder.encode(form.getPassword()));   // never store the raw password (BR-12)
		users.add(u);
		return u;
	}

	@Override
	public boolean passwordMatches(User user, String rawPassword) {
		if (rawPassword == null) {
			return false;
		}
		if (user.getPasswordHash() == null) {
			// The 5 seeded demo accounts have no hash; they share the demo password from the README.
			return DemoData.DEMO_PASSWORD.equals(rawPassword);
		}
		return encoder.matches(rawPassword, user.getPasswordHash());
	}

	@Override
	public User updateProfile(Long userId, ProfileForm form) {
		User u = getOrThrow(userId);
		u.setFullName(form.getFullName().trim());
		u.setPhone(form.getPhone().trim());
		// Phase 2: UPDATE users SET full_name = ?, phone = ? WHERE id = ?
		return u;
	}

	@Override
	public void changePassword(Long userId, String newRawPassword) {
		User u = getOrThrow(userId);
		u.setPasswordHash(encoder.encode(newRawPassword));   // only the hash is kept (BR-12)
		// Phase 2: UPDATE users SET password_hash = ? WHERE id = ?
	}

	/** Finds the user or stops with a 404 page (e.g. the account was removed). */
	private User getOrThrow(Long userId) {
		return findById(userId).orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
	}
}
