package org.br.camel.adapters.in.camel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * End-to-end tests for the REST routes, running against a real server on a
 * random port with the in-memory H2 database of the test profile.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
class RestUserRouteTest {

	@Autowired
	private RestTestClient client;

	@Test
	void postIncludeThenGetByIdReturnsTheUser() {
		client.post()
				.uri("/user/include")
				.contentType(MediaType.APPLICATION_JSON)
				.body(new UserPayload(10, "Valentina", "valen@example.com"))
				.exchange()
				.expectStatus().isOk();

		client.get()
				.uri("/user/{id}", 10)
				.exchange()
				.expectStatus().isOk()
				.expectBody(UserPayload.class)
				.value(payload -> {
					assertThat(payload.getId()).isEqualTo(10);
					assertThat(payload.getName()).isEqualTo("Valentina");
					assertThat(payload.getEmail()).isEqualTo("valen@example.com");
				});
	}

	@Test
	void postIncludeWithBlankNameReturns400() {
		client.post()
				.uri("/user/include")
				.contentType(MediaType.APPLICATION_JSON)
				.body(new UserPayload(11, "", "nobody@example.com"))
				.exchange()
				.expectStatus().isBadRequest();
	}

	@Test
	void getMissingUserReturns200() {
		client.get()
				.uri("/user/{id}", 999)
				.exchange()
				.expectStatus().isOk();
	}
}
