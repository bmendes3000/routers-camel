package org.br.camel.adapters.in.camel.routes;

import org.apache.camel.builder.RouteBuilder;
import org.br.camel.adapters.in.camel.FileProcessor;
import org.springframework.stereotype.Component;

/**
 * Route that watches a folder on the server, processes each file and sends
 * it to another directory. The folders come from
 * {@code app.camel.file.input} / {@code app.camel.file.output}.
 */
@Component
public class FileRoute extends RouteBuilder {

	private final FileProcessor process;

	public FileRoute(final FileProcessor process) {
		this.process = process;
	}

	@Override
	public void configure() throws Exception {
		from("file://{{app.camel.file.input}}?noop=true&delay=200")
				.process(process)
				.to("file://{{app.camel.file.output}}");
	}
}
