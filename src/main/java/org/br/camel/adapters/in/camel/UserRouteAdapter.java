package org.br.camel.adapters.in.camel;

import org.br.camel.domain.ports.in.UserUseCase;
import org.springframework.stereotype.Component;

/**
 * Inbound adapter between the Camel routes and the domain: the bean the
 * {@code direct:} routes call. It maps the REST payload to the domain
 * model and back, and unwraps the {@code Optional} of a lookup so the
 * route body is the user or {@code null} when it does not exist.
 */
@Component("userRouteAdapter")
public class UserRouteAdapter {

	private final UserUseCase useCase;

	public UserRouteAdapter(final UserUseCase useCase) {
		this.useCase = useCase;
	}

	/**
	 * Creates the user carried by the exchange body.
	 *
	 * @param payload the user sent to the route
	 */
	public void insert(final UserPayload payload) {
		useCase.insert(payload.toUser());
	}

	/**
	 * Finds a user by id.
	 *
	 * @param id the user id, from the {@code id} header
	 * @return the user payload, or {@code null} when there is no such user
	 */
	public UserPayload findUserById(final Integer id) {
		return useCase.findUserById(id).map(UserPayload::from).orElse(null);
	}
}
