package org.br.camel.adapters.in.camel.routes;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * Timer route that prints a heartbeat line every 10 seconds.
 */
@Component
public class TimerRoute extends RouteBuilder {

	@Override
	public void configure() throws Exception {
		from("timer:foo?period=10s")
				.transform()
				.simple("Timer Route Online")
				.to("stream:out");
	}
}
