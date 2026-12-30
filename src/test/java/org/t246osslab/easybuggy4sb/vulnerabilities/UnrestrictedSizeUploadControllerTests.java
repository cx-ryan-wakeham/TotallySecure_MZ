package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.util.Locale;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class UnrestrictedSizeUploadControllerTests {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private UnrestrictedSizeUploadController controller;
    private HttpServletRequest req;
    private File appRoot;

    @Before
    public void setUp() throws Exception {
        controller = new UnrestrictedSizeUploadController();
        StaticMessageSource messages = new StaticMessageSource();
        messages.setUseCodeAsDefaultMessage(true);
        ReflectionTestUtils.setField(controller, "msg", messages);

        appRoot = tmp.newFolder("app");
        ServletContext ctx = mock(ServletContext.class);
        when(ctx.getRealPath("")).thenReturn(appRoot.getAbsolutePath());
        req = mock(HttpServletRequest.class);
        when(req.getServletContext()).thenReturn(ctx);
    }

    @Test
    public void traversalFileNameIsConfinedToUploadDir() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "../../evil.png", "image/png", new byte[] { 1, 2, 3 });
        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        // Nothing is written outside of the upload directory
        assertFalse(new File(appRoot, "evil.png").exists());
        assertFalse(new File(appRoot.getParentFile(), "evil.png").exists());
        // The file is saved under its base name inside the upload directory
        assertTrue(new File(new File(appRoot, "uploadFiles"), "evil.png").exists());
    }

    @Test
    public void backslashTraversalFileNameIsConfinedToUploadDir() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "..\\..\\evil2.png", "image/png", new byte[] { 1, 2, 3 });
        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        assertFalse(new File(appRoot, "evil2.png").exists());
        assertFalse(new File(appRoot.getParentFile(), "evil2.png").exists());
    }

    @Test
    public void plainFileNameIsSavedInUploadDir() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "plain.png", "image/png", new byte[] { 1, 2, 3 });
        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        assertTrue(new File(new File(appRoot, "uploadFiles"), "plain.png").exists());
    }
}
