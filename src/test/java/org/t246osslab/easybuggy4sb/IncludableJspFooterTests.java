package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Regression tests for CWE-829 in includable.jsp: the footer included by the page must be
 * chosen from a fixed allowlist and never built from the "template" request parameter.
 */
public class IncludableJspFooterTests {

    private static final Path JSP = Paths.get("src/main/webapp/eb/v1/dt/includable.jsp");

    private String footerSection() throws Exception {
        String jsp = new String(Files.readAllBytes(JSP), StandardCharsets.UTF_8);
        int start = jsp.indexOf("<!-- footer section start -->");
        int end = jsp.indexOf("<!-- footer section end -->");
        assertTrue(start >= 0 && end > start);
        return jsp.substring(start, end);
    }

    @Test
    public void footerImportDoesNotUseRequestParameter() throws Exception {
        String footer = footerSection();
        assertFalse(footer.contains("getParameter"));
        assertFalse(footer.contains("<%="));
        assertFalse(footer.contains("param.template}_footer"));
    }

    @Test
    public void footerImportsAreConstantAllowlistedFiles() throws Exception {
        String footer = footerSection();
        assertTrue(footer.contains("<c:import url=\"basic_footer.html\" />"));
        assertTrue(footer.contains("<c:import url=\"monochro_footer.html\" />"));
        // Exactly the two allowlisted imports, nothing else
        assertEquals(2, footer.split("<c:import", -1).length - 1);
    }

    @Test
    public void allowlistedFootersExist() {
        assertTrue(Files.exists(Paths.get("src/main/webapp/eb/v1/dt/basic_footer.html")));
        assertTrue(Files.exists(Paths.get("src/main/webapp/eb/v1/dt/monochro_footer.html")));
    }
}
