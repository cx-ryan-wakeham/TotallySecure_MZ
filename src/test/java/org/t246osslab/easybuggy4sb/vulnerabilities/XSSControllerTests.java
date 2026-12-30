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
public class XSSControllerTests {

    @Autowired
    private XSSController controller;

    @Test
    public void scriptPayloadIsHtmlEncoded() {
        String payload = "<script>alert(1)</script>";
        ModelAndView mav = controller.process(payload, new ModelAndView(), Locale.ENGLISH);
        String msg = (String) mav.getModel().get("msg");
        assertFalse(msg.contains("<script>"));
        assertFalse(msg.contains("</script>"));
        assertTrue(msg.contains("&lt;script&gt;"));
    }

    @Test
    public void attributeBreakoutPayloadIsEncoded() {
        String payload = "\"><img src=x onerror=alert(1)>";
        ModelAndView mav = controller.process(payload, new ModelAndView(), Locale.ENGLISH);
        String msg = (String) mav.getModel().get("msg");
        assertFalse(msg.contains("<img"));
        assertFalse(msg.contains("\""));
    }

    @Test
    public void benignInputIsStillReversed() {
        ModelAndView mav = controller.process("abc", new ModelAndView(), Locale.ENGLISH);
        String msg = (String) mav.getModel().get("msg");
        assertTrue(msg.startsWith("abc:"));
        assertTrue(msg.endsWith("cba"));
    }
}
