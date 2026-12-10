package org.br.camel.adapters.in.camel.routes;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * Direct route that finds a user by id.
 */
@Component
public class FindUserRoute extends RouteBuilder {

	@Override
	public void configure() throws Exception {
		from("direct:findUser")
				.log(LoggingLevel.INFO, "Received params [ ${body} ] in route find user")
				.to("bean:userRouteAdapter?method=findUserById(${header.id})")
				// A missing user leaves a null body, which platform-http
				// answers with 204 No Content. The API contract is 200
				// with an empty body, so set the status explicitly.
				.choice()
					.when(body().isNull())
						.setHeader(Exchange.HTTP_RESPONSE_CODE, constant(200))
				.end();
	}
}
