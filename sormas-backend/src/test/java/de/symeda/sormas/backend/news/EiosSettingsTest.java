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
		EiosTestSettings.set(this, EiosConfiguration.WHO_TENANT_ID, " tenant-id ");
		EiosTestSettings.set(this, EiosConfiguration.CONSUMER_CLIENT_ID, "client");
		EiosTestSettings.set(this, EiosConfiguration.CONSUMER_SECRET, "secret");
		EiosTestSettings.set(this, EiosConfiguration.CLIENT_ID_SCOPE, "scope/.default");

		EiosConfig config = getEiosSettings().getConfig();

		Assertions.assertEquals("https://eios.example/api", config.getEiosUrl());
		// the token URL is built from the tenant
		Assertions.assertEquals("https://login.microsoftonline.com/tenant-id/oauth2/v2.0/token", config.getOidUrl());
		Assertions.assertEquals("client", config.getOidcClientId());
		Assertions.assertEquals("secret", config.getOidcClientSecret());
		Assertions.assertEquals("scope/.default", config.getOidScope());
	}

	@Test
	void getConfigIsEmptyWhenNothingIsSet() {
		// the facade caches values across tests
		getSystemConfigurationValueFacade().loadData();

		EiosConfig config = getEiosSettings().getConfig();

		Assertions.assertEquals("", config.getEiosUrl());
		Assertions.assertEquals("", config.getOidUrl());
		Assertions.assertEquals("", getEiosSettings().getBoardIds());
	}

	@Test
	void tenantFromTokenUrl() {
		Assertions.assertEquals(
			"f610c0b7-bd24-4b39-810b-3dc280afb590",
			EiosSettings.tenantFromTokenUrl("https://login.microsoftonline.com/f610c0b7-bd24-4b39-810b-3dc280afb590/oauth2/v2.0/token"));
		Assertions.assertNull(EiosSettings.tenantFromTokenUrl("https://login.example/token"));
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
		EiosTestSettings.set(this, EiosConfiguration.WHO_TENANT_ID, "");
		EiosTestSettings.set(this, EiosConfiguration.CONSUMER_CLIENT_ID, "kept");
		EiosTestSettings.set(this, EiosConfiguration.BOARD_IDS, "");
		MockProducer.mockProperty("eios.url", "https://legacy.example/api");
		MockProducer.mockProperty("eios.odi.url", "https://login.microsoftonline.com/legacy-tenant/oauth2/v2.0/token");
		MockProducer.mockProperty("eios.clientId", "legacy-client");
		MockProducer.mockProperty("eios.boardIds", "7,8");

		getEiosSettings().initializeAtStartup();
		getSystemConfigurationValueFacade().loadData();

		Assertions.assertEquals("https://legacy.example/api", getEiosSettings().getConfig().getEiosUrl());
		// the tenant is read from the old token URL
		Assertions.assertEquals(
			"https://login.microsoftonline.com/legacy-tenant/oauth2/v2.0/token",
			getEiosSettings().getConfig().getOidUrl());
		// a value already set in system configuration wins over sormas.properties
		Assertions.assertEquals("kept", getEiosSettings().getConfig().getOidcClientId());
		Assertions.assertEquals("7,8", getEiosSettings().getBoardIds());
		// the copied board ids are synced right away
		Assertions.assertEquals(2, getEiosBoardConfigService().getEnabledBoards().size());
	}
}
