package de.symeda.sormas.api.user;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;

/**
 * Authenticated caller and the access token for this authentication session.
 * Must not be persisted with user data.
 */
public final class OidcCallerPrincipal extends SormasCallerPrincipal {

	private static final long serialVersionUID = 1L;

	private final String accessToken;

	public OidcCallerPrincipal(String username, Long userId, String accessToken) {
		super(username, userId);
		this.accessToken = accessToken;
	}

	public String getAccessToken() {
		return accessToken;
	}

	// CallerPrincipal is not serializable and has no no-argument constructor.
	private Object writeReplace() {
		return new SerializationProxy(getName(), getUserId(), accessToken);
	}

	private void readObject(ObjectInputStream stream) throws InvalidObjectException {
		throw new InvalidObjectException("Serialization proxy required");
	}

	private static final class SerializationProxy implements Serializable {

		private static final long serialVersionUID = 1L;

		private final String username;
		private final Long userId;
		private final String accessToken;

		private SerializationProxy(String username, Long userId, String accessToken) {
			this.username = username;
			this.userId = userId;
			this.accessToken = accessToken;
		}

		private Object readResolve() {
			return new OidcCallerPrincipal(username, userId, accessToken);
		}
	}
}
