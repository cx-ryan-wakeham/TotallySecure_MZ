package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class OGNLExpressionInjectionReflectionControllerTests {

    private OGNLExpressionInjectionReflectionController controller;

    @Before
    public void setUp() {
        controller = new OGNLExpressionInjectionReflectionController();
        MessageSource msg = mock(MessageSource.class);
        when(msg.getMessage(anyString(), any(), any(), any())).thenReturn("invalid expression");
        when(msg.getMessage(anyString(), any(), any())).thenReturn("message");
        ReflectionTestUtils.setField(controller, "msg", msg);
    }

    @Test
    public void arithmeticExpressionIsEvaluated() {
        ModelAndView mav = controller.process("1+2*3", new ModelAndView(), Locale.ENGLISH);
        assertEquals(7, mav.getModel().get("result"));
        assertNull(mav.getModel().get("errmsg"));
    }

    @Test
    public void staticMethodCallIsNotExecuted() {
        ModelAndView mav = controller.process("T(java.lang.System).setProperty('eb.pwned','1')",
                new ModelAndView(), Locale.ENGLISH);
        assertNull(System.getProperty("eb.pwned"));
        assertNull(mav.getModel().get("result"));
        assertNotNull(mav.getModel().get("errmsg"));
    }

    @Test
    public void objectConstructionIsNotExecuted() {
        ModelAndView mav = controller.process("new java.lang.ProcessBuilder('id').start()",
                new ModelAndView(), Locale.ENGLISH);
        assertNull(mav.getModel().get("result"));
        assertNotNull(mav.getModel().get("errmsg"));
    }

    @Test
    public void methodCallOnLiteralIsNotExecuted() {
        ModelAndView mav = controller.process("'a'.getClass().forName('java.lang.Runtime')",
                new ModelAndView(), Locale.ENGLISH);
        assertNull(mav.getModel().get("result"));
        assertNotNull(mav.getModel().get("errmsg"));
    }
}
