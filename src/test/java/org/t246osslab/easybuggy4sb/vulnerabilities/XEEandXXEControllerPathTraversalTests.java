package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import java.io.File;
import java.util.UUID;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies that the uploaded file name supplied by the client cannot be used to write outside of the upload directory.
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
public class XEEandXXEControllerPathTraversalTests {

    @Autowired
    private MockMvc mockMvc;

    private void assertTraversalBlocked(String endpoint) throws Exception {
        String unique = "traversal-" + UUID.randomUUID() + ".xml";
        File escaped = new File(System.getProperty("java.io.tmpdir"), unique);
        try {
            String maliciousName = "../../../../../../../../../../../../../../../.." + escaped.getAbsolutePath();
            MockMultipartFile payload = new MockMultipartFile("file", maliciousName, "text/xml",
                    "<?xml version=\"1.0\"?><users></users>".getBytes("UTF-8"));
            mockMvc.perform(multipart(endpoint).file(payload));
            // The file must not have been created outside of the upload directory
            assertFalse(escaped.exists());
        } finally {
            if (escaped.exists()) {
                escaped.delete();
            }
        }
    }

    @Test
    public void relativeTraversalInXeeUploadIsNotWritten() throws Exception {
        assertTraversalBlocked("/eb/v1/xee");
    }

    @Test
    public void relativeTraversalInXxeUploadIsNotWritten() throws Exception {
        assertTraversalBlocked("/eb/v1/xxe");
    }
}
