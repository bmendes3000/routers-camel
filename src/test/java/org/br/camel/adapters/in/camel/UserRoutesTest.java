package org.br.camel.adapters.in.camel;

import static org.assertj.core.api.Assertions.assertThat;

import org.apache.camel.ProducerTemplate;
import org.br.camel.domain.model.User;
import org.br.camel.domain.ports.out.UserRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Tests for the direct routes, driving them with a ProducerTemplate and
 * checking the database through the repository port.
 */
@SpringBootTest
@ActiveProfiles("test")
class UserRoutesTest {

	@Autowired
	private ProducerTemplate template;

	@Autowired
	private UserRepositoryPort repository;

	@Test
	void insertUserRoutePersistsTheUser() {
		template.sendBody("direct:insertUser", new UserPayload(1, "Bruno", "bruno@example.com"));

		assertThat(repository.findById(1)).contains(new User(1, "Bruno", "bruno@example.com"));
	}

	@Test
	void findUserRouteReturnsTheUser() {
		repository.save(new User(2, "Laura", "laura@example.com"));

		UserPayload found = template.requestBodyAndHeader("direct:findUser", null, "id", 2, UserPayload.class);

		assertThat(found).isNotNull();
		assertThat(found.getId()).isEqualTo(2);
		assertThat(found.getName()).isEqualTo("Laura");
		assertThat(found.getEmail()).isEqualTo("laura@example.com");
	}

	@Test
	void findUserRouteReturnsNullWhenMissing() {
		UserPayload found = template.requestBodyAndHeader("direct:findUser", null, "id", 999, UserPayload.class);

		assertThat(found).isNull();
	}
}
