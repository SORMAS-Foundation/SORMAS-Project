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
import de.symeda.sormas.backend.common.ConfigFacadeEjb;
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

		// data rules
		keys.put(
			ConfigFacadeEjb.DUPLICATE_CHECKS_EXCLUDE_PERSONS_OF_ACHIVED_ENTRIES,
			"DUPLICATE_CHECKS_EXCLUDE_PERSONS_ONLY_LINKED_TO_ARCHIVED_ENTRIES");
		keys.put(ConfigFacadeEjb.DUPLICATE_CHECKS_NATIONAL_HEALTH_ID_OVERRIDES_CRITERIA, "DUPLICATE_CHECKS_NATIONAL_HEALTH_ID_OVERRIDES_CRITERIA");
		keys.put(ConfigFacadeEjb.NAME_SIMILARITY_THRESHOLD, "NAME_SIMILARITY_THRESHOLD");
		keys.put(ConfigFacadeEjb.MINIMUM_ADULT_AGE, "MINIMUM_ADULT_AGE");
		keys.put(ConfigFacadeEjb.MINIMUM_EMANCIPATED_AGE, "MINIMUM_EMANCIPATED_AGE");
		keys.put(ConfigFacadeEjb.INFRASTRUCTURE_SYNC_THRESHOLD, "INFRASTRUCTURE_SYNC_THRESHOLD");
		keys.put(ConfigFacadeEjb.DAYS_AFTER_SYSTEM_EVENT_GETS_DELETED, "DAYS_AFTER_SYSTEM_EVENT_GETS_DELETED");

		// import, export and documents
		keys.put(ConfigFacadeEjb.CSV_SEPARATOR, "CSV_SEPARATOR");
		keys.put(ConfigFacadeEjb.STEP_SIZE_FOR_CSV_EXPORT, "CSV_EXPORT_STEP_SIZE");
		keys.put(ConfigFacadeEjb.ALLOWED_FILE_EXTENSIONS, "ALLOWED_FILE_EXTENSIONS");
		keys.put(ConfigFacadeEjb.DOCUMENT_UPLOAD_SIZE_LIMIT_MB, "DOCUMENT_UPLOAD_SIZE_LIMIT_MB");
		keys.put(ConfigFacadeEjb.IMPORT_FILE_SIZE_LIMIT_MB, "IMPORT_FILE_SIZE_LIMIT_MB");
		keys.put(ConfigFacadeEjb.DOCGENERATION_NULL_REPLACEMENT, "DOCUMENT_GENERATION_NULL_REPLACEMENT");

		// map and geocoding
		keys.put(ConfigFacadeEjb.MAP_USE_COUNTRY_CENTER, "MAP_USE_COUNTRY_CENTER");
		keys.put(ConfigFacadeEjb.MAP_TILES_URL, "MAP_TILES_URL");
		keys.put(ConfigFacadeEjb.MAP_TILES_ATTRIBUTION, "MAP_TILES_ATTRIBUTION");
		keys.put(ConfigFacadeEjb.MAP_ZOOM, "MAP_ZOOM");
		keys.put(ConfigFacadeEjb.COUNTRY_CENTER_LAT, "COUNTRY_CENTER_LATITUDE");
		keys.put(ConfigFacadeEjb.COUNTRY_CENTER_LON, "COUNTRY_CENTER_LONGITUDE");
		keys.put(ConfigFacadeEjb.DASHBOARD_MAP_MARKER_LIMIT, "DASHBOARD_MAP_MARKER_LIMIT");
		keys.put(ConfigFacadeEjb.GEOCODING_SERVICE_URL_TEMPLATE, "GEOCODING_SERVICE_URL_TEMPLATE");
		keys.put(ConfigFacadeEjb.GEOCODING_SERVICE_USER_AGENT, "GEOCODING_SERVICE_USER_AGENT");
		keys.put(ConfigFacadeEjb.GEOCODING_LONGITUDE_JSON_PATH, "GEOCODING_LONGITUDE_JSON_PATH");
		keys.put(ConfigFacadeEjb.GEOCODING_LATITUDE_JSON_PATH, "GEOCODING_LATITUDE_JSON_PATH");
		keys.put(ConfigFacadeEjb.GEOCODING_EPSG4326_WKT, "GEOCODING_EPSG4326_WKT");

		// external interfaces; their credentials stay in sormas.properties
		keys.put(ConfigFacadeEjb.INTERFACE_SYMPTOM_JOURNAL_URL, "SYMPTOM_JOURNAL_URL");
		keys.put(ConfigFacadeEjb.INTERFACE_SYMPTOM_JOURNAL_AUTH_URL, "SYMPTOM_JOURNAL_AUTH_URL");
		keys.put(ConfigFacadeEjb.INTERFACE_PATIENT_DIARY_URL, "PATIENT_DIARY_URL");
		keys.put(ConfigFacadeEjb.INTERFACE_PATIENT_DIARY_PROBANDS_URL, "PATIENT_DIARY_PROBANDS_URL");
		keys.put(ConfigFacadeEjb.INTERFACE_PATIENT_DIARY_AUTH_URL, "PATIENT_DIARY_AUTH_URL");
		keys.put(ConfigFacadeEjb.INTERFACE_PATIENT_DIARY_FRONTEND_AUTH_URL, "PATIENT_DIARY_FRONTEND_AUTH_URL");
		keys.put(ConfigFacadeEjb.EXTERNAL_SURVEILLANCE_TOOL_GATEWAY_URL, "SURVNET_URL");
		keys.put(ConfigFacadeEjb.EXTERNAL_SURVEILLANCE_TOOL_VERSION_ENDPOINT, "SURVNET_VERSION_ENDPOINT");
		keys.put(ConfigFacadeEjb.SORMAS_STATS_URL, "SORMAS_STATS_URL");
		keys.put(ConfigFacadeEjb.INTERFACE_PATIENT_DIARY_ACCEPT_PHONE_CONTACT, "PATIENT_DIARY_ACCEPT_PHONE_CONTACT");
		keys.put(ConfigFacadeEjb.CENTRAL_LOCATION_SYNC, "CENTRAL_LOCATION_SYNC");

		// general; country.name and country.locale stay in sormas.properties, as they select the server's country
		keys.put(ConfigFacadeEjb.COUNTRY_EPID_PREFIX, "COUNTRY_EPID_PREFIX");
		keys.put(ConfigFacadeEjb.CUSTOM_BRANDING, "CUSTOM_BRANDING");
		keys.put(ConfigFacadeEjb.CUSTOM_BRANDING_NAME, "CUSTOM_BRANDING_NAME");
		keys.put(ConfigFacadeEjb.CUSTOM_BRANDING_USE_LOGIN_SIDEBAR, "CUSTOM_BRANDING_USE_LOGIN_SIDEBAR");

		// the SMS credentials were already in system configuration, while ConfigFacadeEjb.isSmsServiceSetUp still read them
		// from sormas.properties
		keys.put(ConfigFacadeEjb.SMS_AUTH_KEY, "SMS_AUTH_KEY");
		keys.put(ConfigFacadeEjb.SMS_AUTH_SECRET, "SMS_AUTH_SECRET");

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
	 * @return all moved properties, each mapped to the system configuration key that took it over
	 */
	public static Map<String, String> getConfigKeysByProperty() {
		return CONFIG_KEYS_BY_PROPERTY;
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
