package org.t246osslab.easybuggy4sb;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
public class WebSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    private static String basicAuth() {
        String credentials = Config.AUTH_USER + ":" + Config.AUTH_PASS;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void unmatchedEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/legacy/add").param("a", "1").param("b", "2"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/internal")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/internal/op2")).andExpect(status().isUnauthorized());
        // must be rejected before the command is ever executed
        mockMvc.perform(post("/legacy/runCommand/whoami")).andExpect(status().isUnauthorized());
    }

    @Test
    public void authedEndpointsStillRequireAuthentication() throws Exception {
        mockMvc.perform(get("/v2/authed/getTime")).andExpect(status().isUnauthorized());
    }

    @Test
    public void validCredentialsGrantAccessToUnmatchedEndpoints() throws Exception {
        mockMvc.perform(get("/legacy/add").param("a", "1").param("b", "2")
                .header(HttpHeaders.AUTHORIZATION, basicAuth()))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));
    }

    @Test
    public void trainingApplicationPagesRemainPublic() throws Exception {
        // the page must not be blocked by Spring Security (no 401 challenge)
        int statusCode = mockMvc.perform(get(Config.APP_ROOT + "/ping"))
                .andReturn().getResponse().getStatus();
        org.junit.Assert.assertNotEquals(401, statusCode);
        org.junit.Assert.assertNotEquals(403, statusCode);
    }
}
