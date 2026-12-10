package org.br.camel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the routers-camel application.
 *
 * <p>Run it with {@code ./mvnw spring-boot:run} or, after the build,
 * {@code java -jar target/routers-camel-1.0-SNAPSHOT.jar}. The REST routes
 * are served on port 8080 by default.</p>
 */
@SpringBootApplication
public class RoutersCamelApplication {

	public static void main(final String[] args) {
		SpringApplication.run(RoutersCamelApplication.class, args);
	}

}
