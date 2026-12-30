package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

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

/**
 * Verifies that user input is bound as query parameters and never concatenated into the SQL.
 */
public class SQLInjectionReflectionControllerTest {

    private static final String PAYLOAD = "' OR '1'='1";

    private JdbcTemplate jdbcTemplate;
    private SQLInjectionReflectionController controller;

    @Before
    public void setUp() {
        jdbcTemplate = mock(JdbcTemplate.class);
        MessageSource messageSource = mock(MessageSource.class);
        controller = new SQLInjectionReflectionController();
        ReflectionTestUtils.setField(controller, "jdbcTemplate", jdbcTemplate);
        ReflectionTestUtils.setField(controller, "msg", messageSource);
    }

    @Test
    public void maliciousNameIsBoundAsParameter() {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/sqlijc-reflection");
        controller.process(PAYLOAD, "password123", new ModelAndView(), req, Locale.ENGLISH);

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(jdbcTemplate).query(sql.capture(), any(RowMapper.class), eq(PAYLOAD), eq("password123"));
        assertFalse(sql.getValue().contains(PAYLOAD));
        assertEquals("SELECT name, secret FROM users WHERE ispublic = 'true' AND name=? AND password=?",
                sql.getValue());
    }

    @Test
    public void maliciousPasswordIsBoundAsParameter() {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/sqlijc-reflection");
        String password = "x' OR 'a'='a";
        controller.process("alice", password, new ModelAndView(), req, Locale.ENGLISH);

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(jdbcTemplate).query(sql.capture(), any(RowMapper.class), eq("alice"), eq(password));
        assertFalse(sql.getValue().contains(password));
    }

    @Test
    public void shortPasswordDoesNotQuery() {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/sqlijc-reflection");
        controller.process("alice", "short", new ModelAndView(), req, Locale.ENGLISH);

        verify(jdbcTemplate, never()).query(anyString(), any(RowMapper.class), any(Object[].class));
    }
}
