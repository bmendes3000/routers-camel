package org.br.camel.adapters.in.camel;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Test for the file route: a file dropped in the input folder is processed
 * and moved to the output folder. The folders are the test-profile ones,
 * under {@code target/camel-test/}.
 */
@SpringBootTest
@ActiveProfiles("test")
class FileRouteTest {

	private static final Path INPUT = Path.of("target/camel-test/input");
	private static final Path OUTPUT = Path.of("target/camel-test/output");

	@BeforeAll
	static void createFolders() throws Exception {
		Files.createDirectories(INPUT);
		Files.createDirectories(OUTPUT);
	}

	@Test
	void fileIsProcessedAndMovedToOutput() throws Exception {
		String fileName = "sample-" + UUID.randomUUID() + ".txt";
		String content = "hello\n1\nworld\n";
		Files.writeString(INPUT.resolve(fileName), content);

		Path moved = OUTPUT.resolve(fileName);
		boolean arrived = false;
		for (int i = 0; i < 30 && !arrived; i++) {
			Thread.sleep(500);
			arrived = Files.exists(moved);
		}

		assertThat(arrived).as("file should arrive in the output folder").isTrue();
		assertThat(Files.readString(moved)).isEqualTo(content);
	}
}
