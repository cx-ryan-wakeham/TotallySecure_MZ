package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.MessageSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class UnrestrictedExtensionUploadControllerTest {

    private Path baseDir;
    private UnrestrictedExtensionUploadController controller;
    private HttpServletRequest req;

    @Before
    public void setUp() throws Exception {
        baseDir = Files.createTempDirectory("ureupload-test");
        controller = new UnrestrictedExtensionUploadController();
        MessageSource msg = mock(MessageSource.class);
        ReflectionTestUtils.setField(controller, "msg", msg);

        ServletContext ctx = mock(ServletContext.class);
        when(ctx.getRealPath("")).thenReturn(baseDir.toString());
        req = mock(HttpServletRequest.class);
        when(req.getServletContext()).thenReturn(ctx);
    }

    @After
    public void tearDown() throws Exception {
        deleteRecursively(baseDir.toFile());
    }

    private static void deleteRecursively(File f) {
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) {
                deleteRecursively(c);
            }
        }
        f.delete();
    }

    @Test
    public void traversalFileNameIsConfinedToUploadDirectory() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "../../escaped.txt", "text/plain",
                "data".getBytes());
        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        // Nothing is written outside the upload directory
        assertFalse(new File(baseDir.toFile(), "escaped.txt").exists());
        assertFalse(new File(baseDir.getParent().toFile(), "escaped.txt").exists());
        // Only the bare file name is used inside the upload directory
        assertTrue(new File(new File(baseDir.toFile(), "uploadFiles"), "escaped.txt").exists());
    }

    @Test
    public void absolutePathFileNameIsConfinedToUploadDirectory() throws Exception {
        Path outside = Files.createTempDirectory("ureupload-outside");
        try {
            MockMultipartFile file = new MockMultipartFile("file", outside.resolve("abs.txt").toString(),
                    "text/plain", "data".getBytes());
            controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

            assertFalse(outside.resolve("abs.txt").toFile().exists());
            assertTrue(new File(new File(baseDir.toFile(), "uploadFiles"), "abs.txt").exists());
        } finally {
            deleteRecursively(outside.toFile());
        }
    }

    @Test
    public void plainFileNameIsSavedInUploadDirectory() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "plain.txt", "text/plain", "data".getBytes());
        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        assertTrue(new File(new File(baseDir.toFile(), "uploadFiles"), "plain.txt").exists());
    }

    @Test
    public void dotDotFileNameIsRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "..", "text/plain", "data".getBytes());
        controller.doPost(file, new ModelAndView(), req, Locale.ENGLISH);

        File[] saved = new File(baseDir.toFile(), "uploadFiles").listFiles();
        assertTrue(saved == null || saved.length == 0);
    }
}
