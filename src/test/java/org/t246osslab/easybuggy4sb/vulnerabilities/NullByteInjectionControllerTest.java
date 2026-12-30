package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

import java.util.Locale;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.servlet.ModelAndView;

@RunWith(SpringRunner.class)
@SpringBootTest
public class NullByteInjectionControllerTest {

	@Autowired
	private NullByteInjectionController controller;

	private MockHttpServletResponse call(String fileName) throws Exception {
		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setParameter("fileName", fileName);
		MockHttpServletResponse res = new MockHttpServletResponse();
		ModelAndView result = controller.process(new ModelAndView(), req, res, Locale.ENGLISH);
		assertNull(result);
		return res;
	}

	@Test
	public void nullByteTraversalPayloadIsRejected() throws Exception {
		assertEquals(404, call("../application.properties\u0000").getStatus());
	}

	@Test
	public void pathTraversalPayloadIsRejected() throws Exception {
		assertEquals(404, call("../../application").getStatus());
	}

	@Test
	public void unknownFileNameIsRejected() throws Exception {
		assertEquals(404, call("Other").getStatus());
	}

	@Test
	public void allowedFileNameIsNotRejectedAsUnknown() throws Exception {
		// Known document names pass the allowlist (the PDF itself may be absent in the test classpath)
		assertNotEquals(404, call("AdminGuide").getStatus());
		assertNotEquals(404, call("DeveloperGuide").getStatus());
	}
}
