package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Regression tests: the footer template import in includable.jsp must only use
 * allowlisted constant URLs, never the user-supplied "template" parameter.
 */
public class IncludableJspPathTraversalTests {

	private static final Path JSP_DIR = Paths.get("src/main/webapp/eb/v1/dt");

	private String readJsp() throws Exception {
		return new String(Files.readAllBytes(JSP_DIR.resolve("includable.jsp")), StandardCharsets.UTF_8);
	}

	@Test
	public void footerImportDoesNotUseRequestParameter() throws Exception {
		String jsp = readJsp();
		assertFalse("footer import must not be built from request parameter",
				jsp.contains("request.getParameter(\\\"template\\\") +\\\"_footer.html\\\""));
	}

	@Test
	public void footerImportUsesAllowlistedConstants() throws Exception {
		String jsp = readJsp();
		assertTrue(jsp.contains("${param.template == 'basic'}"));
		assertTrue(jsp.contains("${param.template == 'monochro'}"));
		assertTrue(jsp.contains("<c:import url=\"basic_footer.html\" />"));
		assertTrue(jsp.contains("<c:import url=\"monochro_footer.html\" />"));
	}

	@Test
	public void allowlistedFooterTemplatesExist() {
		assertTrue(Files.exists(JSP_DIR.resolve("basic_footer.html")));
		assertTrue(Files.exists(JSP_DIR.resolve("monochro_footer.html")));
	}
}
