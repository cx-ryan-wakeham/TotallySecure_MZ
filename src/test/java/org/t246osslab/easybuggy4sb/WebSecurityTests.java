package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.AuthenticationException;

public class WebSecurityTests {

    private AuthenticationManager build(String user, String pass) throws Exception {
        AuthenticationManagerBuilder builder =
                new AuthenticationManagerBuilder(ObjectPostProcessor.QUIESCENT_POSTPROCESSOR);
        new WebSecurity().configureGlobal(builder, user, pass);
        return builder.build();
    }

    @Test
    public void externallyConfiguredCredentialsAuthenticate() throws Exception {
        AuthenticationManager manager = build("someUser", "someSecret");
        assertTrue(manager.authenticate(new UsernamePasswordAuthenticationToken("someUser", "someSecret"))
                .isAuthenticated());
    }

    @Test
    public void wrongPasswordIsRejected() throws Exception {
        AuthenticationManager manager = build("someUser", "someSecret");
        try {
            manager.authenticate(new UsernamePasswordAuthenticationToken("someUser", "wrong"));
            fail("Expected authentication failure");
        } catch (BadCredentialsException expected) {
            // expected
        }
    }

    @Test
    public void formerHardCodedCredentialsAreNotAccepted() throws Exception {
        // No credentials configured: no account must exist.
        AuthenticationManager manager = build("", "");
        try {
            manager.authenticate(new UsernamePasswordAuthenticationToken("user1", "pass2"));
            fail("Expected authentication failure");
        } catch (AuthenticationException expected) {
            // expected
        }
    }
}
