package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class OGNLExpressionInjectionControllerTest {

    private OGNLExpressionInjectionController controller;

    @Before
    public void setUp() {
        controller = new OGNLExpressionInjectionController();
        ReflectionTestUtils.setField(controller, "msg", mock(MessageSource.class));
    }

    private ModelAndView call(String expression) {
        return controller.process(expression, new ModelAndView(), Locale.ENGLISH);
    }

    @Test
    public void evaluatesArithmetic() {
        ModelAndView mav = call("1 + 2 * (3 - 1)");
        assertEquals(5.0, (Double) mav.getModel().get("value"), 0.0);
        assertNull(mav.getModel().get("errmsg"));
    }

    @Test
    public void evaluatesMathFunctions() {
        assertEquals(2.0, (Double) call("Math.sqrt(4)").getModel().get("value"), 0.0);
        assertEquals(8.0, (Double) call("Math.pow(2, 3)").getModel().get("value"), 0.0);
        assertEquals(Math.PI, (Double) call("Math.PI").getModel().get("value"), 0.0);
    }

    @Test
    public void rejectsOgnlStaticMethodCall() {
        // Would execute an OS command if evaluated as OGNL.
        ModelAndView mav = call("@java.lang.Runtime@getRuntime().exec('touch /tmp/pwned')");
        assertNull(mav.getModel().get("value"));
        assertTrue(mav.getModel().containsKey("errmsg"));
    }

    @Test
    public void rejectsOgnlNewObjectAndMethodChains() {
        String[] payloads = {
                "new java.lang.ProcessBuilder('id').start()",
                "(#a=@java.lang.System@getProperty('user.dir'))",
                "'abc'.length()",
                "Math.getClass()",
                "Math.sqrt(4).toString()",
                "System.exit(0)",
                "1; 2",
        };
        for (String payload : payloads) {
            ModelAndView mav = call(payload);
            assertNull(payload, mav.getModel().get("value"));
            assertTrue(payload, mav.getModel().containsKey("errmsg"));
        }
    }

    @Test
    public void rejectsOverlongAndDeeplyNestedInput() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append('(');
        }
        sb.append('1');
        for (int i = 0; i < 100; i++) {
            sb.append(')');
        }
        assertNull(call(sb.toString()).getModel().get("value"));
    }

    @Test
    public void blankExpressionProducesNoValue() {
        ModelAndView mav = call("  ");
        assertNull(mav.getModel().get("value"));
    }
}
