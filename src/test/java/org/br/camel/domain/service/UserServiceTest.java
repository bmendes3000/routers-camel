package org.br.camel.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.br.camel.domain.exceptions.UserValidationException;
import org.br.camel.domain.model.User;
import org.br.camel.domain.ports.out.UserRepositoryPort;
import org.junit.jupiter.api.Test;

class UserServiceTest {

	private final UserRepositoryPort repository = mock(UserRepositoryPort.class);
	private final UserService service = new UserService(repository);

	@Test
	void insertValidUserSavesIt() {
		User user = new User(1, "Bruno", "bruno@example.com");

		service.insert(user);

		verify(repository).save(user);
	}

	@Test
	void insertNullUserIsRejected() {
		assertThrows(UserValidationException.class, () -> service.insert(null));
		verifyNoInteractions(repository);
	}

	@Test
	void insertUserWithoutIdIsRejected() {
		assertThrows(UserValidationException.class,
				() -> service.insert(new User(null, "Bruno", "bruno@example.com")));
		verifyNoInteractions(repository);
	}

	@Test
	void insertUserWithBlankNameIsRejected() {
		assertThrows(UserValidationException.class,
				() -> service.insert(new User(1, "  ", "bruno@example.com")));
		verifyNoInteractions(repository);
	}

	@Test
	void insertUserWithBlankEmailIsRejected() {
		assertThrows(UserValidationException.class,
				() -> service.insert(new User(1, "Bruno", "")));
		verifyNoInteractions(repository);
	}

	@Test
	void findUserByIdDelegatesToRepository() {
		User user = new User(2, "Laura", "laura@example.com");
		when(repository.findById(2)).thenReturn(Optional.of(user));

		Optional<User> found = service.findUserById(2);

		assertTrue(found.isPresent());
		assertEquals(user, found.get());
	}

	@Test
	void findUserByIdWithNullIdIsRejected() {
		assertThrows(UserValidationException.class, () -> service.findUserById(null));
		verifyNoInteractions(repository);
	}
}
