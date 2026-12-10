package org.br.camel.adapters.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.br.camel.domain.model.User;
import org.br.camel.domain.ports.out.UserRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Persistence tests against the in-memory H2 database of the test profile.
 */
@SpringBootTest
@ActiveProfiles("test")
class JooqUserRepositoryTest {

	@Autowired
	private UserRepositoryPort repository;

	@Test
	void saveAndFindByIdRoundTrip() {
		User user = new User(100, "Bruno", "bruno@example.com");

		repository.save(user);

		Optional<User> found = repository.findById(100);
		assertThat(found).contains(user);
	}

	@Test
	void findByIdReturnsEmptyWhenMissing() {
		assertThat(repository.findById(101)).isEmpty();
	}
}
