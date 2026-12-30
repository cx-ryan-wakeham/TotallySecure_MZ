package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Regression test: the header include in dt/includable.jsp must only import
 * allowlisted, constant templates and never build a path from request input.
 */
public class DesignTestIncludableJspTest {

	private static final Path JSP = Paths.get("src/main/webapp/eb/v1/dt/includable.jsp");

	private static String headerSection() throws IOException {
		String jsp = new String(Files.readAllBytes(JSP), StandardCharsets.UTF_8);
		int start = jsp.indexOf("<!-- header section start -->");
		int end = jsp.indexOf("<!-- header section end -->");
		assertTrue(start >= 0 && end > start);
		return jsp.substring(start, end);
	}

	@Test
	public void headerImportDoesNotUseRequestParameter() throws IOException {
		String header = headerSection();
		assertFalse(header.contains("request.getParameter"));
		assertFalse(header.contains("_header.html\"%>"));
	}

	@Test
	public void headerImportUsesAllowlistedConstants() throws IOException {
		String header = headerSection();
		assertTrue(header.contains("${param.template == 'basic'}"));
		assertTrue(header.contains("<c:import url=\"basic_header.html\" />"));
		assertTrue(header.contains("${param.template == 'monochro'}"));
		assertTrue(header.contains("<c:import url=\"monochro_header.html\" />"));
	}

	@Test
	public void allowlistedHeaderTemplatesExist() {
		assertTrue(Files.exists(Paths.get("src/main/webapp/eb/v1/dt/basic_header.html")));
		assertTrue(Files.exists(Paths.get("src/main/webapp/eb/v1/dt/monochro_header.html")));
	}
}
