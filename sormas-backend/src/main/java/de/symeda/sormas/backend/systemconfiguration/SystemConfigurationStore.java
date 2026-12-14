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

package de.symeda.sormas.backend.systemconfiguration;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import javax.ejb.ConcurrencyManagement;
import javax.ejb.ConcurrencyManagementType;
import javax.ejb.LocalBean;
import javax.ejb.Singleton;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.enterprise.event.Observes;
import javax.enterprise.event.TransactionPhase;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Tuple;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.symeda.sormas.backend.systemconfiguration.event.SystemConfigurationValueChangedEvent;
import de.symeda.sormas.backend.util.ModelConstants;

/**
 * Holds system configuration values by key, readable from anywhere in the backend (including during startup).
 * <p>
 * Depends only on the entity manager and is not a startup bean.
 * Nothing is read before {@link #reload()} is first called by StartupShutdownService right after the update.
 * Until then {@link #isLoaded()} is false and all values are null.
 * <p>
 * Saving a value through the facade reloads it in the same transaction.
 * The values are reloaded again once the transaction completes, undoing the change if it was rolled back.
 */
@Singleton
@LocalBean
@ConcurrencyManagement(ConcurrencyManagementType.BEAN)
@TransactionAttribute(TransactionAttributeType.SUPPORTS)
public class SystemConfigurationStore {

	private static final Logger LOGGER = LoggerFactory.getLogger(SystemConfigurationStore.class);

	@PersistenceContext(unitName = ModelConstants.PERSISTENCE_UNIT_NAME)
	private EntityManager em;

	/** null until loaded; replaced as a whole and never changed */
	@SuppressWarnings("java:S3077")
	private volatile Map<String, String> valuesByKey;

	private final ReentrantLock reloadLock = new ReentrantLock();

	/**
	 * @return true once the values have been read from the database
	 */
	public boolean isLoaded() {
		return valuesByKey != null;
	}

	/**
	 * @return the value of the key, or null when the key does not exist, its value is not set or the values are not
	 *         loaded yet
	 */
	public String getValue(String key) {
		Map<String, String> values = valuesByKey;
		return values != null ? values.get(key) : null;
	}

	/**
	 * @return true when the key exists, whether or not its value is set; false while the values are not loaded yet
	 */
	public boolean exists(String key) {
		Map<String, String> values = valuesByKey;
		return values != null && values.containsKey(key);
	}

	/**
	 * Reads all values from the database. Reloads run one at a time.
	 */
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public void reload() {

		reloadLock.lock();
		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<Tuple> cq = cb.createTupleQuery();
			Root<SystemConfigurationValue> root = cq.from(SystemConfigurationValue.class);
			cq.multiselect(root.get(SystemConfigurationValue.KEY_FIELD_NAME), root.get(SystemConfigurationValue.VALUE_FIELD_NAME));
			List<Tuple> rows = em.createQuery(cq).getResultList();

			// a duplicate key keeps the value read last, as before
			Map<String, String> values = new HashMap<>();
			rows.forEach(row -> values.put(row.get(0, String.class), row.get(1, String.class)));
			valuesByKey = Collections.unmodifiableMap(values);

			LOGGER.debug("Loaded {} system configuration values", values.size());
		} finally {
			reloadLock.unlock();
		}
	}

	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public void onValueChanged(@Observes(during = TransactionPhase.AFTER_COMPLETION) SystemConfigurationValueChangedEvent event) {
		reload();
	}
}
