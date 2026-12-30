package org.t246osslab.easybuggy4sb.vulnerabilities;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;

import javax.naming.directory.BasicAttribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.ModificationItem;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.Config;
import org.t246osslab.easybuggy4sb.controller.AbstractController;

@Controller
public class CSRFController extends AbstractController {

	@Autowired
	private LdapTemplate ldapTemplate;
	
    static final String CSRF_TOKEN_ATTR = "csrfToken";
    static final String CSRF_TOKEN_PARAM = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    @RequestMapping(value = Config.APP_ROOT + "/admins/csrf", method = RequestMethod.GET)
    public ModelAndView doGet(ModelAndView mav, HttpServletRequest req, Locale locale) {
        setViewAndCommonObjects(mav, locale, "csrf");
        // Synchronizer token: issue a per-session random token and embed it in the form.
        HttpSession session = req.getSession();
        String token = (String) session.getAttribute(CSRF_TOKEN_ATTR);
        if (token == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(CSRF_TOKEN_ATTR, token);
        }
        mav.addObject("csrfToken", token);
        return mav;
    }

    @RequestMapping(value = Config.APP_ROOT + "/admins/csrf", method = RequestMethod.POST)
    protected ModelAndView doPost(ModelAndView mav, HttpServletRequest req, HttpServletResponse res, Locale locale)
            throws IOException {
        setViewAndCommonObjects(mav, locale, "csrf");
        HttpSession session = req.getSession();
        if (session == null) {
            res.sendRedirect(Config.APP_ROOT + "/");
            return null;
        }
        // Reject requests that do not carry the session-bound CSRF token (constant-time comparison).
        String expectedToken = (String) session.getAttribute(CSRF_TOKEN_ATTR);
        String submittedToken = req.getParameter(CSRF_TOKEN_PARAM);
        if (expectedToken == null || submittedToken == null || !MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8), submittedToken.getBytes(StandardCharsets.UTF_8))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        String userid = (String) session.getAttribute("userid");
        String password = StringUtils.trim(req.getParameter("password"));
        if (!StringUtils.isBlank(userid) && !StringUtils.isBlank(password) && password.length() >= 8) {
            try {
				ModificationItem item = new ModificationItem(DirContext.REPLACE_ATTRIBUTE,
						new BasicAttribute("userPassword", password));
				ldapTemplate.modifyAttributes(
						"uid=" + encodeForLDAP(userid.trim()) + ",ou=people,dc=t246osslab,dc=org",
						new ModificationItem[] { item });
            } catch (Exception e) {
                log.error("Exception occurs: ", e);
                mav.addObject("errmsg", msg.getMessage("msg.passwd.change.failed", null, locale));
                return doGet(mav, req, locale);
            }
        } else {
            if (StringUtils.isBlank(password) || password.length() < 8) {
                mav.addObject("errmsg", msg.getMessage("msg.passwd.is.too.short", null, locale));
            } else {
                mav.addObject("errmsg", msg.getMessage("msg.unknown.exception.occur",
                        new String[] { "userid: " + userid }, null, locale));
            }
            return doGet(mav, req, locale);
        }
        // Rotate the token after a successful state change.
        session.removeAttribute(CSRF_TOKEN_ATTR);
        mav.addObject("complete", "true");
        return mav;
    }
}
