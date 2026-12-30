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
 * Regression tests: the "template" request parameter of dt/includable.jsp must
 * never be used to build the path of an imported resource (path traversal).
 */
public class IncludableJspPathTraversalTest {

	private static final Path JSP_DIR = Paths.get("src/main/webapp/eb/v1/dt");

	private String readJsp() throws IOException {
		return new String(Files.readAllBytes(JSP_DIR.resolve("includable.jsp")), StandardCharsets.UTF_8);
	}

	/** Returns the footer section of the JSP. */
	private String footerSection() throws IOException {
		String jsp = readJsp();
		int start = jsp.indexOf("<!-- footer section start -->");
		int end = jsp.indexOf("<!-- footer section end -->");
		assertTrue(start >= 0 && end > start);
		return jsp.substring(start, end);
	}

	@Test
	public void footerImportDoesNotUseRequestParameter() throws IOException {
		String footer = footerSection();
		assertFalse(footer.contains("request.getParameter"));
		assertFalse(footer.contains("<%="));
	}

	@Test
	public void footerImportsOnlyAllowlistedConstants() throws IOException {
		String footer = footerSection();
		assertTrue(footer.contains("<c:import url=\"basic_footer.html\" />"));
		assertTrue(footer.contains("<c:import url=\"monochro_footer.html\" />"));
		assertTrue(footer.contains("param.template eq 'basic'"));
		assertTrue(footer.contains("param.template eq 'monochro'"));
	}

	@Test
	public void allowlistedFooterTemplatesExist() {
		assertTrue(Files.isRegularFile(JSP_DIR.resolve("basic_footer.html")));
		assertTrue(Files.isRegularFile(JSP_DIR.resolve("monochro_footer.html")));
	}
}
