package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;

import javax.imageio.ImageIO;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.Config;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class UnrestrictedSizeUploadControllerTests {

    @Autowired
    private MockMvc mockMvc;

    private static byte[] pngBytes() throws Exception {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    private ModelAndView upload(String originalName) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", originalName, "image/png", pngBytes());
        MvcResult result = mockMvc.perform(multipart(Config.APP_ROOT + "/ursupload").file(file)).andReturn();
        return result.getModelAndView();
    }

    @Test
    public void relativeTraversalIsStrippedToBaseName() throws Exception {
        ModelAndView mav = upload("../../traversal-test-1.png");
        assertEquals("uploadFiles/traversal-test-1.png", mav.getModel().get("upladFilePath"));
        assertFalse(new File(System.getProperty("user.dir"), "traversal-test-1.png").exists());
        new File(System.getProperty("user.dir") + "/uploadFiles/traversal-test-1.png").delete();
    }

    @Test
    public void backslashTraversalIsStrippedToBaseName() throws Exception {
        ModelAndView mav = upload("..\\..\\traversal-test-2.png");
        assertEquals("uploadFiles/traversal-test-2.png", mav.getModel().get("upladFilePath"));
        new File(System.getProperty("user.dir") + "/uploadFiles/traversal-test-2.png").delete();
    }

    @Test
    public void absolutePathIsStrippedToBaseName() throws Exception {
        ModelAndView mav = upload("/tmp/traversal-test-3.png");
        assertEquals("uploadFiles/traversal-test-3.png", mav.getModel().get("upladFilePath"));
        assertFalse(new File("/tmp/traversal-test-3.png").exists());
        new File(System.getProperty("user.dir") + "/uploadFiles/traversal-test-3.png").delete();
    }

    @Test
    public void plainFileNameStillWorks() throws Exception {
        ModelAndView mav = upload("traversal-test-4.png");
        assertEquals("uploadFiles/traversal-test-4.png", mav.getModel().get("upladFilePath"));
        new File(System.getProperty("user.dir") + "/uploadFiles/traversal-test-4.png").delete();
    }
}
