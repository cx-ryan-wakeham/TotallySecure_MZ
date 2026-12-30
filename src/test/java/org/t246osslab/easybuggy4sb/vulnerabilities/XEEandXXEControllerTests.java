package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import java.nio.charset.StandardCharsets;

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

/**
 * Verifies that uploaded XML containing a DTD / external entity is rejected
 * and never resolved (XXE / XEE).
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class XEEandXXEControllerTests {

	private static final String XXE_PAYLOAD = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
			+ "<!DOCTYPE users [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]>"
			+ "<users><user uid=\"&xxe;\" name=\"n\" password=\"p\" phone=\"1\" mail=\"m@example.com\"/></users>";

	private static final String XEE_PAYLOAD = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
			+ "<!DOCTYPE users [<!ENTITY a \"aaaaaaaaaa\"><!ENTITY b \"&a;&a;&a;&a;\">]>"
			+ "<users><user uid=\"&b;\" name=\"n\" password=\"p\" phone=\"1\" mail=\"m@example.com\"/></users>";

	@Autowired
	private MockMvc mockMvc;

	private MvcResult upload(String path, String servletPath, String xml) throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", "evil.xml", "text/xml",
				xml.getBytes(StandardCharsets.UTF_8));
		return mockMvc.perform(multipart(path).file(file).with(request -> {
			request.setServletPath(servletPath);
			return request;
		})).andReturn();
	}

	@Test
	public void xxeDoctypeIsRejectedAndNoEntityResolved() throws Exception {
		MvcResult result = upload(Config.APP_ROOT + "/xxe", "/xxe", XXE_PAYLOAD);
		ModelAndView mav = result.getModelAndView();
		assertNotNull(mav);
		// Parsing must fail before any <user> element is handled
		assertFalse(mav.getModel().containsKey("resultList"));
		assertNotNull(mav.getModel().get("errmsg"));
	}

	@Test
	public void xeeDoctypeIsRejectedAndNoEntityExpanded() throws Exception {
		MvcResult result = upload(Config.APP_ROOT + "/xee", "/xee", XEE_PAYLOAD);
		ModelAndView mav = result.getModelAndView();
		assertNotNull(mav);
		assertFalse(mav.getModel().containsKey("resultList"));
		assertNotNull(mav.getModel().get("errmsg"));
	}
}
