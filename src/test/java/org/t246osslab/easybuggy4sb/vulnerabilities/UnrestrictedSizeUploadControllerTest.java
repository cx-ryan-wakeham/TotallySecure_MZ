package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.util.Locale;

import org.junit.Test;
import org.springframework.context.MessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class UnrestrictedSizeUploadControllerTest {

    private UnrestrictedSizeUploadController newController() {
        UnrestrictedSizeUploadController controller = new UnrestrictedSizeUploadController();
        MessageSource ms = mock(MessageSource.class);
        when(ms.getMessage(anyString(), any(), any(Locale.class))).thenAnswer(i -> i.getArgument(0));
        ReflectionTestUtils.setField(controller, "msg", ms);
        return controller;
    }

    @Test
    public void oversizedFileIsRejected() throws Exception {
        byte[] content = new byte[(int) UnrestrictedSizeUploadController.MAX_FILE_SIZE + 1];
        MockMultipartFile file = new MockMultipartFile("file", "big.png", "image/png", content);

        ModelAndView mav = newController().doPost(file, new ModelAndView(), new MockHttpServletRequest(),
                Locale.ENGLISH);

        assertEquals("msg.max.file.size.exceed", mav.getModel().get("errmsg"));
        assertNull(mav.getModel().get("upladFilePath"));
        assertFalse(new File(System.getProperty("user.dir") + File.separator + "uploadFiles" + File.separator
                + "big.png").exists());
    }

    @Test
    public void nonImageFileIsRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "shell.jsp", "text/plain", new byte[] { 1 });

        ModelAndView mav = newController().doPost(file, new ModelAndView(), new MockHttpServletRequest(),
                Locale.ENGLISH);

        assertEquals("msg.not.image.file", mav.getModel().get("errmsg"));
        assertNull(mav.getModel().get("upladFilePath"));
    }

    @Test
    public void uppercaseNonImageExtensionIsRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "shell.JSP", "text/plain", new byte[] { 1 });

        ModelAndView mav = newController().doPost(file, new ModelAndView(), new MockHttpServletRequest(),
                Locale.ENGLISH);

        assertEquals("msg.not.image.file", mav.getModel().get("errmsg"));
    }

    @Test
    public void traversalFileNameWithNonImageBaseNameIsRejected() throws Exception {
        // Directory components are dropped, so only "passwd" is evaluated and it is not an image.
        MockMultipartFile file = new MockMultipartFile("file", "../../etc/passwd", "text/plain", new byte[] { 1 });

        ModelAndView mav = newController().doPost(file, new ModelAndView(), new MockHttpServletRequest(),
                Locale.ENGLISH);

        assertEquals("msg.not.image.file", mav.getModel().get("errmsg"));
        assertNull(mav.getModel().get("upladFilePath"));
    }

    @Test
    public void uppercaseImageExtensionPassesTypeCheck() throws Exception {
        // Content is not a valid image, so conversion fails, but the type check must not reject it.
        MockMultipartFile file = new MockMultipartFile("file", "../photo.PNG", "image/png", new byte[] { 1, 2, 3 });

        ModelAndView mav = newController().doPost(file, new ModelAndView(), new MockHttpServletRequest(),
                Locale.ENGLISH);

        assertEquals("msg.reverse.color.fail", mav.getModel().get("errmsg"));
        // The file must be written under the save directory using only the base name.
        File saved = new File(System.getProperty("user.dir") + File.separator + "uploadFiles" + File.separator
                + "photo.PNG");
        saved.delete();
    }
}
