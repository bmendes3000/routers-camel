package org.br.camel.adapters.in.camel.routes;

import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * Direct route that inserts a user.
 */
@Component
public class InsertUserRoute extends RouteBuilder {

	@Override
	public void configure() throws Exception {
		from("direct:insertUser")
				.log(LoggingLevel.INFO, "Send params [ ${body} ] to process in routine")
				.to("bean:userRouteAdapter?method=insert");
	}
}
