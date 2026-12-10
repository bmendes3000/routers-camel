package org.br.camel.adapters.in.camel.routes;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;
import org.apache.camel.model.rest.RestParamType;
import org.br.camel.adapters.in.camel.UserPayload;
import org.br.camel.domain.exceptions.UserValidationException;
import org.springframework.stereotype.Component;

/**
 * REST routes for users, built with the Camel REST DSL.
 *
 * <p>The original used the {@code restlet} component, which was removed
 * from Camel in version 3. The routes now run on {@code platform-http},
 * served by the same embedded server as the application (port 8080 by
 * default), so the URLs stay the same: {@code POST /user/include} and
 * {@code GET /user/{id}}.</p>
 */
@Component
public class RestUserRoute extends RouteBuilder {

	@Override
	public void configure() throws Exception {
		onException(UserValidationException.class)
				.handled(true)
				.setHeader(Exchange.HTTP_RESPONSE_CODE, constant(400))
				.setBody().simple("${exception.message}");

		// Apply REST configuration. inlineRoutes(false) keeps the
		// direct: routes as real consumers: by default the REST DSL
		// inlines them into the REST route, so sending to
		// direct:insertUser / direct:findUser fails with
		// DirectConsumerNotAvailableException.
		restConfiguration().component("platform-http")
				.inlineRoutes(false)
				.dataFormatProperty("prettyPrint", "true")
				.bindingMode(RestBindingMode.auto);

		// REST to CRUD user.
		rest("/user")
				.consumes("application/json")
				.produces("application/json")
				.post("/include")
					.description("service to create the new user")
					.type(UserPayload.class)
					.to("direct:insertUser")
				.get("/{id}")
					.description("service to find user by id")
					.param().name("id").type(RestParamType.path).dataType("int").endParam()
					.to("direct:findUser");
	}
}
