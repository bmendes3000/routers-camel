package org.br.camel.domain.service;

import java.util.Optional;

import org.br.camel.domain.exceptions.UserValidationException;
import org.br.camel.domain.model.User;
import org.br.camel.domain.ports.in.UserUseCase;
import org.br.camel.domain.ports.out.UserRepositoryPort;

/**
 * Domain service for users. Pure Java: no Spring, Camel or jOOQ here.
 */
public class UserService implements UserUseCase {

	private final UserRepositoryPort repository;

	public UserService(final UserRepositoryPort repository) {
		this.repository = repository;
	}

	@Override
	public void insert(final User user) {
		validate(user);
		repository.save(user);
	}

	@Override
	public Optional<User> findUserById(final Integer id) {
		if (id == null) {
			throw new UserValidationException("User id must not be null");
		}
		return repository.findById(id);
	}

	private void validate(final User user) {
		if (user == null) {
			throw new UserValidationException("User must not be null");
		}
		if (user.id() == null) {
			throw new UserValidationException("User id must not be null");
		}
		if (user.name() == null || user.name().isBlank()) {
			throw new UserValidationException("User name must not be blank");
		}
		if (user.email() == null || user.email().isBlank()) {
			throw new UserValidationException("User email must not be blank");
		}
	}
}
