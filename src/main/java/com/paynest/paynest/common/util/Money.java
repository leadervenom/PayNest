package com.paynest.paynest.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Money is always BigDecimal and always shown as "RM 1,234.50" (BR-05).
 * In JSPs use the tag instead: <pn:money value="${amount}"/>
 */
public final class Money {

	private Money() {
	}

	public static String format(BigDecimal amount) {
		if (amount == null) {
			return "";
		}
		DecimalFormat df = new DecimalFormat("#,##0.00");
		return "RM " + df.format(amount.setScale(2, RoundingMode.HALF_UP));
	}

	/** Shorthand for demo data: Money.of("820.00"). */
	public static BigDecimal of(String value) {
		return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP);
	}
}
