package org.br.camel.adapters.in.camel;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Processes a file picked up by the file route: reads it line by line and
 * logs each line, with a special note for a line whose content is
 * {@code "1"}. A read failure is logged and swallowed, as in the original,
 * so the route still moves the file to the output folder.
 */
@Component
public class FileProcessor implements Processor {

	private static final Logger log = LoggerFactory.getLogger(FileProcessor.class);

	@Override
	public void process(final Exchange exchange) throws Exception {
		log.info("Init process of check of the file");
		try (BufferedReader buffer = new BufferedReader(
				new InputStreamReader(exchange.getIn().getBody(InputStream.class), StandardCharsets.UTF_8))) {
			String line;
			while ((line = buffer.readLine()) != null) {
				if ("1".contentEquals(line)) {
					log.info("Process line number 1 [{}] of the file", line);
				}
				log.debug("Process line [{}] of the file", line);
			}
		} catch (Exception e) {
			log.error("Error on read file", e);
		}
		log.info("Finish process");
	}
}
