package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Regression tests for the Reflected XSS finding in
 * src/main/webapp/eb/v1/dfi/includable.jsp: the "template" request parameter
 * must never reach the c:import sink; only known template names may be imported.
 */
public class IncludableJspTests {

	private static final String JSP_PATH = "src/main/webapp/eb/v1/dfi/includable.jsp";

	private String readJsp() throws Exception {
		String content = new String(Files.readAllBytes(Paths.get(JSP_PATH)), StandardCharsets.UTF_8);
		assertNotNull(content);
		return content;
	}

	@Test
	public void templateParameterIsNotPassedToImport() throws Exception {
		String jsp = readJsp();
		assertFalse("request.getParameter must not feed c:import", jsp.contains("request.getParameter"));
		assertFalse("c:import url must not be an expression", jsp.contains("<c:import url=\"<%"));
		assertFalse("c:import url must not be an EL expression", jsp.contains("<c:import url=\"${"));
	}

	@Test
	public void onlyKnownTemplatesAreImported() throws Exception {
		String jsp = readJsp();
		for (String template : new String[] { "style_bootstrap.html", "style_google_mdl.html",
				"style_materialize.html" }) {
			assertTrue(jsp.contains("param.template == '" + template + "'"));
			assertTrue(jsp.contains("<c:import url=\"" + template + "\" />"));
		}
	}
}
