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
import java.util.LinkedHashMap;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.symeda.sormas.api.news.eios.EiosConfiguration;
import de.symeda.sormas.backend.common.ConfigFacadeEjb.ConfigFacadeEjbLocal;

/**
 * Maps sormas.properties keys that were moved to system configuration to the system configuration keys that replaced
 * them.
 * <p>
 * Precedence: system configuration wins. ConfigFacadeEjb reads a moved property from system configuration and falls
 * back to sormas.properties only while the system configuration value is blank or not yet loaded.
 * At startup, any value still present in sormas.properties is copied once into the blank system configuration value.
 * <p>
 * To move a property: add its system configuration value to sormas_schema.sql and add the mapping here. Do not move
 * properties that are read before the database update or that are cached in static fields — keep those in
 * sormas.properties.
 */
@Stateless
@LocalBean
public class LegacyPropertyMigration {

	private static final Map<String, String> CONFIG_KEYS_BY_PROPERTY;
	static {
		Map<String, String> keys = new LinkedHashMap<>();
		keys.put("eios.url", EiosConfiguration.URL);
		keys.put("eios.odi.url", EiosConfiguration.OIDC_URL);
		keys.put("eios.clientId", EiosConfiguration.CLIENT_ID);
		keys.put("eios.clientSecret", EiosConfiguration.CLIENT_SECRET);
		keys.put("eios.scope", EiosConfiguration.SCOPE);
		keys.put("eios.boardIds", EiosConfiguration.BOARD_IDS);
		CONFIG_KEYS_BY_PROPERTY = Collections.unmodifiableMap(keys);
	}

	private final Logger logger = LoggerFactory.getLogger(getClass());

	@EJB
	private ConfigFacadeEjbLocal configFacade;
	@EJB
	private SystemConfigurationValueService systemConfigurationValueService;

	/**
	 * @return the system configuration key that took over the property, or null when the property is still only read
	 *         from sormas.properties
	 */
	public static String getConfigKey(String property) {
		return CONFIG_KEYS_BY_PROPERTY.get(property);
	}

	/**
	 * Copies moved properties that are still set in sormas.properties into their blank system configuration values.
	 * <p>
	 * Called once at startup, immediately after the database update.
	 * Uses the service for reads and writes because the system configuration values are not loaded yet at this point.
	 */
	public void copyLegacyProperties() {

		CONFIG_KEYS_BY_PROPERTY.forEach((property, key) -> {
			String legacyValue = StringUtils.trimToNull(configFacade.getRawProperty(property));
			if (legacyValue == null) {
				return;
			}

			SystemConfigurationValue value = getEntity(key);
			if (value == null) {
				logger.warn("The property {} is set in sormas.properties, but the system configuration value {} does not exist", property, key);
			} else if (StringUtils.isBlank(value.getValue())) {
				value.setValue(legacyValue);
				systemConfigurationValueService.ensurePersisted(value);
				logger.info(
					"Copied the property {} from sormas.properties to the system configuration value {}; remove it from sormas.properties",
					property,
					key);
			} else {
				logger.warn(
					"The property {} in sormas.properties is ignored, the system configuration value {} is used; remove it from sormas.properties",
					property,
					key);
			}
		});
	}

	private SystemConfigurationValue getEntity(String key) {
		return systemConfigurationValueService.getByPredicate((cb, root, cq) -> cb.equal(root.get(SystemConfigurationValue.KEY_FIELD_NAME), key))
			.stream()
			.findFirst()
			.orElse(null);
	}
}
