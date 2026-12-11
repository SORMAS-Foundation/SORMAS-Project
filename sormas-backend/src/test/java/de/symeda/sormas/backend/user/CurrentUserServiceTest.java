package de.symeda.sormas.backend.user;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import javax.ejb.SessionContext;
import javax.persistence.EntityManager;
import javax.security.enterprise.CallerPrincipal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.symeda.sormas.api.user.OidcCallerPrincipal;
import de.symeda.sormas.api.user.SormasCallerPrincipal;

@ExtendWith(MockitoExtension.class)
public class CurrentUserServiceTest {

	@Mock
	private SessionContext context;

	@Mock
	private EntityManager em;

	@InjectMocks
	private CurrentUserService service;

	@Test
	public void testCurrentUserIsFoundByPrincipalUserId() {
		User user = new User();
		when(context.getCallerPrincipal()).thenReturn(new SormasCallerPrincipal("renamed-since-login", 7L));
		when(em.find(User.class, 7L)).thenReturn(user);

		assertSame(user, service.getCurrentUser());
	}

	@Test
	public void testOidcPrincipalCarriesUserId() {
		User user = new User();
		when(context.getCallerPrincipal()).thenReturn(new OidcCallerPrincipal("oidc-user", 8L, "token"));
		when(em.find(User.class, 8L)).thenReturn(user);

		assertSame(user, service.getCurrentUser());
	}

	@Test
	public void testCurrentUserReferenceDoesNotLoadTheUser() {
		User reference = new User();
		when(context.getCallerPrincipal()).thenReturn(new SormasCallerPrincipal("test-user", 7L));
		when(em.getReference(User.class, 7L)).thenReturn(reference);

		assertSame(reference, service.getCurrentUserReference());
	}

	@Test
	public void testSystemAndAnonymousCallersHaveNoCurrentUser() {
		when(context.getCallerPrincipal()).thenReturn(new CallerPrincipal("SYSTEM"), new CallerPrincipal("ANONYMOUS"));

		assertNull(service.getCurrentUser());
		assertNull(service.getCurrentUserReference());
		verifyNoInteractions(em);
	}

	@Test
	public void testMissingPrincipalHasNoCurrentUser() {
		assertNull(service.getCurrentUser());
		verifyNoInteractions(em);
	}
}
