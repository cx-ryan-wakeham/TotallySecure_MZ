package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;

public class WebSecurityTests {

	private AuthenticationManager buildManager() throws Exception {
		AuthenticationManagerBuilder builder = new AuthenticationManagerBuilder(
				ObjectPostProcessor.QUIESCENT_POSTPROCESSOR);
		new WebSecurity().configureGlobal(builder);
		return builder.build();
	}

	@Test
	public void validCredentialsAreAccepted() throws Exception {
		Authentication result = buildManager().authenticate(
				new UsernamePasswordAuthenticationToken(Config.AUTH_USER, Config.AUTH_PASS));
		assertTrue(result.isAuthenticated());
	}

	@Test(expected = BadCredentialsException.class)
	public void wrongPasswordIsRejected() throws Exception {
		buildManager().authenticate(
				new UsernamePasswordAuthenticationToken(Config.AUTH_USER, "wrong-password"));
	}

	@Test(expected = BadCredentialsException.class)
	public void unknownUserIsRejected() throws Exception {
		buildManager().authenticate(
				new UsernamePasswordAuthenticationToken("nobody", Config.AUTH_PASS));
	}

	@Test(expected = BadCredentialsException.class)
	public void rawEncodedHashIsNotAcceptedAsPassword() throws Exception {
		// A BCrypt hash must never work as a credential itself (guards against plaintext storage regressions).
		String hash = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
				.encode(Config.AUTH_PASS);
		buildManager().authenticate(new UsernamePasswordAuthenticationToken(Config.AUTH_USER, hash));
	}
}
