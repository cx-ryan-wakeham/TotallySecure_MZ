package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class CSSInjectionControllerTest {

    private static final String DEFAULT_STYLE = "@import url('https://maxcdn.bootstrapcdn.com/bootstrap/3.3.7/css/bootstrap.min.css');";

    private CSSInjectionController controller;

    @Before
    public void setUp() {
        controller = new CSSInjectionController();
        ReflectionTestUtils.setField(controller, "msg", new StaticMessageSource());
    }

    private Object styleFor(String input) {
        ModelAndView mav = controller.process(input, new ModelAndView(), Locale.ENGLISH);
        return mav.getModel().get("style");
    }

    @Test
    public void allowedStyleIsAccepted() {
        String bulma = "@import url('https://cdn.jsdelivr.net/npm/bulma@0.8.0/css/bulma.min.css');";
        assertEquals(bulma, styleFor(bulma));
    }

    @Test
    public void defaultStyleIsAccepted() {
        assertEquals(DEFAULT_STYLE, styleFor(DEFAULT_STYLE));
    }

    @Test
    public void scriptInjectionIsNotReflected() {
        Object style = styleFor("</style><script>alert(1)</script>");
        assertEquals(DEFAULT_STYLE, style);
        assertFalse(style.toString().contains("<script>"));
    }

    @Test
    public void arbitraryCssIsNotReflected() {
        assertEquals(DEFAULT_STYLE, styleFor("@import url('https://evil.example/x.css');"));
    }

    @Test
    public void nullStyleFallsBackToDefault() {
        assertEquals(DEFAULT_STYLE, styleFor(null));
    }
}
