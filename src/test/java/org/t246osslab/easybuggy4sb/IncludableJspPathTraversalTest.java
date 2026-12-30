package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

/**
 * Regression tests: includable.jsp must never pass the user-supplied "template"
 * parameter to c:import (path traversal / dangerous file inclusion).
 */
public class IncludableJspPathTraversalTest {

    private static final Path JSP = Paths.get("src/main/webapp/eb/v1/dfi/includable.jsp");

    private static String readJsp() throws IOException {
        return new String(Files.readAllBytes(JSP), StandardCharsets.UTF_8);
    }

    @Test
    public void importUrlDoesNotUseRequestParameter() throws IOException {
        String jsp = readJsp();
        assertFalse(jsp.contains("request.getParameter(\\\"template\\\")"));
        Matcher m = Pattern.compile("<c:import\\s+url=\"([^\"]*)\"").matcher(jsp);
        while (m.find()) {
            String url = m.group(1);
            assertFalse("c:import url must be constant: " + url, url.contains("${") || url.contains("<%"));
        }
    }

    @Test
    public void onlyAllowlistedTemplatesAreImported() throws IOException {
        String jsp = readJsp();
        Matcher m = Pattern.compile("<c:import\\s+url=\"([^\"]*)\"").matcher(jsp);
        int count = 0;
        while (m.find()) {
            count++;
            String url = m.group(1);
            assertTrue(url, url.equals("style_bootstrap.html") || url.equals("style_google_mdl.html")
                    || url.equals("style_materialize.html"));
            // The imported file must exist next to the JSP
            assertTrue(Files.exists(JSP.resolveSibling(url)));
        }
        assertEquals(3, count);
    }
}
