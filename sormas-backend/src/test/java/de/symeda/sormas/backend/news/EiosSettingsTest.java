package de.symeda.sormas.backend.news;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.news.eios.EiosConfig;
import de.symeda.sormas.api.news.eios.EiosConfiguration;
import de.symeda.sormas.backend.AbstractBeanTest;
import de.symeda.sormas.backend.MockProducer;
import de.symeda.sormas.backend.systemconfiguration.event.SystemConfigurationValueChangedEvent;

class EiosSettingsTest extends AbstractBeanTest {

	@Test
	void getConfigReadsSystemConfiguration() {
		EiosTestSettings.set(this, EiosConfiguration.URL, " https://eios.example/api ");
		EiosTestSettings.set(this, EiosConfiguration.OIDC_URL, "https://login.example/token");
		EiosTestSettings.set(this, EiosConfiguration.CLIENT_ID, "client");
		EiosTestSettings.set(this, EiosConfiguration.CLIENT_SECRET, "secret");
		EiosTestSettings.set(this, EiosConfiguration.SCOPE, "scope");

		EiosConfig config = getEiosSettings().getConfig();

		Assertions.assertEquals("https://eios.example/api", config.getEiosUrl());
		Assertions.assertEquals("https://login.example/token", config.getOidUrl());
		Assertions.assertEquals("client", config.getOidcClientId());
		Assertions.assertEquals("secret", config.getOidcClientSecret());
		Assertions.assertEquals("scope", config.getOidScope());
	}

	@Test
	void getConfigIsEmptyWhenNothingIsSet() {
		// the facade caches values across tests
		getSystemConfigurationValueFacade().loadData();

		EiosConfig config = getEiosSettings().getConfig();

		Assertions.assertEquals("", config.getEiosUrl());
		Assertions.assertEquals("", getEiosSettings().getBoardIds());
	}

	@Test
	void savingBoardIdsSyncsBoards() {
		// saving through the facade fires the change event, which syncs the boards
		EiosTestSettings.set(this, EiosConfiguration.BOARD_IDS, "1,2");
		Assertions.assertEquals(2, getEiosBoardConfigService().getEnabledBoards().size());

		EiosTestSettings.set(this, EiosConfiguration.BOARD_IDS, "2");
		Assertions.assertEquals(2, getEiosBoardConfigService().getAll().size());
		Assertions.assertEquals(1, getEiosBoardConfigService().getEnabledBoards().size());
	}

	@Test
	void changingAnotherValueLeavesBoardsAlone() {
		EiosTestSettings.set(this, EiosConfiguration.BOARD_IDS, "1,2");
		getEiosBoardConfigService().syncBoards("");

		getEiosSettings().onSystemConfigurationValueChanged(new SystemConfigurationValueChangedEvent(EiosConfiguration.URL));

		Assertions.assertEquals(0, getEiosBoardConfigService().getEnabledBoards().size());
	}

	@Test
	void startupCopiesLegacyPropertiesIntoEmptyValues() {
		EiosTestSettings.set(this, EiosConfiguration.URL, "");
		EiosTestSettings.set(this, EiosConfiguration.CLIENT_ID, "kept");
		EiosTestSettings.set(this, EiosConfiguration.BOARD_IDS, "");
		MockProducer.mockProperty("eios.url", "https://legacy.example/api");
		MockProducer.mockProperty("eios.clientId", "legacy-client");
		MockProducer.mockProperty("eios.boardIds", "7,8");

		// the order of StartupShutdownService
		getLegacyPropertyMigration().copyLegacyProperties();
		getSystemConfigurationStore().reload();
		getEiosSettings().initializeAtStartup();

		Assertions.assertEquals("https://legacy.example/api", getEiosSettings().getConfig().getEiosUrl());
		// a value already set in system configuration wins over sormas.properties
		Assertions.assertEquals("kept", getEiosSettings().getConfig().getOidcClientId());
		Assertions.assertEquals("7,8", getEiosSettings().getBoardIds());
		// the copied board ids are synced right away
		Assertions.assertEquals(2, getEiosBoardConfigService().getEnabledBoards().size());
	}
}
