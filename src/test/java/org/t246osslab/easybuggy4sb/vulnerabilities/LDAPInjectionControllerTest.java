package org.t246osslab.easybuggy4sb.vulnerabilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.test.util.ReflectionTestUtils;
import org.t246osslab.easybuggy4sb.core.model.User;

public class LDAPInjectionControllerTest {

	private LDAPInjectionController controller;
	private LdapTemplate ldapTemplate;

	@Before
	public void setUp() {
		controller = new LDAPInjectionController();
		ldapTemplate = mock(LdapTemplate.class);
		ReflectionTestUtils.setField(controller, "ldapTemplate", ldapTemplate);
	}

	private String captureFilter() {
		ArgumentCaptor<LdapQuery> captor = ArgumentCaptor.forClass(LdapQuery.class);
		verify(ldapTemplate).find(captor.capture(), eq(User.class));
		return captor.getValue().filter().encode();
	}

	@Test
	public void injectionPayloadInUserIdIsEscaped() {
		when(ldapTemplate.find(any(LdapQuery.class), eq(User.class))).thenReturn(Collections.emptyList());

		boolean result = controller.authUser("*)(uid=*", "password1");

		assertFalse(result);
		String filter = captureFilter();
		// LDAP metacharacters must be hex-escaped, not interpreted
		assertEquals("(&(uid=\\2a\\29\\28uid=\\2a)(userPassword=password1))", filter);
	}

	@Test
	public void injectionPayloadInPasswordIsEscaped() {
		when(ldapTemplate.find(any(LdapQuery.class), eq(User.class))).thenReturn(Collections.emptyList());

		boolean result = controller.authUser("admin", "*)(uid=*");

		assertFalse(result);
		String filter = captureFilter();
		assertEquals("(&(uid=admin)(userPassword=\\2a\\29\\28uid=\\2a))", filter);
	}

	@Test
	public void validCredentialsAreNotAltered() {
		when(ldapTemplate.find(any(LdapQuery.class), eq(User.class)))
				.thenReturn(Collections.singletonList(new User()));

		assertTrue(controller.authUser(" admin ", " password1 "));
		assertEquals("(&(uid=admin)(userPassword=password1))", captureFilter());
	}

	@Test
	public void shortOrBlankCredentialsAreRejectedWithoutQuery() {
		assertFalse(controller.authUser("abc", "password1"));
		assertFalse(controller.authUser("admin", "short"));
		assertFalse(controller.authUser("", "password1"));
		verify(ldapTemplate, never()).find(any(LdapQuery.class), eq(User.class));
	}
}
