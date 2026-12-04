package com.paynest.paynest.common.filter;

import java.io.IOException;
import java.util.List;

import org.springframework.web.filter.OncePerRequestFilter;

import com.paynest.paynest.common.model.CurrentUser;
import com.paynest.paynest.common.model.Role;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Server-side authorisation: who are you, and may your role open this URL?
 * A hidden button is not security; this filter is. Owner: Member A (Sai).
 *
 * URL prefix = role:
 *   public pages ............... see PUBLIC_*
 *   /officer/** ................ OFFICER
 *   /admin/** .................. ADMIN
 *   /compliance/unclaimed, /compliance/audit-log, /compliance/reports ... ADMIN
 *   /compliance/** ............. OFFICER or ADMIN
 *   customer pages ............. see CUSTOMER_PREFIXES
 *   anything else (/profile, /notifications, /logout) ... any logged-in user
 */
public class AuthFilter extends OncePerRequestFilter {

	private static final List<String> PUBLIC_EXACT = List.of(
			"/", "/login", "/demo-login", "/register", "/forgot-password", "/wallet/disclosure",
			"/error", "/favicon.ico");
	private static final List<String> PUBLIC_PREFIXES = List.of(
			"/css/", "/js/", "/img/", "/vendor/");

	private static final List<String> ADMIN_ONLY_COMPLIANCE = List.of(
			"/compliance/unclaimed", "/compliance/audit-log", "/compliance/reports");

	private static final List<String> CUSTOMER_PREFIXES = List.of(
			"/wallet", "/bank-accounts", "/withdrawals", "/payouts", "/reinvest", "/policies",
			"/donate", "/donations", "/notifications/preferences");

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain chain) throws ServletException, IOException {

		String path = request.getRequestURI().substring(request.getContextPath().length());

		if (isPublic(path)) {
			chain.doFilter(request, response);
			return;
		}

		HttpSession session = request.getSession(false);
		CurrentUser user = session == null ? null
				: (CurrentUser) session.getAttribute(CurrentUser.SESSION_KEY);

		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}

		if (!isAllowed(path, user.getRole())) {
			response.setStatus(HttpServletResponse.SC_FORBIDDEN);
			request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
			return;
		}

		chain.doFilter(request, response);
	}

	private boolean isPublic(String path) {
		return PUBLIC_EXACT.contains(path) || PUBLIC_PREFIXES.stream().anyMatch(path::startsWith);
	}

	static boolean isAllowed(String path, Role role) {
		if (startsWith(path, "/officer")) {
			return role == Role.OFFICER;
		}
		if (startsWith(path, "/admin")) {
			return role == Role.ADMIN;
		}
		if (ADMIN_ONLY_COMPLIANCE.stream().anyMatch(p -> startsWith(path, p))) {
			return role == Role.ADMIN;
		}
		if (startsWith(path, "/compliance")) {
			return role == Role.OFFICER || role == Role.ADMIN;
		}
		if (CUSTOMER_PREFIXES.stream().anyMatch(p -> startsWith(path, p))) {
			return role == Role.CUSTOMER;
		}
		return true;
	}

	/** True for "/admin" and "/admin/..." but not "/administrator". */
	private static boolean startsWith(String path, String prefix) {
		return path.equals(prefix) || path.startsWith(prefix + "/");
	}
}
