package org.br.camel.domain.model;

/**
 * A user, in the pure domain. No framework annotation lives here.
 */
public record User(Integer id, String name, String email) {
}
