package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.io.File;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class OGNLExpressionInjectionControllerTest {

    private OGNLExpressionInjectionController controller;

    @Before
    public void setUp() {
        controller = new OGNLExpressionInjectionController();
        StaticMessageSource messageSource = new StaticMessageSource();
        messageSource.setUseCodeAsDefaultMessage(true);
        ReflectionTestUtils.setField(controller, "msg", messageSource);
    }

    private ModelAndView call(String expression) {
        return controller.process(expression, new ModelAndView(), Locale.ENGLISH);
    }

    @Test
    public void arithmeticExpressionIsEvaluated() {
        ModelAndView mav = call("1+2*3");
        assertEquals(7, mav.getModel().get("value"));
        assertNull(mav.getModel().get("errmsg"));
    }

    @Test
    public void mathFunctionsAreStillSupported() {
        ModelAndView mav = call("Math.max(3, 9)");
        assertEquals(9, mav.getModel().get("value"));
    }

    @Test
    public void staticCallToOtherClassIsBlocked() {
        ModelAndView mav = call("@java.lang.System@setProperty('ognl.poc', 'x')");
        assertNull(mav.getModel().get("value"));
        assertNotNull(mav.getModel().get("errmsg"));
        assertNull(System.getProperty("ognl.poc"));
    }

    @Test
    public void constructorInvocationIsBlocked() {
        File marker = new File(System.getProperty("java.io.tmpdir"), "ognl_injection_marker_test");
        marker.delete();
        ModelAndView mav = call("new java.io.File('" + marker.getPath() + "').createNewFile()");
        assertNull(mav.getModel().get("value"));
        assertNotNull(mav.getModel().get("errmsg"));
        assertFalse(marker.exists());
    }

    @Test
    public void instanceMethodOnResultIsBlocked() {
        ModelAndView mav = call("Math.abs(1).getClass().getName()");
        assertNull(mav.getModel().get("value"));
        assertNotNull(mav.getModel().get("errmsg"));
    }

    @Test
    public void runtimeExecIsBlocked() {
        ModelAndView mav = call("@java.lang.Runtime@getRuntime().exec('id')");
        assertNull(mav.getModel().get("value"));
        assertNotNull(mav.getModel().get("errmsg"));
    }
}
