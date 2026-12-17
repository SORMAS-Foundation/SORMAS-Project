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

package de.symeda.sormas.backend.news;

import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.enterprise.event.Observes;
import javax.enterprise.event.TransactionPhase;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.symeda.sormas.api.news.eios.EiosConfig;
import de.symeda.sormas.api.news.eios.EiosConfiguration;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueFacade;
import de.symeda.sormas.backend.common.ConfigFacadeEjb.ConfigFacadeEjbLocal;
import de.symeda.sormas.backend.systemconfiguration.SystemConfigurationValue;
import de.symeda.sormas.backend.systemconfiguration.SystemConfigurationValueService;
import de.symeda.sormas.backend.systemconfiguration.event.SystemConfigurationValueChangedEvent;

/**
 * The EIOS settings, from System Configuration (category {@link EiosConfiguration#CATEGORY_NAME}). They are read each
 * time they are used, so a change applies at the next fetch without a restart; a change of the board ids enables and
 * disables boards as soon as it is saved.
 */
@Stateless
@LocalBean
public class EiosSettings {

	/**
	 * Token URL of WHO's Azure AD, with the tenant id as parameter. Not final so that tests can point it to a mock server.
	 */
	static String tokenUrlTemplate = "https://login.microsoftonline.com/%s/oauth2/v2.0/token";

	/** Reads the tenant id from a token URL as set in the retired property eios.odi.url. */
	private static final Pattern TENANT_IN_TOKEN_URL = Pattern.compile("^https://login\\.microsoftonline\\.com/([^/]+)/oauth2/v2\\.0/token/?$");

	/**
	 * The sormas.properties keys these settings replaced, each with the system configuration key that took it over and
	 * how its value is converted. A value still set there is copied once at startup into the empty system configuration
	 * value.
	 */
	private static final List<LegacyProperty> LEGACY_PROPERTIES = List.of(
		new LegacyProperty("eios.url", EiosConfiguration.URL, Function.identity()),
		new LegacyProperty("eios.odi.url", EiosConfiguration.WHO_TENANT_ID, EiosSettings::tenantFromTokenUrl),
		new LegacyProperty("eios.clientId", EiosConfiguration.CONSUMER_CLIENT_ID, Function.identity()),
		new LegacyProperty("eios.clientSecret", EiosConfiguration.CONSUMER_SECRET, Function.identity()),
		new LegacyProperty("eios.scope", EiosConfiguration.CLIENT_ID_SCOPE, Function.identity()),
		new LegacyProperty("eios.boardIds", EiosConfiguration.BOARD_IDS, Function.identity()));

	private final Logger logger = LoggerFactory.getLogger(getClass());

	@EJB
	private SystemConfigurationValueFacade systemConfigurationValueFacade;
	@EJB
	private SystemConfigurationValueService systemConfigurationValueService;
	@EJB
	private ConfigFacadeEjbLocal configFacade;
	@EJB
	private EiosBoardConfigService boardConfigService;

	public EiosConfig getConfig() {

		EiosConfig config = new EiosConfig();
		config.setEiosUrl(getValue(EiosConfiguration.URL));
		String tenantId = getValue(EiosConfiguration.WHO_TENANT_ID);
		config.setOidUrl(tenantId.isEmpty() ? "" : String.format(tokenUrlTemplate, tenantId));
		config.setOidcClientId(getValue(EiosConfiguration.CONSUMER_CLIENT_ID));
		config.setOidcClientSecret(getValue(EiosConfiguration.CONSUMER_SECRET));
		config.setOidScope(getValue(EiosConfiguration.CLIENT_ID_SCOPE));
		return config;
	}

	/**
	 * @return the comma-separated board ids, or an empty string when none are set
	 */
	public String getBoardIds() {
		return getValue(EiosConfiguration.BOARD_IDS);
	}

	/**
	 * Called once at startup: copies the EIOS values still set in sormas.properties into the empty system configuration
	 * values, then enables and disables boards to match the board ids. Reads through the service, as the system
	 * configuration facade is only started after startup.
	 */
	public void initializeAtStartup() {

		copyLegacyProperties();

		SystemConfigurationValue boardIds = getEntity(EiosConfiguration.BOARD_IDS);
		boardConfigService.syncBoards(boardIds != null ? boardIds.getValue() : null);
	}

	/**
	 * Enables and disables boards as soon as the board ids are saved. Boards are synced whether or not the news feature
	 * is enabled: the fetch job checks the feature, so the boards are ready when it is enabled.
	 */
	public void onSystemConfigurationValueChanged(
		@Observes(during = TransactionPhase.AFTER_SUCCESS) SystemConfigurationValueChangedEvent event) {

		if (EiosConfiguration.BOARD_IDS.equals(event.getKey())) {
			boardConfigService.syncBoards(getBoardIds());
		}
	}

	private void copyLegacyProperties() {

		LEGACY_PROPERTIES.forEach(legacy -> {
			String property = legacy.property;
			String key = legacy.key;
			String propertyValue = StringUtils.trimToNull(configFacade.getRawProperty(property));
			if (propertyValue == null) {
				return;
			}
			String legacyValue = legacy.convert.apply(propertyValue);
			if (legacyValue == null) {
				logger.warn(
					"The property {} in sormas.properties could not be copied to the system configuration value {}; enter the value there and remove the property",
					property,
					key);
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
		return systemConfigurationValueService
			.getByPredicate((cb, root, cq) -> cb.equal(root.get(SystemConfigurationValue.KEY_FIELD_NAME), key))
			.stream()
			.findFirst()
			.orElse(null);
	}

	private String getValue(String key) {
		return StringUtils.trimToEmpty(systemConfigurationValueFacade.getValue(key));
	}

	/**
	 * @return the tenant id in a token URL of WHO's Azure AD, e.g.
	 *         https://login.microsoftonline.com/{tenant}/oauth2/v2.0/token → {tenant}; null for any other URL
	 */
	static String tenantFromTokenUrl(String tokenUrl) {
		Matcher matcher = TENANT_IN_TOKEN_URL.matcher(tokenUrl);
		return matcher.matches() ? matcher.group(1) : null;
	}

	private static final class LegacyProperty {

		private final String property;
		private final String key;
		/** Converts the property value to the system configuration value; null when it cannot be converted. */
		private final Function<String, String> convert;

		private LegacyProperty(String property, String key, Function<String, String> convert) {
			this.property = property;
			this.key = key;
			this.convert = convert;
		}
	}
}
