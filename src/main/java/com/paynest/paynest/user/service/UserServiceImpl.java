package com.paynest.paynest.user.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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
import com.paynest.paynest.user.model.UserForm;

/**
 * Phase 1: users live in memory (they reset when the app restarts), starting with the 5 demo accounts.
 * Phase 2: the same methods call UserDao (JdbcTemplate + MySQL). Controllers and JSPs do not change.
 */
@Service
public class UserServiceImpl implements UserService {

	private final List<User> users = new CopyOnWriteArrayList<>(DemoData.USERS);
	private final AtomicLong nextId = new AtomicLong(100);   // new users get IDs 100, 101, ...
	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	// ------------------------------------------------------------------ finding users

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

	/**
	 * A stream is a pipeline: start with all users, keep only those that pass every filter,
	 * sort by name, collect into a list.
	 * Phase 2: SELECT ... FROM users WHERE (full_name LIKE ? OR email LIKE ?) AND role = ? AND status = ?
	 */
	@Override
	public List<User> search(String text, Role role, String status) {
		String q = isBlank(text) ? null : text.trim().toLowerCase(Locale.ROOT);
		return users.stream()
				.filter(u -> q == null
						|| u.getFullName().toLowerCase(Locale.ROOT).contains(q)
						|| u.getEmail().toLowerCase(Locale.ROOT).contains(q)
						|| u.getNric().endsWith(q))                        // last 4 NRIC digits
				.filter(u -> role == null || u.getRole() == role)
				.filter(u -> isBlank(status) || u.getStatus().equals(status))
				.sorted(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER))
				.toList();
	}

	@Override
	public List<User> newest(int limit) {
		return users.stream()
				.sorted(Comparator.comparing(User::getCreatedAt).reversed())   // newest first
				.limit(limit)
				.toList();
	}

	@Override
	public long countByRole(Role role) {
		return users.stream().filter(u -> u.getRole() == role).count();
	}

	@Override
	public long countByStatus(String status) {
		return users.stream().filter(u -> status.equals(u.getStatus())).count();
	}

	// ------------------------------------------------------------------ uniqueness checks

	@Override
	public boolean emailExists(String email) {
		return findByEmail(email).isPresent();
	}

	@Override
	public boolean nricExists(String nric) {
		return users.stream().anyMatch(u -> u.getNric().equals(nric));
	}

	@Override
	public boolean emailUsedByOther(String email, Long exceptUserId) {
		return findByEmail(email).filter(u -> !u.getId().equals(exceptUserId)).isPresent();
	}

	@Override
	public boolean nricUsedByOther(String nric, Long exceptUserId) {
		return users.stream().anyMatch(u -> u.getNric().equals(nric) && !u.getId().equals(exceptUserId));
	}

	// ------------------------------------------------------------------ changes

	@Override
	public User register(RegisterForm form) {
		User u = new User(nextId.getAndIncrement(), Role.CUSTOMER, form.getFullName().trim(), form.getNric(),
				form.getEmail().trim().toLowerCase(), form.getPhone().trim(), "ACTIVE", LocalDateTime.now(), null);
		u.setPasswordHash(encoder.encode(form.getPassword()));   // never store the raw password (BR-12)
		users.add(u);
		return u;
	}

	@Override
	public User createByAdmin(UserForm form) {
		User u = new User(nextId.getAndIncrement(), form.getRole(), form.getFullName().trim(), form.getNric(),
				form.getEmail().trim().toLowerCase(), form.getPhone().trim(), "ACTIVE", LocalDateTime.now(), null);
		u.setPasswordHash(encoder.encode(form.getPassword()));
		users.add(u);
		// Phase 2: INSERT INTO users (...) VALUES (...)
		return u;
	}

	@Override
	public User updateByAdmin(Long userId, UserForm form) {
		User u = getOrThrow(userId);
		u.setRole(form.getRole());
		u.setFullName(form.getFullName().trim());
		u.setNric(form.getNric());
		u.setEmail(form.getEmail().trim().toLowerCase());
		u.setPhone(form.getPhone().trim());
		// Phase 2: UPDATE users SET role = ?, full_name = ?, nric = ?, email = ?, phone = ? WHERE id = ?
		return u;
	}

	@Override
	public void setStatus(Long userId, String status) {
		User u = getOrThrow(userId);
		u.setStatus(status);
		if ("ACTIVE".equals(status)) {
			u.setFailedAttempts(0);   // unlocking also clears the failed-login counter (BR-12)
		}
		// Phase 2: UPDATE users SET status = ?, failed_attempts = ? WHERE id = ?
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

	// ------------------------------------------------------------------ helpers

	/** Finds the user or stops with a 404 page (e.g. the account was removed). */
	private User getOrThrow(Long userId) {
		return findById(userId).orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
	}

	private static boolean isBlank(String s) {
		return s == null || s.isBlank();
	}
}
