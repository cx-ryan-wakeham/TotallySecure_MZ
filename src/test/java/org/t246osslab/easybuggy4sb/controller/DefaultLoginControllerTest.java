package org.t246osslab.easybuggy4sb.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

import java.util.Locale;

import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.Config;

public class DefaultLoginControllerTest {

    /** Controller whose authentication result is fixed, so no LDAP server is needed. */
    private static DefaultLoginController controller(final boolean authResult) {
        return new DefaultLoginController() {
            @Override
            protected boolean authUser(String userId, String password) {
                return authResult;
            }

            @Override
            protected boolean isAccountLocked(String userid) {
                return false;
            }
        };
    }

    @Test
    public void sessionIdIsChangedAfterSuccessfulLogin() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String preLoginId = session.getId();
        MockHttpServletRequest req = new MockHttpServletRequest("POST", Config.APP_ROOT + "/login");
        req.setSession(session);
        req.setParameter("userid", "admin");
        req.setParameter("password", "pass");
        MockHttpServletResponse res = new MockHttpServletResponse();

        ModelAndView result = controller(true).doPost(new ModelAndView(), req, res, Locale.ENGLISH);

        assertNull(result);
        // The session ID known to an attacker before login must no longer be valid
        assertNotEquals(preLoginId, req.getSession().getId());
        // Session data is kept on the new session
        assertEquals("authenticated", req.getSession().getAttribute("authNMsg"));
        assertEquals("admin", req.getSession().getAttribute("userid"));
        assertEquals(Config.APP_ROOT + "/admins/main", res.getRedirectedUrl());
    }
}
