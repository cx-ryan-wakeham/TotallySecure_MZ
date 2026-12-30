package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Regression tests for CWE-829 (dangerous file inclusion) in
 * eb/v1/dt/includable.jsp: the "template" request parameter must never be
 * used to build the path passed to c:import.
 */
public class IncludableJspTemplateTests {

	private static final Path JSP = Paths.get("src/main/webapp/eb/v1/dt/includable.jsp");

	private String readJsp() throws Exception {
		return new String(Files.readAllBytes(JSP), StandardCharsets.UTF_8);
	}

	@Test
	public void headerImportDoesNotUseRequestParameter() throws Exception {
		String headerSection = readJsp().split("header section start")[1].split("header section end")[0];
		assertFalse(headerSection.contains("request.getParameter"));
		assertFalse(headerSection.contains("param.template}\" />"));
		assertFalse(headerSection.contains("<%="));
	}

	@Test
	public void headerImportUsesAllowlistedConstants() throws Exception {
		String headerSection = readJsp().split("header section start")[1].split("header section end")[0];
		assertTrue(headerSection.contains("<c:import url=\"basic_header.html\" />"));
		assertTrue(headerSection.contains("<c:import url=\"monochro_header.html\" />"));
		assertTrue(headerSection.contains("param.template == 'basic'"));
		assertTrue(headerSection.contains("param.template == 'monochro'"));
	}
}
