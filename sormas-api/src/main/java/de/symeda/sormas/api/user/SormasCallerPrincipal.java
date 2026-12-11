/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 SORMAS Foundation gGmbH
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package de.symeda.sormas.api.user;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;

import javax.security.enterprise.CallerPrincipal;

import de.symeda.sormas.api.audit.AuditedClass;

/**
 * Authenticated caller and the database ID of the user.
 * The backend uses this ID to resolve the current user without a name lookup.
 * <p>
 * The ID is resolved at login and remains stable, even if the user is renamed.
 * It only identifies the user.
 * Rights and jurisdiction are always read from the user, in order for changes to take effect immediately.
 */
@AuditedClass
public class SormasCallerPrincipal extends CallerPrincipal implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long userId;

	public SormasCallerPrincipal(String userName, Long userId) {
		super(userName);
		this.userId = userId;
	}

	public Long getUserId() {
		return userId;
	}

	// CallerPrincipal is not serializable and has no no-argument constructor.
	// Invoked by Java ObjectOutputStream
	private Object writeReplace() {
		return new SerializationProxy(getName(), userId);
	}

	private void readObject(ObjectInputStream stream) throws InvalidObjectException {
		throw new InvalidObjectException("Serialization proxy required");
	}

	private static final class SerializationProxy implements Serializable {

		private static final long serialVersionUID = 1L;

		private final String userName;
		private final Long userId;

		private SerializationProxy(String userName, Long userId) {
			this.userName = userName;
			this.userId = userId;
		}

		private Object readResolve() {
			return new SormasCallerPrincipal(userName, userId);
		}
	}
}
