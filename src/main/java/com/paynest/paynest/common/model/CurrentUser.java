package com.paynest.paynest.common.model;

import java.io.Serializable;

/**
 * The logged-in user, stored in the HTTP session as "currentUser".
 * In a JSP: ${sessionScope.currentUser.fullName}
 * In a controller: @SessionAttribute("currentUser") CurrentUser me
 */
public class CurrentUser implements Serializable {

	public static final String SESSION_KEY = "currentUser";

	private final Long id;
	private final String fullName;
	private final String email;
	private final Role role;

	public CurrentUser(Long id, String fullName, String email, Role role) {
		this.id = id;
		this.fullName = fullName;
		this.email = email;
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

	public Role getRole() {
		return role;
	}

	public boolean hasRole(Role r) {
		return role == r;
	}
}
