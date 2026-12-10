package org.br.camel.adapters.in.camel.routes;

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
				.to("bean:userRouteAdapter?method=findUserById(${header.id})");
	}
}
