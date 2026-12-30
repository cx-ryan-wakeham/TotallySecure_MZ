package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Regression test: the header template import in includable.jsp must never be
 * built from the user supplied "template" request parameter.
 */
public class IncludableJspXssTest {

    private static final String JSP = "src/main/webapp/eb/v1/dt/includable.jsp";

    private static String headerSection() throws Exception {
        String content = new String(Files.readAllBytes(Paths.get(JSP)), StandardCharsets.UTF_8);
        int start = content.indexOf("<!-- header section start -->");
        int end = content.indexOf("<!-- header section end -->");
        assertTrue(start >= 0 && end > start);
        return content.substring(start, end);
    }

    @Test
    public void headerImportDoesNotUseRequestParameter() throws Exception {
        String header = headerSection();
        assertFalse(header.contains("request.getParameter"));
        assertFalse(header.contains("<%="));
    }

    @Test
    public void headerImportUsesAllowlistedConstants() throws Exception {
        String header = headerSection();
        assertTrue(header.contains("param.template eq 'basic'"));
        assertTrue(header.contains("<c:import url=\"basic_header.html\" />"));
        assertTrue(header.contains("param.template eq 'monochro'"));
        assertTrue(header.contains("<c:import url=\"monochro_header.html\" />"));
    }
}
