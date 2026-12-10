package org.br.camel.adapters.out.persistence;

import java.util.Optional;

import org.br.camel.domain.model.User;
import org.br.camel.domain.ports.out.UserRepositoryPort;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

/**
 * jOOQ implementation of the user repository port.
 *
 * <p>The table is called {@code users}, not {@code user} as in the original
 * project: {@code USER} is a reserved word in H2 2.x, so the original
 * {@code CREATE TABLE user} fails on the current H2. The columns keep the
 * original names ({@code id}, {@code name}, {@code email}).</p>
 *
 * <p>No jOOQ code generation is used: the queries are built with the
 * dynamic jOOQ DSL ({@link DSL#table} / {@link DSL#field}) against the
 * single small table, so there is no generated source to keep in sync and
 * no build-time database is needed. If the schema grows, code generation
 * can be reintroduced with the {@code jooq-codegen-maven} plugin pointed
 * at a database created from {@code schema.sql}.</p>
 */
@Repository
public class JooqUserRepository implements UserRepositoryPort {

	private static final Table<?> USERS = DSL.table(DSL.name("users"));
	private static final Field<Integer> ID = DSL.field(DSL.name("id"), Integer.class);
	private static final Field<String> NAME = DSL.field(DSL.name("name"), String.class);
	private static final Field<String> EMAIL = DSL.field(DSL.name("email"), String.class);

	private final DSLContext dsl;

	public JooqUserRepository(final DSLContext dsl) {
		this.dsl = dsl;
	}

	@Override
	public void save(final User user) {
		dsl.insertInto(USERS)
				.set(ID, user.id())
				.set(NAME, user.name())
				.set(EMAIL, user.email())
				.execute();
	}

	@Override
	public Optional<User> findById(final Integer id) {
		return dsl.select(ID, NAME, EMAIL)
				.from(USERS)
				.where(ID.eq(id))
				.fetchOptional()
				.map(record -> new User(record.get(ID), record.get(NAME), record.get(EMAIL)));
	}
}
