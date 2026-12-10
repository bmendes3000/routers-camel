package org.br.camel.infrastructure.config;

import org.jooq.conf.RenderQuotedNames;
import org.jooq.conf.Settings;
import org.springframework.boot.jooq.autoconfigure.DefaultConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * jOOQ configuration.
 *
 * <p>By default jOOQ renders every identifier quoted ({@code "users"},
 * {@code "id"}, ...). H2 stores unquoted identifiers upper-cased
 * ({@code USERS}, {@code ID}, ...) and treats quoted names as
 * case-sensitive, so a quoted {@code "users"} does not match the
 * {@code users} table created by {@code schema.sql} and every query
 * fails with "Table users not found". Rendering identifiers unquoted
 * makes jOOQ agree with the schema in both the file database (runtime)
 * and the in-memory database (tests).</p>
 */
@Configuration
public class JooqConfig {

	@Bean
	public DefaultConfigurationCustomizer jooqUnquotedNames() {
		return configuration -> configuration.set(
				new Settings().withRenderQuotedNames(RenderQuotedNames.NEVER));
	}
}
