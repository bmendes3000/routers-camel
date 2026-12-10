package org.br.camel.domain.ports.in;

import java.util.Optional;

import org.br.camel.domain.model.User;

/**
 * Inbound port: the user use cases the routes drive.
 */
public interface UserUseCase {

	/**
	 * Creates a new user after validation.
	 *
	 * @param user the user to create
	 * @throws org.br.camel.domain.exceptions.UserValidationException if the user is invalid
	 */
	void insert(User user);

	/**
	 * Finds a user by id.
	 *
	 * @param id the user id
	 * @return the user, or empty when there is no user with that id
	 */
	Optional<User> findUserById(Integer id);
}
