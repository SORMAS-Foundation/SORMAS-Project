/*******************************************************************************
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *******************************************************************************/
package de.symeda.sormas.backend.common;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.isEmptyString;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import de.symeda.sormas.api.CaseClassificationCalculationMode;
import de.symeda.sormas.api.ConfigFacade;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.news.eios.EiosConfiguration;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationCategoryDto;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationCategoryReferenceDto;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueDto;
import de.symeda.sormas.api.utils.InfoProvider;
import de.symeda.sormas.backend.AbstractBeanTest;
import de.symeda.sormas.backend.MockProducer;

public class ConfigFacadeEjbTest extends AbstractBeanTest {

	@Test
	public void testValidateExternalUrls() {
		final ConfigFacade configFacade = getConfigFacade();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.INTERFACE_SYMPTOM_JOURNAL_URL, "https://www.example.com");
		configFacade.validateConfigUrls();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.INTERFACE_SYMPTOM_JOURNAL_URL, "https://www.example.com");
		configFacade.validateConfigUrls();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.INTERFACE_SYMPTOM_JOURNAL_URL, "https://my-docker-service:12345/route/path");
		configFacade.validateConfigUrls();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.SORMAS_STATS_URL, "http://my-stats-service.org:12345/route/path");
		assertThrows(IllegalArgumentException.class, configFacade::validateConfigUrls);
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.SORMAS_STATS_URL, "https://my-stats-service.org:12345/route/path");
		configFacade.validateConfigUrls();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.INTERFACE_SYMPTOM_JOURNAL_URL, "htps://www.google.com#");
		assertThrows(IllegalArgumentException.class, configFacade::validateConfigUrls);
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.INTERFACE_SYMPTOM_JOURNAL_URL, "https://www.google.com");
		configFacade.validateConfigUrls();

		String mapTilesUrlWithPlaceholders;
		mapTilesUrlWithPlaceholders = "http://www.example.com";
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.MAP_TILES_URL, mapTilesUrlWithPlaceholders);
		assertThrows(IllegalArgumentException.class, configFacade::validateConfigUrls);

		mapTilesUrlWithPlaceholders = "https://www.example.com";
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.MAP_TILES_URL, mapTilesUrlWithPlaceholders);
		configFacade.validateConfigUrls();

		mapTilesUrlWithPlaceholders = "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png";
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.MAP_TILES_URL, mapTilesUrlWithPlaceholders);
		configFacade.validateConfigUrls();

		String geocodingUrlWithPlaceholders;
		geocodingUrlWithPlaceholders = "http://www.example.com";
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.GEOCODING_SERVICE_URL_TEMPLATE, geocodingUrlWithPlaceholders);
		assertThrows(IllegalArgumentException.class, configFacade::validateConfigUrls);

		geocodingUrlWithPlaceholders = "https://www.example.com";
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.GEOCODING_SERVICE_URL_TEMPLATE, geocodingUrlWithPlaceholders);
		configFacade.validateConfigUrls();

		geocodingUrlWithPlaceholders = String.format(
			"https://sg.geodatenzentrum.de/gdz_geokodierung_bund__%s/geosearch.json?query=${street}+${houseNumber},${postalCode}+${city}&filter=typ:haus&count1",
			UUID.randomUUID().toString());
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.GEOCODING_SERVICE_URL_TEMPLATE, geocodingUrlWithPlaceholders);
		configFacade.validateConfigUrls();

		geocodingUrlWithPlaceholders =
			"https://api-adresse.data.gouv.fr/search?q=${houseNumber}+${street},${postalCode}+${city}&type=housenumber&limit=1";
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.GEOCODING_SERVICE_URL_TEMPLATE, geocodingUrlWithPlaceholders);
		configFacade.validateConfigUrls();
	}

	@Test
	public void testValidateAppUrls() {

		Mockito.when(InfoProvider.get().getVersion()).thenReturn("0.7.0");
		Mockito.when(InfoProvider.get().getMinimumRequiredVersion()).thenReturn("0.5.0");
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_URL, "https://www.sormas.org/downloads/sormas-0.7.0-release.apk");
		getConfigFacade().validateAppUrls();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_URL, "https://www.sormas.org/downloads-0.4.0-test/sormas-0.7.0-release.apk");
		getConfigFacade().validateAppUrls();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_URL, "https://www.sormas.org/downloads/sormas-release.apk");
		try {
			getConfigFacade().validateAppUrls();
			fail();
		} catch (IllegalArgumentException e) {
		}

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_URL, "https://www.sormas.org/downloads/sormas-0.4.0-release.apk");
		try {
			getConfigFacade().validateAppUrls();
			fail();
		} catch (IllegalArgumentException e) {
		}

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_URL, "https://www.sormas.org/downloads/sormas-0.8.0-release.apk");
		try {
			getConfigFacade().validateAppUrls();
			fail();
		} catch (IllegalArgumentException e) {
		}

		Mockito.when(InfoProvider.get().getVersion()).thenReturn("1.0.0");
		getConfigFacade().validateAppUrls();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_LEGACY_URL, "https://www.sormas.org/downloads/sormas-0.8.0-release.apk");
		try {
			getConfigFacade().validateAppUrls();
			fail();
		} catch (IllegalArgumentException e) {
		}

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_LEGACY_URL, "https://www.sormas.org/downloads/sormas-0.7.0-release.apk");
		getConfigFacade().validateAppUrls();

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_URL, "https://www.sormas.org/downloads/sormas-1.0.0-release.apk");
		getConfigFacade().validateAppUrls();

		// below minimum
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.APP_LEGACY_URL, "https://www.sormas.org/downloads/sormas-0.4.0-release.apk");
		try {
			getConfigFacade().validateAppUrls();
			fail();
		} catch (IllegalArgumentException e) {
		}

	}

	@Test
	public void testNormalizeLocaleString() {

		assertThat(ConfigFacadeEjb.normalizeLocaleString("  "), isEmptyString());
		assertThat(ConfigFacadeEjb.normalizeLocaleString("en"), is("en"));
		assertThat(ConfigFacadeEjb.normalizeLocaleString("En"), is("en"));
		assertThat(ConfigFacadeEjb.normalizeLocaleString("en-CA"), is("en-CA"));
		assertThat(ConfigFacadeEjb.normalizeLocaleString("en-cA"), is("en-CA"));
	}

	@Test
	/*
	 * If you need to change this test to make it pass, you probably changed the behaviour of the ExternalVisitsResource.
	 * Please note that other system used alongside with SORMAS are depending on this, so that their developers must be notified of any
	 * relevant API changes some time before they go into any test and productive system. Please inform the SORMAS core development team at
	 * https://github.com/sormas-foundation/SORMAS-Project/discussions/categories/development-support!
	 */
	public void testPatientDiaryConfigTokenLifetime() {
		// property not specified
		assertThat(getConfigFacade().getPatientDiaryConfig().getTokenLifetime(), equalTo(Duration.ofSeconds(21600L)));

		// property specifies empty value
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.INTERFACE_PATIENT_DIARY_TOKEN_LIFETIME, "");
		assertThat(getConfigFacade().getPatientDiaryConfig().getTokenLifetime(), equalTo(Duration.ofSeconds(21600L)));

		// property specifies zero
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.INTERFACE_PATIENT_DIARY_TOKEN_LIFETIME, "0");
		assertThat(getConfigFacade().getPatientDiaryConfig().getTokenLifetime(), equalTo(Duration.ofSeconds(0L)));

		// property specifies value > 0
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.INTERFACE_PATIENT_DIARY_TOKEN_LIFETIME, "666");
		assertThat(getConfigFacade().getPatientDiaryConfig().getTokenLifetime(), equalTo(Duration.ofSeconds(666L)));
	}

	@Test
	public void testHasAnyCaseClassificationCalculationEnabled() {
		assertThat(getConfigFacade().isAnyCaseClassificationCalculationEnabled(), is(true));

		MockProducer.getProperties()
			.setProperty(ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_ALL, CaseClassificationCalculationMode.DISABLED.name());
		assertThat(getConfigFacade().isAnyCaseClassificationCalculationEnabled(), is(false));

		MockProducer.getProperties()
			.setProperty(
				ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_PREFIX + Disease.CORONAVIRUS,
				CaseClassificationCalculationMode.MANUAL.name());
		assertThat(getConfigFacade().isAnyCaseClassificationCalculationEnabled(), is(true));

		MockProducer.getProperties()
			.setProperty(
				ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_PREFIX + Disease.CORONAVIRUS,
				CaseClassificationCalculationMode.AUTOMATIC.name());
		assertThat(getConfigFacade().isAnyCaseClassificationCalculationEnabled(), is(true));

		MockProducer.getProperties()
			.setProperty(
				ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_PREFIX + Disease.CORONAVIRUS,
				CaseClassificationCalculationMode.MANUAL_AND_AUTOMATIC.name());
		assertThat(getConfigFacade().isAnyCaseClassificationCalculationEnabled(), is(true));

		MockProducer.getProperties()
			.setProperty(
				ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_PREFIX + Disease.CORONAVIRUS,
				CaseClassificationCalculationMode.DISABLED.name());
		assertThat(getConfigFacade().isAnyCaseClassificationCalculationEnabled(), is(false));

		MockProducer.getProperties()
			.setProperty(
				ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_PREFIX + Disease.CHOLERA,
				CaseClassificationCalculationMode.AUTOMATIC.name());
		assertThat(getConfigFacade().isAnyCaseClassificationCalculationEnabled(), is(true));

		MockProducer.getProperties().remove(ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_ALL);
		MockProducer.getProperties().remove(ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_PREFIX + Disease.CHOLERA);
		MockProducer.getProperties()
			.setProperty(
				ConfigFacadeEjb.CASE_CLASSIFICATION_CALCULATION_PREFIX + Disease.CORONAVIRUS,
				CaseClassificationCalculationMode.DISABLED.name());
		assertThat(getConfigFacade().isAnyCaseClassificationCalculationEnabled(), is(true));
	}

	@Test
	public void testPropertyMovedToSystemConfigurationIsReadFromItFirst() {

		// eios.url is mapped to EiosConfiguration.URL in LegacyPropertyMigration
		String property = "eios.url";
		ConfigFacadeEjb configFacade = getBean(ConfigFacadeEjb.ConfigFacadeEjbLocal.class);
		MockProducer.getProperties().setProperty(property, "https://file.example");

		// no system configuration value: sormas.properties
		assertThat(configFacade.getProperty(property, null), is("https://file.example"));

		SystemConfigurationValueDto value = createEmptySystemConfigurationValue(EiosConfiguration.URL);

		// blank system configuration value: sormas.properties
		assertThat(configFacade.getProperty(property, null), is("https://file.example"));

		value.setValue("https://db.example");
		getSystemConfigurationValueFacade().save(value);

		// the database wins
		assertThat(configFacade.getProperty(property, null), is("https://db.example"));

		// a property not moved is only read from sormas.properties, even when a system configuration key has its name
		MockProducer.getProperties().setProperty(EiosConfiguration.URL, "https://not-moved.example");
		assertThat(configFacade.getProperty(EiosConfiguration.URL, null), is("https://not-moved.example"));
	}

	@Test
	public void testMovedPropertyIsCopiedAtStartupAndThenReadFromSystemConfiguration() {

		ConfigFacadeEjb configFacade = getBean(ConfigFacadeEjb.ConfigFacadeEjbLocal.class);
		// MockProducer sets the CSV separator to a semicolon
		SystemConfigurationValueDto value = createEmptySystemConfigurationValue("CSV_SEPARATOR");

		// the order of StartupShutdownService
		getLegacyPropertyMigration().copyLegacyProperties();
		getSystemConfigurationStore().reload();

		assertThat(getSystemConfigurationValueFacade().getValue("CSV_SEPARATOR"), is(";"));
		assertThat(configFacade.getCsvSeparator(), is(';'));

		// an admin changes it; sormas.properties is no longer read
		value = getSystemConfigurationValueFacade().getByUuid(value.getUuid());
		value.setValue("|");
		getSystemConfigurationValueFacade().save(value);
		assertThat(configFacade.getCsvSeparator(), is('|'));

		// a later startup keeps the value set in system configuration
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.CSV_SEPARATOR, ",");
		getLegacyPropertyMigration().copyLegacyProperties();
		getSystemConfigurationStore().reload();
		assertThat(configFacade.getCsvSeparator(), is('|'));
	}

	@Test
	public void testWhitespaceCsvSeparatorStaysInSormasProperties() {

		ConfigFacadeEjb configFacade = getBean(ConfigFacadeEjb.ConfigFacadeEjbLocal.class);
		createEmptySystemConfigurationValue("CSV_SEPARATOR");
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.CSV_SEPARATOR, "\t");

		getLegacyPropertyMigration().copyLegacyProperties();
		getSystemConfigurationStore().reload();

		// a blank value cannot be told apart from an empty one, so it is not copied and the file keeps being read
		assertThat(getSystemConfigurationValueFacade().getValue("CSV_SEPARATOR"), is(""));
		assertThat(configFacade.getCsvSeparator(), is('\t'));
	}

	@Test
	public void testSmsServiceIsSetUpWithTheCredentialsInSystemConfiguration() {

		ConfigFacadeEjb configFacade = getBean(ConfigFacadeEjb.ConfigFacadeEjbLocal.class);
		assertThat(configFacade.isSmsServiceSetUp(), is(false));

		// SmsService sends with these values, so they alone have to be enough
		SystemConfigurationValueDto key = createEmptySystemConfigurationValue("SMS_AUTH_KEY");
		key.setValue("key");
		getSystemConfigurationValueFacade().save(key);
		SystemConfigurationValueDto secret = createEmptySystemConfigurationValue("SMS_AUTH_SECRET");
		secret.setValue("secret");
		getSystemConfigurationValueFacade().save(secret);

		assertThat(configFacade.isSmsServiceSetUp(), is(true));
	}

	private SystemConfigurationValueDto createEmptySystemConfigurationValue(String key) {

		SystemConfigurationCategoryReferenceDto category = getSystemConfigurationCategoryFacade().getCategoryReferenceDtoByName("CONFIG_FACADE_TEST");
		if (category == null) {
			SystemConfigurationCategoryDto newCategory = SystemConfigurationCategoryDto.build();
			newCategory.setName("CONFIG_FACADE_TEST");
			newCategory.setCaption("Config facade test");
			category = getSystemConfigurationCategoryFacade().getReferenceByUuid(getSystemConfigurationCategoryFacade().save(newCategory).getUuid());
		}

		SystemConfigurationValueDto value = SystemConfigurationValueDto.build();
		value.setKey(key);
		value.setCategory(category);
		value.setOptional(true);
		value.setEncrypt(false);
		value.setValue("");
		return getSystemConfigurationValueFacade().save(value);
	}
}
