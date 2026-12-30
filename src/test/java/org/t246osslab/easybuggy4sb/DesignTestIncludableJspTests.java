package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Regression tests for the path traversal fix in dt/includable.jsp: the header
 * template must be selected from an allowlist of constant resources and never
 * built from the raw "template" request parameter.
 */
public class DesignTestIncludableJspTests {

	private static final Path JSP = Paths.get("src/main/webapp/eb/v1/dt/includable.jsp");

	@Test
	public void headerImportDoesNotUseRawRequestParameter() throws Exception {
		String jsp = new String(Files.readAllBytes(JSP), StandardCharsets.UTF_8);
		String headerSection = jsp.substring(jsp.indexOf("header section start"), jsp.indexOf("header section end"));
		assertFalse(headerSection.contains("request.getParameter"));
		assertFalse(headerSection.contains("_header.html\"%>"));
	}

	@Test
	public void headerImportUsesAllowlistedConstants() throws Exception {
		String jsp = new String(Files.readAllBytes(JSP), StandardCharsets.UTF_8);
		String headerSection = jsp.substring(jsp.indexOf("header section start"), jsp.indexOf("header section end"));
		assertTrue(headerSection.contains("param.template == 'basic'"));
		assertTrue(headerSection.contains("<c:import url=\"basic_header.html\" />"));
		assertTrue(headerSection.contains("param.template == 'monochro'"));
		assertTrue(headerSection.contains("<c:import url=\"monochro_header.html\" />"));
	}

	@Test
	public void allowlistedHeaderResourcesExist() {
		assertTrue(Files.exists(JSP.resolveSibling("basic_header.html")));
		assertTrue(Files.exists(JSP.resolveSibling("monochro_header.html")));
	}
}
