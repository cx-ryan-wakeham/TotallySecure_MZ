package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.context.MessageSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.core.model.User;

public class SQLInjectionReflectionControllerTest {

    private SQLInjectionReflectionController controller;
    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        controller = new SQLInjectionReflectionController();
        jdbcTemplate = mock(JdbcTemplate.class);
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("message");
        ReflectionTestUtils.setField(controller, "jdbcTemplate", jdbcTemplate);
        ReflectionTestUtils.setField(controller, "msg", messageSource);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void injectionPayloadIsBoundAsParameterNotConcatenated() {
        String payload = "admin' OR '1'='1' --";
        String password = "password123";
        // Unstubbed mock returns an empty list, i.e. "user does not exist".
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/sqlijc-reflection");
        ModelAndView mav = controller.process(payload, password, new ModelAndView(), req, Locale.ENGLISH);

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> args = ArgumentCaptor.forClass(Object.class);
        verify(jdbcTemplate).query(sql.capture(), any(RowMapper.class), args.capture());

        // The SQL text must not contain any user-supplied data.
        assertFalse(sql.getValue().contains(payload));
        assertFalse(sql.getValue().contains(password));
        assertEquals("SELECT name, secret FROM users WHERE ispublic = 'true' AND name=? AND password=?",
                sql.getValue());
        // User data is passed as bound parameters verbatim.
        assertEquals(payload, args.getAllValues().get(0));
        assertEquals(password, args.getAllValues().get(1));
        assertNotNull(mav.getModel().get("errmsg"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void validCredentialsReturnUserList() {
        User user = new User();
        user.setName("alice");
        List<User> found = Collections.singletonList(user);
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq("alice"), eq("password123")))
                .thenReturn(found);

        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/sqlijc-reflection");
        ModelAndView mav = controller.process("alice", "password123", new ModelAndView(), req, Locale.ENGLISH);

        assertEquals(found, mav.getModel().get("userList"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void shortPasswordDoesNotQueryDatabase() {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/sqlijc-reflection");
        controller.process("alice", "short", new ModelAndView(), req, Locale.ENGLISH);

        verify(jdbcTemplate, never()).query(anyString(), any(RowMapper.class), ArgumentMatchers.<Object>any());
    }
}
