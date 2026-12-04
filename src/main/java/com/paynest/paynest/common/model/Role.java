package com.paynest.paynest.common.model;

/**
 * The three PayNest roles. Each role has its own home page and sidebar.
 * Owner: Member A (Sai).
 */
public enum Role {
	CUSTOMER("Customer", "/wallet"),
	OFFICER("Operations Officer", "/officer/dashboard"),
	ADMIN("Compliance Admin", "/admin/dashboard");

	private final String label;
	private final String homePath;

	Role(String label, String homePath) {
		this.label = label;
		this.homePath = homePath;
	}

	public String getLabel() {
		return label;
	}

	/** Where this role lands after login, e.g. "/wallet". */
	public String getHomePath() {
		return homePath;
	}
}
