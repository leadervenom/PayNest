package com.paynest.paynest.common.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Turns errors into the shared PayNest error pages. Owner: Member A (Sai).
 */
@ControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	/** Unknown URL, or a demo record that does not exist. */
	@ExceptionHandler({ NoResourceFoundException.class, NotFoundException.class })
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String notFound() {
		return "error/404";
	}

	/** Anything else: log it for the developer, show a friendly page to the user. */
	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public String serverError(Exception ex) {
		log.error("Unhandled error", ex);
		return "error/500";
	}
}
