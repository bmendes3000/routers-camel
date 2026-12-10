package org.br.camel.adapters.in.camel.routes;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.br.camel.domain.exceptions.UserValidationException;
import org.springframework.stereotype.Component;

/**
 * Direct route that inserts a user.
 */
@Component
public class InsertUserRoute extends RouteBuilder {

	@Override
	public void configure() throws Exception {
		// Same handling as RestUserRoute: onException is scoped to the
		// RouteBuilder that declares it, and the validation exception is
		// thrown here (via the bean), not in the REST route. Without this,
		// a blank name fails with 500 instead of 400.
		onException(UserValidationException.class)
				.handled(true)
				.setHeader(Exchange.HTTP_RESPONSE_CODE, constant(400))
				.setBody().simple("${exception.message}");

		from("direct:insertUser")
				.log(LoggingLevel.INFO, "Send params [ ${body} ] to process in routine")
				.to("bean:userRouteAdapter?method=insert");
	}
}
