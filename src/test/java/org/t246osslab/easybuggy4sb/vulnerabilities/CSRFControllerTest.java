package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.MessageSource;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

import javax.naming.directory.ModificationItem;

public class CSRFControllerTest {

    private CSRFController controller;
    private LdapTemplate ldapTemplate;
    private MockHttpServletRequest req;
    private MockHttpServletResponse res;

    @Before
    public void setUp() {
        controller = new CSRFController();
        ldapTemplate = mock(LdapTemplate.class);
        MessageSource msg = mock(MessageSource.class);
        when(msg.getMessage(anyString(), any(), any(Locale.class))).thenReturn("message");
        when(msg.getMessage(anyString(), any(), any(), any(Locale.class))).thenReturn("message");
        ReflectionTestUtils.setField(controller, "ldapTemplate", ldapTemplate);
        ReflectionTestUtils.setField(controller, "msg", msg);
        req = new MockHttpServletRequest();
        res = new MockHttpServletResponse();
        req.getSession().setAttribute("userid", "admin");
    }

    @Test
    public void getIssuesSessionBoundToken() {
        ModelAndView mav = controller.doGet(new ModelAndView(), req, Locale.ENGLISH);
        Object token = mav.getModel().get("csrfToken");
        assertNotNull(token);
        assertEquals(token, req.getSession().getAttribute(CSRFController.CSRF_TOKEN_ATTR));
    }

    @Test
    public void postWithoutTokenIsRejected() throws Exception {
        controller.doGet(new ModelAndView(), req, Locale.ENGLISH);
        req.setParameter("password", "newpassword123");

        ModelAndView result = controller.doPost(new ModelAndView(), req, res, Locale.ENGLISH);

        assertNull(result);
        assertEquals(403, res.getStatus());
        verify(ldapTemplate, never()).modifyAttributes(anyString(), any(ModificationItem[].class));
    }

    @Test
    public void postWithWrongTokenIsRejected() throws Exception {
        controller.doGet(new ModelAndView(), req, Locale.ENGLISH);
        req.setParameter("password", "newpassword123");
        req.setParameter(CSRFController.CSRF_TOKEN_PARAM, "forged-token");

        ModelAndView result = controller.doPost(new ModelAndView(), req, res, Locale.ENGLISH);

        assertNull(result);
        assertEquals(403, res.getStatus());
        verify(ldapTemplate, never()).modifyAttributes(anyString(), any(ModificationItem[].class));
    }

    @Test
    public void postWithoutIssuedTokenIsRejected() throws Exception {
        // No GET first: the session holds no token, so even an empty/absent token must fail.
        req.setParameter("password", "newpassword123");
        req.setParameter(CSRFController.CSRF_TOKEN_PARAM, "");

        ModelAndView result = controller.doPost(new ModelAndView(), req, res, Locale.ENGLISH);

        assertNull(result);
        assertEquals(403, res.getStatus());
        verify(ldapTemplate, never()).modifyAttributes(anyString(), any(ModificationItem[].class));
    }

    @Test
    public void postWithValidTokenChangesPassword() throws Exception {
        ModelAndView form = controller.doGet(new ModelAndView(), req, Locale.ENGLISH);
        req.setParameter("password", "newpassword123");
        req.setParameter(CSRFController.CSRF_TOKEN_PARAM, (String) form.getModel().get("csrfToken"));

        ModelAndView result = controller.doPost(new ModelAndView(), req, res, Locale.ENGLISH);

        assertNotNull(result);
        assertEquals("true", result.getModel().get("complete"));
        verify(ldapTemplate).modifyAttributes(anyString(), any(ModificationItem[].class));
        // Token is rotated after use, so it cannot be replayed.
        assertNull(req.getSession().getAttribute(CSRFController.CSRF_TOKEN_ATTR));
        assertTrue(res.getStatus() != 403);
    }
}
