package org.t246osslab.easybuggy4sb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

/**
 * Regression tests for the dangerous file inclusion (CWE-829) fix in
 * includable.jsp: the "template" request parameter must only select among
 * fixed, local templates and must never be used as the import target.
 */
public class DangerousFileInclusionTest {

    private static final Path DFI_DIR = Paths.get("src/main/webapp/eb/v1/dfi");

    private static String readJsp() throws IOException {
        return new String(Files.readAllBytes(DFI_DIR.resolve("includable.jsp")), StandardCharsets.UTF_8);
    }

    @Test
    public void importTargetIsNotTakenFromRequest() throws IOException {
        String jsp = readJsp();
        Matcher m = Pattern.compile("<c:import\\b[^>]*>").matcher(jsp);
        int count = 0;
        while (m.find()) {
            count++;
            String tag = m.group();
            assertFalse("import must not use request data: " + tag, tag.contains("request.getParameter"));
            assertFalse("import must not use EL param: " + tag, tag.contains("${"));
            assertFalse("import must not use scriptlet: " + tag, tag.contains("<%"));
        }
        assertTrue("expected at least one allowlisted import", count > 0);
    }

    @Test
    public void importsAreLimitedToAllowlistedLocalTemplates() throws IOException {
        String jsp = readJsp();
        Set<String> allowed = new HashSet<String>(
                Arrays.asList("style_bootstrap.html", "style_google_mdl.html", "style_materialize.html"));
        Matcher m = Pattern.compile("<c:import\\s+url=\"([^\"]*)\"").matcher(jsp);
        List<String> imported = new ArrayList<String>();
        while (m.find()) {
            imported.add(m.group(1));
        }
        assertEquals(allowed.size(), imported.size());
        for (String url : imported) {
            assertTrue("unexpected import target: " + url, allowed.contains(url));
            assertTrue("template file must exist: " + url, Files.exists(DFI_DIR.resolve(url)));
        }
    }

    @Test
    public void eachImportIsGuardedByExactEqualityOnTheSameTemplate() throws IOException {
        String jsp = readJsp();
        for (String t : new String[] { "style_bootstrap.html", "style_google_mdl.html", "style_materialize.html" }) {
            assertTrue("missing equality guard for " + t,
                    jsp.contains("${param.template eq '" + t + "'}"));
        }
    }
}
