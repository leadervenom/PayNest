package com.paynest.paynest.common.demo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.paynest.paynest.common.model.Role;
import com.paynest.paynest.user.model.User;

/**
 * Phase 1 demo data shared by every module, so numbers match across pages
 * (the RM 820.00 payout must be the same RM 820.00 in the wallet).
 *
 * Rules:
 *  - Each member adds their own section below (payouts, wallet transactions, ...).
 *  - Use the user IDs defined here; never invent new IDs for the same people.
 *  - Member C (Tarin) checks the golden-journey numbers stay consistent.
 *
 * Golden journey facts everyone uses:
 *  - Payout PN-PO-000123: CLAIM, RM 820.00, for Aminah, created by Farid, approved by Sara.
 */
public final class DemoData {

	/** Shared Phase 1 demo password for every account (also in the README). */
	public static final String DEMO_PASSWORD = "demo1234";

	public static final long AMINAH_ID = 1L;
	public static final long DANIEL_ID = 2L;
	public static final long FARID_ID = 3L;
	public static final long SARA_ID = 4L;
	public static final long LIM_ID = 5L;

	public static final String GOLDEN_PAYOUT_NO = "PN-PO-000123";

	private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 2, 9, 0);

	// ---------------------------------------------------------------- Users (Member A)
	public static final List<User> USERS = List.of(
			new User(AMINAH_ID, Role.CUSTOMER, "Puan Aminah binti Yusof", "720415-10-5566",
					"aminah@demo.my", "012-345 6789", "ACTIVE", T0, T0.plusDays(30)),
			new User(DANIEL_ID, Role.CUSTOMER, "Daniel Tan Wei Ming", "990107-14-2231",
					"daniel@demo.my", "017-888 1200", "ACTIVE", T0, T0.plusDays(29)),
			new User(FARID_ID, Role.OFFICER, "Encik Farid bin Hassan", "880622-08-4417",
					"farid@demo.my", "019-220 3344", "ACTIVE", T0, T0.plusDays(31)),
			new User(SARA_ID, Role.OFFICER, "Sara Lee Mei Ling", "910930-10-7782",
					"sara@demo.my", "016-551 0099", "ACTIVE", T0, T0.plusDays(31)),
			new User(LIM_ID, Role.ADMIN, "Ms Lim Siew Hoon", "810214-07-3308",
					"lim@demo.my", "012-777 4545", "ACTIVE", T0, T0.plusDays(31)));

	// ---------------------------------------------------------------- Add your module's demo data below

	private DemoData() {
	}

	public static Optional<User> findUserByEmail(String email) {
		if (email == null) {
			return Optional.empty();
		}
		return USERS.stream().filter(u -> u.getEmail().equalsIgnoreCase(email.trim())).findFirst();
	}

	public static Optional<User> findUserById(Long id) {
		return USERS.stream().filter(u -> u.getId().equals(id)).findFirst();
	}
}
