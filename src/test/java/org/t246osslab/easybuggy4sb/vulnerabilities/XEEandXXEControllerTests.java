package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import java.io.File;
import java.nio.charset.StandardCharsets;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@RunWith(SpringRunner.class)
@SpringBootTest
@WebAppConfiguration
public class XEEandXXEControllerTests {

	private static final String XML = "<?xml version=\"1.0\"?><users></users>";

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	private final File escapedFile = new File(System.getProperty("java.io.tmpdir"), "eb_path_traversal_probe.xml");

	@Before
	public void setUp() {
		// Built without the security filter chain so only the controller logic is exercised
		mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		escapedFile.delete();
	}

	@After
	public void tearDown() {
		escapedFile.delete();
	}

	private void upload(String path, String originalFilename) throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", originalFilename, "text/xml",
				XML.getBytes(StandardCharsets.UTF_8));
		mockMvc.perform(multipart(path).file(file));
	}

	@Test
	public void traversalFileNameDoesNotEscapeUploadDirectoryOnXee() throws Exception {
		String traversal = "../../../../../../../../../../.." + escapedFile.getAbsolutePath();
		upload("/eb/v1/xee", traversal);
		assertFalse(escapedFile.exists());
	}

	@Test
	public void traversalFileNameDoesNotEscapeUploadDirectoryOnXxe() throws Exception {
		String traversal = "..\\..\\..\\..\\..\\..\\..\\..\\.." + escapedFile.getAbsolutePath();
		upload("/eb/v1/xxe", traversal);
		assertFalse(escapedFile.exists());
	}
}
