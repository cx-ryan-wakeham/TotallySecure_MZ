package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Locale;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.servlet.ModelAndView;

@RunWith(SpringRunner.class)
@SpringBootTest
public class CSSInjectionControllerTest {

    @Autowired
    private CSSInjectionController controller;

    @Test
    public void styleBreakoutPayloadIsEncoded() {
        String payload = "</style><script>alert(1)</script>";
        ModelAndView mav = controller.process(payload, new ModelAndView(), Locale.ENGLISH);
        String style = (String) mav.getModel().get("style");
        assertFalse(style.contains("<"));
        assertFalse(style.contains(">"));
        assertFalse(style.contains("</style>"));
    }

    @Test
    public void quotesAreEncoded() {
        ModelAndView mav = controller.process("\"onload=\"x", new ModelAndView(), Locale.ENGLISH);
        String style = (String) mav.getModel().get("style");
        assertFalse(style.contains("\"o"));
        assertTrue(style.contains("&quot;"));
    }

    @Test
    public void plainTextIsPreserved() {
        ModelAndView mav = controller.process("color", new ModelAndView(), Locale.ENGLISH);
        assertTrue("color".equals(mav.getModel().get("style")));
    }
}
