package com.paynest.paynest.common.util;

import java.util.Set;

/**
 * One colour per meaning for every status badge (UI design system).
 * Used by the <pn:status value="..."/> tag; never pick badge colours by hand.
 */
public final class StatusStyle {

	private static final Set<String> AMBER = Set.of(
			"PENDING", "PENDING_APPROVAL", "PENDING_ACTIVATION", "PROCESSING", "OPEN");
	private static final Set<String> BLUE = Set.of(
			"APPROVED", "ACTIVE", "SENT_TO_BANK");
	private static final Set<String> GREEN = Set.of(
			"CREDITED", "COMPLETED", "RESOLVED", "PUBLISHED", "SUCCESS");
	private static final Set<String> RED = Set.of(
			"REJECTED", "FAILED", "FROZEN", "LOCKED");

	private StatusStyle() {
	}

	/** Returns the CSS class for a status, e.g. "pn-badge-amber". Unknown values are grey. */
	public static String cssClass(Object status) {
		String s = status == null ? "" : status.toString().toUpperCase();
		if (AMBER.contains(s)) return "pn-badge-amber";
		if (BLUE.contains(s)) return "pn-badge-blue";
		if (GREEN.contains(s)) return "pn-badge-green";
		if (RED.contains(s)) return "pn-badge-red";
		return "pn-badge-grey";
	}
}
