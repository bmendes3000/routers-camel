package org.br.camel.infrastructure.config;

import org.br.camel.domain.ports.in.UserUseCase;
import org.br.camel.domain.ports.out.UserRepositoryPort;
import org.br.camel.domain.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring of the domain services (hexagonal ports).
 */
@Configuration
public class DomainConfig {

	@Bean
	public UserUseCase userUseCase(final UserRepositoryPort repository) {
		return new UserService(repository);
	}
}
