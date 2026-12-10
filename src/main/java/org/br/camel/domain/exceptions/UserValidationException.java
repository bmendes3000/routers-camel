package org.br.camel.domain.exceptions;

/**
 * Thrown when a user fails domain validation (missing id, blank name or
 * blank e-mail). Unchecked on purpose: it crosses the Camel bean boundary
 * without a checked-exception contract, and the REST route maps it to
 * HTTP 400.
 */
public class UserValidationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public UserValidationException(final String message) {
		super(message);
	}
}
