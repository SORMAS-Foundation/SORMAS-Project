package de.symeda.sormas.backend.user;

import static de.symeda.sormas.backend.user.UserHelper.isRestrictedToAssignEntities;

import java.security.Principal;
import java.util.Optional;
import java.util.Set;

import javax.annotation.Resource;
import javax.ejb.LocalBean;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.FlushModeType;
import javax.persistence.PersistenceContext;

import de.symeda.sormas.api.audit.AuditIgnore;
import de.symeda.sormas.api.user.OidcCallerPrincipal;
import de.symeda.sormas.api.user.SormasCallerPrincipal;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.backend.util.ModelConstants;

/**
 * Resolves the current user from the caller principal.
 * <p>
 * The user is identified by the ID carried by {@link SormasCallerPrincipal} and is read from the caller's persistence
 * context. The result is therefore a managed entity in the current transaction: repeated calls return the same instance
 * without a query, lazy associations can be loaded, and changes to the user's rights and jurisdiction take effect in the
 * next transaction.
 * <p>
 * Nothing is cached across transactions.
 */
@Stateless
@LocalBean
@AuditIgnore
public class CurrentUserService {

	private static final String SYSTEM_USER_NAME = "SYSTEM";
	private static final String ANONYMOUS_USER_NAME = "ANONYMOUS";

	@Resource
	private SessionContext context;

	@PersistenceContext(unitName = ModelConstants.PERSISTENCE_UNIT_NAME)
	private EntityManager em;

	/**
	 * @return the current user as a managed entity of the caller's persistence context, or {@code null} for system and anonymous
	 *         callers
	 */
	public User getCurrentUser() {
		Long userId = getCurrentUserId();
		return userId != null ? em.find(User.class, userId) : null;
	}

	/**
	 * @return a reference to the current user for use as the value of an association, without loading the user; {@code null} for
	 *         system and anonymous callers
	 */
	public User getCurrentUserReference() {
		Long userId = getCurrentUserId();
		return userId != null ? em.getReference(User.class, userId) : null;
	}

	/**
	 * Returns the current caller's access token, if authenticated through OIDC.
	 * The token belongs to this invocation, not to the User entity.
	 */
	public Optional<String> getCurrentAccessToken() {
		Principal principal = context.getCallerPrincipal();
		if (principal instanceof OidcCallerPrincipal) {
			return Optional.ofNullable(((OidcCallerPrincipal) principal).getAccessToken());
		}
		return Optional.empty();
	}

	public boolean hasUserRight(UserRight userRight) {
		// this only works for user rights that are used in RolesAllowed or DeclareRoles annotations.
		// return context.isCallerInRole(userRight.name());
		// We don't want to have to do this for all the user rights, so we check against the user rights of the current user instead
		User currentUser = getCurrentUser();
		if (currentUser == null || currentUser.getUserRoles() == null) {
			return false;
		}

		return currentUser.hasUserRight(userRight);
	}

	public boolean hasAnyUserRight(Set<UserRight> userRights) {
		// this only works for user rights that are used in RolesAllowed or DeclareRoles annotations.
		// return context.isCallerInRole(userRight.name());
		// We don't want to have to do this for all the user rights, so we check against the user rights of the current user instead
		User currentUser = getCurrentUser();
		if (currentUser == null || currentUser.getUserRoles() == null) {
			return false;
		}

		return currentUser.hasAnyUserRight(userRights);
	}

	public boolean isRestrictedToAssignedEntities() {
		return isRestrictedToAssignEntities(getCurrentUser());
	}

	private Long getCurrentUserId() {
		Principal principal = context.getCallerPrincipal();
		if (principal == null) {
			return null;
		}

		if (principal instanceof SormasCallerPrincipal) {
			Long userId = ((SormasCallerPrincipal) principal).getUserId();
			if (userId != null) {
				return userId;
			}
		}

		String userName = principal.getName();
		if (userName == null || SYSTEM_USER_NAME.equals(userName) || ANONYMOUS_USER_NAME.equals(userName)) {
			return null;
		}

		// a caller authenticated without a SormasCallerPrincipal: look the user up by name
		return findUserIdByUserName(userName);
	}

	private Long findUserIdByUserName(String userName) {
		// this may run while the  context is being flushed (change user listener), 
		// avoid the trigger another flush
		return em.createQuery("SELECT u.id FROM " + User.TABLE_NAME + " u WHERE LOWER(u." + User.USER_NAME + ") = :userName", Long.class)
			.setParameter("userName", userName.toLowerCase())
			.setFlushMode(FlushModeType.COMMIT)
			.setMaxResults(1)
			.getResultStream()
			.findFirst()
			.orElse(null);
	}
}
