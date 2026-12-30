package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Verifies that style_bootstrap.html no longer references the vulnerable
 * jQuery 3.1.1 and keeps Subresource Integrity on the jQuery script.
 */
public class StyleBootstrapJqueryVersionTests {

	private static final String PAGE = "src/main/webapp/eb/v1/dfi/style_bootstrap.html";

	@Test
	public void doesNotReferenceVulnerableJquery() throws Exception {
		String html = new String(Files.readAllBytes(Paths.get(PAGE)), StandardCharsets.UTF_8);
		assertFalse(html.contains("jquery/3.1.1/"));
		assertTrue(html.contains("jquery/3.7.1/jquery.min.js"));
	}

	@Test
	public void jqueryScriptKeepsIntegrityAttribute() throws Exception {
		String html = new String(Files.readAllBytes(Paths.get(PAGE)), StandardCharsets.UTF_8);
		int idx = html.indexOf("jquery/3.7.1/jquery.min.js");
		String tag = html.substring(idx, html.indexOf("</script>", idx));
		assertTrue(tag.contains("integrity=\"sha384-"));
		assertTrue(tag.contains("crossorigin=\"anonymous\""));
	}
}
