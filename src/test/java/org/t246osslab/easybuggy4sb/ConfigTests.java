package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class ConfigTests {

	@Test
	public void authPassIsNotTheFormerHardcodedValue() {
		assertNotNull(Config.AUTH_PASS);
		assertFalse(Config.AUTH_PASS.isEmpty());
		assertNotEquals("pass2", Config.AUTH_PASS);
	}
}
