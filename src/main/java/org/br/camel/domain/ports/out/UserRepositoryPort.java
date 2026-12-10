package org.br.camel.domain.ports.out;

import java.util.Optional;

import org.br.camel.domain.model.User;

/**
 * Outbound port: persistence of users, implemented by the jOOQ adapter.
 */
public interface UserRepositoryPort {

	void save(User user);

	Optional<User> findById(Integer id);
}
