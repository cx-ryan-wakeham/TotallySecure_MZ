package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class CodeInjectionControllerTest {

    private CodeInjectionController controller;

    @Before
    public void setUp() {
        controller = new CodeInjectionController();
        MessageSource msg = mock(MessageSource.class);
        when(msg.getMessage(any(String.class), any(), any(Locale.class))).thenReturn("message");
        when(msg.getMessage(any(String.class), any(), any(), any(Locale.class))).thenReturn("message");
        ReflectionTestUtils.setField(controller, "msg", msg);
    }

    private ModelAndView call(String json) {
        return controller.process(json, new ModelAndView(), Locale.ENGLISH);
    }

    @Test
    public void validJsonIsAccepted() {
        ModelAndView mav = call("{\"name\": \"value\", \"list\": [1, 2, 3]}");
        assertNotNull(mav.getModel().get("msg"));
        assertNull(mav.getModel().get("errmsg"));
    }

    @Test
    public void invalidJsonIsRejected() {
        ModelAndView mav = call("{\"name\": ");
        assertNotNull(mav.getModel().get("errmsg"));
    }

    @Test
    public void scriptInjectionPayloadIsNotExecuted() {
        // Payload that would break out of JSON.parse('...') in the old eval-based implementation
        String payload = "1');java.lang.System.setProperty('codeinjection.test','pwned');('";
        ModelAndView mav = call(payload);
        assertNotNull(mav.getModel().get("errmsg"));
        assertFalse("pwned".equals(System.getProperty("codeinjection.test")));
    }

    @Test
    public void trailingContentIsRejected() {
        ModelAndView mav = call("{\"a\":1} garbage");
        assertNotNull(mav.getModel().get("errmsg"));
    }
}
