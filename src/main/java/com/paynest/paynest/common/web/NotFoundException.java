package com.paynest.paynest.common.web;

/**
 * Throw this from a controller or service when a record is not found,
 * e.g. throw new NotFoundException("Payout " + no); the user sees the 404 page.
 */
public class NotFoundException extends RuntimeException {

	public NotFoundException(String message) {
		super(message);
	}
}
