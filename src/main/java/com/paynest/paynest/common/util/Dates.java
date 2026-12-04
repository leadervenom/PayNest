package com.paynest.paynest.common.util;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.time.LocalDate;
import java.util.Locale;

/**
 * One date format everywhere: "26 Oct 2026, 11:34 PM" (dates only: "26 Oct 2026").
 * JSTL's fmt:formatDate does not understand java.time, so JSPs use <pn:date value="${x}"/>.
 */
public final class Dates {

	private static final DateTimeFormatter DATE_TIME =
			DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH);
	private static final DateTimeFormatter DATE_ONLY =
			DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

	private Dates() {
	}

	public static String format(Object value) {
		if (value == null) {
			return "";
		}
		if (value instanceof LocalDate d) {
			return DATE_ONLY.format(d);
		}
		if (value instanceof TemporalAccessor t) {
			return DATE_TIME.format(t);
		}
		return value.toString();
	}
}
