package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Regression test: the "template" request parameter of includable.jsp must never be used
 * to build the imported resource path (relative path traversal).
 */
public class IncludableJspPathTraversalTest {

    private static final Path JSP = Paths.get("src/main/webapp/eb/v1/dfi/includable.jsp");

    private static String readJsp() throws Exception {
        return new String(Files.readAllBytes(JSP), StandardCharsets.UTF_8);
    }

    @Test
    public void templateParameterIsNotPassedToImport() throws Exception {
        String jsp = readJsp();
        assertFalse(jsp.contains("request.getParameter"));
        assertFalse(jsp.matches("(?s).*<c:import\\s+url=\"[^\"]*(\\$\\{|<%)[^\"]*\".*"));
    }

    @Test
    public void onlyAllowlistedConstantTemplatesAreImported() throws Exception {
        String jsp = readJsp();
        for (String name : new String[] { "style_bootstrap.html", "style_google_mdl.html", "style_materialize.html" }) {
            assertTrue(jsp.contains("${param.template eq '" + name + "'}"));
            assertTrue(jsp.contains("<c:import url=\"" + name + "\" />"));
            assertTrue(Files.exists(JSP.resolveSibling(name)));
        }
    }
}
