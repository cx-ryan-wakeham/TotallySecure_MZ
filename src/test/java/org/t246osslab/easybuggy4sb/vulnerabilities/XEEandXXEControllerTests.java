package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import java.io.File;
import java.nio.charset.StandardCharsets;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.t246osslab.easybuggy4sb.Config;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class XEEandXXEControllerTests {

	private static final String TRAVERSAL_FILE_NAME = "xxe-traversal-test.xml";

	@Autowired
	private MockMvc mockMvc;

	@After
	public void cleanUp() {
		new File(System.getProperty("user.dir"), TRAVERSAL_FILE_NAME).delete();
		new File(new File(System.getProperty("user.dir")).getParentFile(), TRAVERSAL_FILE_NAME).delete();
	}

	/**
	 * A file name containing parent directory references must not make the
	 * uploaded content land outside of the upload directory.
	 */
	@Test
	public void uploadedFileNameWithPathTraversalIsNotWrittenOutsideSaveDir() throws Exception {
		byte[] xml = "<users></users>".getBytes(StandardCharsets.UTF_8);
		for (String path : new String[] { "xxe", "xee" }) {
			for (String name : new String[] { "../" + TRAVERSAL_FILE_NAME, "../../" + TRAVERSAL_FILE_NAME,
					"..\\" + TRAVERSAL_FILE_NAME }) {
				MockMultipartFile file = new MockMultipartFile("file", name, "text/xml", xml);
				mockMvc.perform(multipart(Config.APP_ROOT + "/" + path).file(file));

				assertFalse(new File(System.getProperty("user.dir"), TRAVERSAL_FILE_NAME).exists());
				assertFalse(new File(new File(System.getProperty("user.dir")).getParentFile(), TRAVERSAL_FILE_NAME)
						.exists());
			}
		}
	}
}
