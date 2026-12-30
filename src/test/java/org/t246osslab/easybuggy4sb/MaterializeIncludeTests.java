package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Verifies that the Materialize include no longer references the outdated 0.98.0 release
 * and still pins its resources with Subresource Integrity.
 */
public class MaterializeIncludeTests {

	private static final String TEMPLATE = "src/main/webapp/eb/v1/dfi/style_materialize.html";

	@Test
	public void doesNotUseOutdatedMaterialize() throws Exception {
		String html = new String(Files.readAllBytes(Paths.get(TEMPLATE)), StandardCharsets.UTF_8);
		assertFalse(html.contains("materialize/0.98.0"));
		assertTrue(html.contains("materialize/1.0.0/js/materialize.min.js"));
		assertTrue(html.contains("materialize/1.0.0/css/materialize.min.css"));
	}

	@Test
	public void keepsSubresourceIntegrity() throws Exception {
		String html = new String(Files.readAllBytes(Paths.get(TEMPLATE)), StandardCharsets.UTF_8);
		assertTrue(html.contains("integrity=\"sha512-"));
		assertTrue(html.contains("crossorigin=\"anonymous\""));
	}
}
