package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.nio.file.Files;
import java.util.Locale;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.context.MessageSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class UnrestrictedSizeUploadControllerTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private UnrestrictedSizeUploadController controller;
    private HttpServletRequest req;
    private File appDir;

    @Before
    public void setUp() throws Exception {
        controller = new UnrestrictedSizeUploadController();
        ReflectionTestUtils.setField(controller, "msg", mock(MessageSource.class));
        appDir = tmp.newFolder("app");
        ServletContext ctx = mock(ServletContext.class);
        when(ctx.getRealPath("")).thenReturn(appDir.getAbsolutePath());
        req = mock(HttpServletRequest.class);
        when(req.getServletContext()).thenReturn(ctx);
    }

    @Test
    public void traversalFileNameIsStrippedToBaseName() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "../../escaped.png", "image/png",
                new byte[] { 1, 2, 3 });

        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        // Nothing is written outside of the upload directory
        assertFalse(new File(appDir.getParentFile(), "escaped.png").exists());
        assertFalse(new File(appDir.getParentFile().getParentFile(), "escaped.png").exists());
        // The file is saved under its base name inside the upload directory
        assertTrue(new File(new File(appDir, "uploadFiles"), "escaped.png").exists());
    }

    @Test
    public void absolutePathFileNameIsStrippedToBaseName() throws Exception {
        File outside = new File(tmp.getRoot(), "abs-escaped.png");
        MockMultipartFile file = new MockMultipartFile("file", outside.getAbsolutePath(), "image/png",
                new byte[] { 1, 2, 3 });

        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        assertFalse(outside.exists());
        assertTrue(new File(new File(appDir, "uploadFiles"), "abs-escaped.png").exists());
    }

    @Test
    public void plainFileNameIsSavedInUploadDirectory() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "plain.png", "image/png", new byte[] { 1, 2, 3 });

        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        File saved = new File(new File(appDir, "uploadFiles"), "plain.png");
        assertTrue(saved.exists());
        assertTrue(Files.size(saved.toPath()) > 0);
    }

    @Test
    public void nonImageExtensionIsRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "../evil.jsp", "text/plain", new byte[] { 1 });

        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        assertFalse(new File(appDir, "evil.jsp").exists());
        assertFalse(new File(new File(appDir, "uploadFiles"), "evil.jsp").exists());
    }
}
