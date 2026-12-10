package org.br.camel.adapters.in.camel;

import org.br.camel.domain.model.User;

/**
 * REST payload for a user, used as the binding type of the Camel REST
 * routes. A plain POJO (default constructor + getters/setters) so that
 * Camel's Jackson binding can deserialize it; it is mapped to the domain
 * {@link User} record by {@link UserRouteAdapter}.
 */
public class UserPayload {

	private Integer id;
	private String name;
	private String email;

	public UserPayload() {
	}

	public UserPayload(final Integer id, final String name, final String email) {
		this.id = id;
		this.name = name;
		this.email = email;
	}

	public static UserPayload from(final User user) {
		return new UserPayload(user.id(), user.name(), user.email());
	}

	public User toUser() {
		return new User(id, name, email);
	}

	public Integer getId() {
		return id;
	}

	public void setId(final Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(final String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(final String email) {
		this.email = email;
	}
}
