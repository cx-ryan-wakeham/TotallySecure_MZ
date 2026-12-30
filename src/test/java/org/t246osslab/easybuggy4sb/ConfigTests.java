package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class ConfigTests {

	@Test
	public void authCredentialsAreNotHardcoded() {
		// The previously hardcoded credentials must no longer be present.
		assertNotEquals("user1", Config.AUTH_USER);
		assertNotEquals("pass2", Config.AUTH_PASS);
	}

	@Test
	public void authCredentialsComeFromEnvironment() {
		assertEquals(System.getenv("EASYBUGGY_AUTH_USER"), Config.AUTH_USER);
		assertEquals(System.getenv("EASYBUGGY_AUTH_PASS"), Config.AUTH_PASS);
	}

	@Test
	public void appRootUnchanged() {
		assertEquals("/eb/v1", Config.APP_ROOT);
		assertEquals("eb/v1/", Config.TEMPLATE_PREFIX);
	}
}
