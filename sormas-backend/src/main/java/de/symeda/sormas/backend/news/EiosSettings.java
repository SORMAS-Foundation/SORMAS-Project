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

import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.enterprise.event.Observes;
import javax.enterprise.event.TransactionPhase;

import org.apache.commons.lang3.StringUtils;

import de.symeda.sormas.api.news.eios.EiosConfig;
import de.symeda.sormas.api.news.eios.EiosConfiguration;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueFacade;
import de.symeda.sormas.backend.systemconfiguration.event.SystemConfigurationValueChangedEvent;

/**
 * The EIOS settings, from System Configuration (category {@link EiosConfiguration#CATEGORY_NAME}). They are read each
 * time they are used, so a change applies at the next fetch without a restart; a change of the board ids enables and
 * disables boards as soon as it is saved.
 */
@Stateless
@LocalBean
public class EiosSettings {

	@EJB
	private SystemConfigurationValueFacade systemConfigurationValueFacade;
	@EJB
	private EiosBoardConfigService boardConfigService;

	public EiosConfig getConfig() {

		EiosConfig config = new EiosConfig();
		config.setEiosUrl(getValue(EiosConfiguration.URL));
		config.setOidUrl(getValue(EiosConfiguration.OIDC_URL));
		config.setOidcClientId(getValue(EiosConfiguration.CLIENT_ID));
		config.setOidcClientSecret(getValue(EiosConfiguration.CLIENT_SECRET));
		config.setOidScope(getValue(EiosConfiguration.SCOPE));
		return config;
	}

	/**
	 * @return the comma-separated board ids, or an empty string when none are set
	 */
	public String getBoardIds() {
		return getValue(EiosConfiguration.BOARD_IDS);
	}

	/**
	 * Called once at startup, after the EIOS values still set in sormas.properties were copied to system configuration
	 * (see LegacyPropertyMigration): enables and disables boards to match the board ids.
	 */
	public void initializeAtStartup() {
		boardConfigService.syncBoards(getBoardIds());
	}

	/**
	 * Enables and disables boards as soon as the board ids are saved. Boards are synced whether or not the news feature
	 * is enabled: the fetch job checks the feature, so the boards are ready when it is enabled.
	 */
	public void onSystemConfigurationValueChanged(@Observes(during = TransactionPhase.AFTER_SUCCESS) SystemConfigurationValueChangedEvent event) {

		if (EiosConfiguration.BOARD_IDS.equals(event.getKey())) {
			boardConfigService.syncBoards(getBoardIds());
		}
	}

	private String getValue(String key) {
		return StringUtils.trimToEmpty(systemConfigurationValueFacade.getValue(key));
	}
}
