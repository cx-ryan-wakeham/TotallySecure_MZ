package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

public class SQLInjectionControllerTest {

    private SQLInjectionController controller;
    private JdbcTemplate jdbcTemplate;
    private javax.servlet.http.HttpServletRequest req;

    @Before
    public void setUp() {
        controller = new SQLInjectionController();
        jdbcTemplate = mock(JdbcTemplate.class);
        MessageSource msg = mock(MessageSource.class);
        when(msg.getMessage(anyString(), any(Object[].class), any(Locale.class))).thenReturn("message");
        ReflectionTestUtils.setField(controller, "jdbcTemplate", jdbcTemplate);
        ReflectionTestUtils.setField(controller, "msg", msg);
        req = mock(javax.servlet.http.HttpServletRequest.class);
        when(req.getMethod()).thenReturn("POST");
    }

    @SuppressWarnings("unchecked")
    private void runAndAssertParameterized(String name, String password) {
        when(jdbcTemplate.query(anyString(), any(Object[].class), any(RowMapper.class)))
                .thenReturn(Collections.emptyList());

        controller.process(name, password, new ModelAndView(), req, Locale.ENGLISH);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> argsCaptor = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate).query(sqlCaptor.capture(), argsCaptor.capture(), any(RowMapper.class));

        // The SQL text must be constant: user data is bound, never concatenated.
        assertEquals("SELECT  name, secret from USERS where name=? or password=?", sqlCaptor.getValue());
        assertFalse(sqlCaptor.getValue().contains(name.trim()));
        assertArrayEquals(new Object[] { name.trim(), password.trim() }, argsCaptor.getValue());
    }

    @Test
    public void normalInputIsBoundAsParameters() {
        runAndAssertParameterized("alice", "password123");
    }

    @Test
    public void injectionInNameIsBoundAsDataNotSql() {
        runAndAssertParameterized("' OR '1'='1' --", "password123");
    }

    @Test
    public void injectionInPasswordIsBoundAsDataNotSql() {
        runAndAssertParameterized("alice", "x' OR 'a'='a");
    }
}
