package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.MessageSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.core.model.User;

public class SQLInjectionControllerTest {

    private SQLInjectionController controller;
    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        controller = new SQLInjectionController();
        jdbcTemplate = mock(JdbcTemplate.class);
        MessageSource msg = mock(MessageSource.class);
        when(msg.getMessage(anyString(), any(), any(Locale.class))).thenReturn("message");
        ReflectionTestUtils.setField(controller, "jdbcTemplate", jdbcTemplate);
        ReflectionTestUtils.setField(controller, "msg", msg);
    }

    @Test
    public void injectionPayloadIsBoundAsParameterNotConcatenated() {
        String payload = "' or '1'='1";
        when(jdbcTemplate.query(anyString(), any(Object[].class), any(RowMapper.class)))
                .thenReturn(Collections.<User>emptyList());

        controller.process("admin", payload + "12345678", new ModelAndView(),
                new MockHttpServletRequest("POST", "/sqlijc"), Locale.ENGLISH);

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> args = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate).query(sql.capture(), args.capture(), any(RowMapper.class));

        // SQL text must be a constant template with placeholders only
        assertEquals("SELECT  name, secret from USERS where name=? or password=?", sql.getValue());
        assertFalse(sql.getValue().contains("1'='1"));
        // Untrusted values are passed as bound parameters
        assertArrayEquals(new Object[] { "admin", payload + "12345678" }, args.getValue());
    }

    @Test
    public void invalidInputDoesNotQueryDatabase() {
        controller.process("admin", "short", new ModelAndView(),
                new MockHttpServletRequest("POST", "/sqlijc"), Locale.ENGLISH);
        verify(jdbcTemplate, never()).query(anyString(), any(Object[].class), any(RowMapper.class));
    }

    @Test
    public void matchingUsersAreReturned() {
        User user = new User();
        user.setName("admin");
        when(jdbcTemplate.query(anyString(), any(Object[].class), any(RowMapper.class)))
                .thenReturn(Collections.singletonList(user));

        ModelAndView mav = controller.process("admin", "password1", new ModelAndView(),
                new MockHttpServletRequest("POST", "/sqlijc"), Locale.ENGLISH);

        assertTrue(mav.getModel().containsKey("userList"));
    }
}
