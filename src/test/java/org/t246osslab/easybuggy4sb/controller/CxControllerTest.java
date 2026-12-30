package org.t246osslab.easybuggy4sb.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assume.assumeTrue;

import java.io.File;

import org.junit.Test;

public class CxControllerTest {

    private final CxController controller = new CxController();

    @Test
    public void runCommandEncodesHtmlInCommandOutput() throws Exception {
        assumeTrue(new File("/bin/echo").canExecute());
        // Runtime.exec does not use a shell, so the payload is echoed literally.
        String out = controller.runCommand("/bin/echo <script>alert(1)</script>");
        assertFalse(out.contains("<script>"));
        assertFalse(out.contains("</script>"));
        assertEquals("&lt;script&gt;alert(1)&lt;/script&gt;\n", out);
    }

    @Test
    public void runCommandKeepsPlainOutputUnchanged() throws Exception {
        assumeTrue(new File("/bin/echo").canExecute());
        assertEquals("hello\n", controller.runCommand("/bin/echo hello"));
    }
}
