/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.enterprise.inject.spi.CDI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.systemconfiguration.CronJobFacade;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueCriteria;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueDto;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueIndexDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.ValidationRuntimeException;
import de.symeda.sormas.backend.AbstractBeanTest;
import de.symeda.sormas.backend.MockProducer;
import de.symeda.sormas.backend.common.cron.CronJob;
import de.symeda.sormas.backend.common.cron.CronScheduler;
import de.symeda.sormas.backend.systemconfiguration.event.SystemConfigurationValueChangedEvent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SystemConfigurationValueFacadeEJbTest extends AbstractBeanTest {

    @BeforeEach
    void setUp() {
        createSystemConfigurationDefaultCategory();
    }

    @Test
    void cronTimersAreNotRegisteredAutomaticallyInBeanTests() {
        getBean(CronScheduler.class).getNextFireTimes();
        CDI.current().getBeanManager().getEvent().fire(new SystemConfigurationValueChangedEvent(CronJob.ARCHIVE_CASES.getConfigKey()));

        verify(MockProducer.getTimerService(), never()).createCalendarTimer(any(), any());
    }

    @Test
    void cronConfigurationValuesAreHiddenFromTheGeneralListButRemainDirectlyAccessible() {

        final SystemConfigurationValue generalValue = createSystemConfigurationValue("GENERAL_TEST_KEY");

        final SystemConfigurationCategory cronCategory = new SystemConfigurationCategory();
        cronCategory.setUuid(DataHelper.createUuid());
        cronCategory.setName(CronJobFacade.CRON_CONFIGURATION_CATEGORY);
        getSystemConfigurationCategoryService().ensurePersisted(cronCategory);

        final SystemConfigurationValue cronValue = new SystemConfigurationValue();
        cronValue.setUuid(DataHelper.createUuid());
        cronValue.setKey("CRON.ARCHIVE_CASES");
        cronValue.setValue("0 15 1 * * *");
        cronValue.setCategory(cronCategory);
        cronValue.setEncrypt(false);
        getSystemConfigurationValueService().ensurePersisted(cronValue);

        final SystemConfigurationValueCriteria criteria = new SystemConfigurationValueCriteria();
        final List<String> listedKeys = getSystemConfigurationValueFacade().getIndexList(criteria, 0, 100, Collections.emptyList())
            .stream()
            .map(SystemConfigurationValueIndexDto::getKey)
            .collect(Collectors.toList());

        assertThat(listedKeys, hasItem(generalValue.getKey()));
        assertThat(listedKeys, not(hasItem(cronValue.getKey())));
        assertThat(getSystemConfigurationValueFacade().count(criteria), is((long) listedKeys.size()));

        final List<String> directlyAccessibleKeys = getSystemConfigurationValueFacade()
            .getByUuids(getSystemConfigurationValueFacade().getAllUuids())
            .stream()
            .map(SystemConfigurationValueDto::getKey)
            .collect(Collectors.toList());
        assertThat(directlyAccessibleKeys, hasItem(cronValue.getKey()));
    }

    /**
     * Test the retrieval of a system configuration value by its UUID.
     */
    @Test
    void testGetSystemConfigurationValue() {

        final SystemConfigurationValue configValue = createSystemConfigurationValue("TEST_KEY");
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        assertThat(configValueDto.getValue(), is(configValue.getValue()));
        assertThat(configValueDto.getCategory().getUuid(), is(configValue.getCategory().getUuid()));
        assertThat(configValueDto.getEncrypt(), is(configValue.getEncrypt()));
        assertThat(configValueDto.getPattern(), is(configValue.getPattern()));
        assertThat(configValueDto.getValidationMessage(), is(configValue.getValidationMessage()));
    }

    /**
     * Test the update of a system configuration value.
     */
    @Test
    void testUpdateSystemConfigurationValue() {

        final SystemConfigurationValue configValue = createSystemConfigurationValue("TEST_KEY");

        SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());
        assertThat(configValueDto.getValue(), is(configValue.getValue()));
        assertThat(configValueDto.getCategory().getUuid(), is(configValue.getCategory().getUuid()));

        configValueDto.setValue("updated-value");
        configValueDto.setEncrypt(true);
        configValueDto.setPattern("updated-pattern");
        configValueDto.setValidationMessage("updated-validation-message");

        final SystemConfigurationValueDto updatedConfigValue = getSystemConfigurationValueFacade().save(configValueDto);
        assertThat(updatedConfigValue.getValue(), is("updated-value"));
        assertThat(updatedConfigValue.getCategory().getUuid(), is(configValue.getCategory().getUuid()));
        assertThat(updatedConfigValue.getEncrypt(), is(true));
        assertThat(configValueDto.getPattern(), is("updated-pattern"));
        assertThat(updatedConfigValue.getValidationMessage(), is("updated-validation-message"));

        configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());
        assertThat(configValueDto.getValue(), is("updated-value"));
        assertThat(configValueDto.getCategory().getUuid(), is(configValue.getCategory().getUuid()));
        assertThat(configValueDto.getEncrypt(), is(true));
        assertThat(configValueDto.getPattern(), is("updated-pattern"));
        assertThat(configValueDto.getValidationMessage(), is("updated-validation-message"));
    }

    /**
     * Test the validation of a system configuration value against an IP pattern.
     */
    @Test
    void testValidateSystemConfigurationValueIpPattern() {

        final String ipPattern = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";

        final SystemConfigurationValue configValue = createSystemConfigurationValue("IP_PATTERN_KEY", "192.168.1.1", ipPattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against IP pattern
        final SystemConfigurationValueDto updatedConfigValue = getSystemConfigurationValueFacade().save(configValueDto);

        assertThat(updatedConfigValue.getKey(), is("IP_PATTERN_KEY"));
        assertThat(updatedConfigValue.getValue(), is("192.168.1.1"));
    }

    /**
     * Test the validation of a system configuration value against an IP pattern with an invalid value.
     */
    @Test
    void testValidateSystemConfigurationValueIpPatternFail() {

        final String ipPattern = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";

        final SystemConfigurationValue configValue = createSystemConfigurationValue("IP_PATTERN_KEY", "invalid-ip", ipPattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against IP pattern and expect exception
        assertThrows(ValidationRuntimeException.class, () -> {
            getSystemConfigurationValueFacade().save(configValueDto);
        });
    }

    /**
     * Test the validation of a system configuration value against a Unix directory path pattern.
     */
    @Test
    void testValidateSystemConfigurationValueUnixDirPattern() {

        final String unixDirPattern = "^(/[^/ ]*)+/$";

        final SystemConfigurationValue configValue = createSystemConfigurationValue("UNIX_DIR_PATTERN_KEY", "/home/user/", unixDirPattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against Unix directory path pattern
        final SystemConfigurationValueDto updatedConfigValue = getSystemConfigurationValueFacade().save(configValueDto);

        assertThat(updatedConfigValue.getKey(), is("UNIX_DIR_PATTERN_KEY"));
        assertThat(updatedConfigValue.getValue(), is("/home/user/"));
    }

    /**
     * Test the validation of a system configuration value against a Unix directory path pattern with an invalid value.
     */
    @Test
    void testValidateSystemConfigurationValueUnixDirPatternFail() {

        final String unixDirPattern = "^(/[^/ ]*)+/$";

        final SystemConfigurationValue configValue = createSystemConfigurationValue("UNIX_DIR_PATTERN_KEY", "invalid-path", unixDirPattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against Unix directory path pattern and expect exception
        assertThrows(ValidationRuntimeException.class, () -> {
            getSystemConfigurationValueFacade().save(configValueDto);
        });
    }

    /**
     * Test the validation of a system configuration value against a digits-only pattern.
     */
    @Test
    void testValidateSystemConfigurationValueDigitsOnlyPattern() {

        final String digitsOnlyPattern = "^\\d+$";

        final SystemConfigurationValue configValue = createSystemConfigurationValue("DIGITS_ONLY_PATTERN_KEY", "123456", digitsOnlyPattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against digits-only pattern
        final SystemConfigurationValueDto updatedConfigValue = getSystemConfigurationValueFacade().save(configValueDto);

        assertThat(updatedConfigValue.getKey(), is("DIGITS_ONLY_PATTERN_KEY"));
        assertThat(updatedConfigValue.getValue(), is("123456"));
    }

    /**
     * Test the validation of a system configuration value against a digits-only pattern with an invalid value.
     */
    @Test
    void testValidateSystemConfigurationValueDigitsOnlyPatternFail() {

        final String digitsOnlyPattern = "^\\d+$";

        final SystemConfigurationValue configValue = createSystemConfigurationValue("DIGITS_ONLY_PATTERN_KEY", "invalid123", digitsOnlyPattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against digits-only pattern and expect exception
        assertThrows(ValidationRuntimeException.class, () -> {
            getSystemConfigurationValueFacade().save(configValueDto);
        });
    }

    /**
     * Test the validation of a system configuration value against a pipe-separated list of words pattern.
     */
    @Test
    void testValidateSystemConfigurationValuePipeSeparatedWordsPattern() {

        final String pipeSeparatedWordsPattern = "^([a-zA-Z]+\\|)*[a-zA-Z]+$";

        final SystemConfigurationValue configValue =
            createSystemConfigurationValue("PIPE_SEPARATED_WORDS_PATTERN_KEY", "word|word|word", pipeSeparatedWordsPattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against pipe-separated list of words pattern
        final SystemConfigurationValueDto updatedConfigValue = getSystemConfigurationValueFacade().save(configValueDto);

        assertThat(updatedConfigValue.getKey(), is("PIPE_SEPARATED_WORDS_PATTERN_KEY"));
        assertThat(updatedConfigValue.getValue(), is("word|word|word"));
    }

    /**
     * Test the validation of a system configuration value against a pipe-separated list of words pattern with an invalid value.
     */
    @Test
    void testValidateSystemConfigurationValuePipeSeparatedWordsPatternFail() {

        final String pipeSeparatedWordsPattern = "^([a-zA-Z]+\\|)*[a-zA-Z]+$";

        final SystemConfigurationValue configValue =
            createSystemConfigurationValue("PIPE_SEPARATED_WORDS_PATTERN_KEY", "234|678|123", pipeSeparatedWordsPattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against pipe-separated list of words pattern and expect exception
        assertThrows(ValidationRuntimeException.class, () -> {
            getSystemConfigurationValueFacade().save(configValueDto);
        });
    }

    /**
     * Test the validation of a system configuration value against a pattern.
     */
    @ParameterizedTest
    @CsvSource({
            "'^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$', 192.168.1.1",
            "^[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+$, test@sormas.org", // Valid email
            "^[A-Za-z]+( [A-Za-z]+)*$, Sormas Support", // Valid email sender name
            "'^(([1-9]{2}[0-9]{0,13})|([A-Za-z1-9]{1}[A-Za-z0-9]{0,10}))$', 'abcXYZ123'", // Valid sms sender name as name
            "'^(([1-9]{2}[0-9]{0,13})|([A-Za-z1-9]{1}[A-Za-z0-9]{0,10}))$', '12345678901234'", // Valid sms sender as phone number
            "'\\s*[^\\s]+', 'abCD12!@efGH34#$'", // Valid Auth Key
            "'(?i)(secret|password|token|api[_-]?key)\\s*[:=]\\s*[^\\s]+', 'apiKey=sormas2025orgKEY'", // Valid secret api key
            "'(?i)(secret|password|token|api[_-]?key)\\s*[:=]\\s*[^\\s]+', 'Secret : s3cr3tV@lu3P@ssw0rd!'", // Valid secret key
            "'(?i)(secret|password|token|api[_-]?key)\\s*[:=]\\s*[^\\s]+', 'token: sormasSecureToken12345678!'" // Valid token key
    })
    void testValidateSystemConfigurationValuePattern(String pattern, String value) {

        final SystemConfigurationValue configValue = createSystemConfigurationValue("VALUE_PATTERN_KEY", value, pattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against IP pattern
        final SystemConfigurationValueDto updatedConfigValue = getSystemConfigurationValueFacade().save(configValueDto);

        assertThat(updatedConfigValue.getKey(), is("VALUE_PATTERN_KEY"));
        assertThat(updatedConfigValue.getValue(), is(value));
    }

    /**
     * Test the validation of a system configuration value against a pattern with an invalid value.
     */
    @ParameterizedTest
    @CsvSource({
            "'^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$', 1.234343.2.3", // invalid IP
            "'^[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+$', test.sormas.org", // Invalid email
            "'^[A-Za-z]+( [A-Za-z]+)*$', Sormas 123", // Valid email sender name
            "'^(([1-9]{2}[0-9]{0,13})|([A-Za-z1-9]{1}[A-Za-z0-9]{0,10}))$', 'abc XYZ123'", // Invalid sms sender name as name
            "'^(([1-9]{2}[0-9]{0,13})|([A-Za-z1-9]{1}[A-Za-z0-9]{0,10}))$', 'ABCdefHI055202'", // Invalid sms sender as phone number
            "'\\s*[^\\s]+', 'abCD12 !@efG H34#$'", // Valid Auth Key
            "'(?i)(secret|password|token|api[_-]?key)\\s*[:=]\\s*[^\\s]+', 'apiKey=abcd EFGH1234ijk lMNOP'", // Invalid secret api key
            "'(?i)(secret|password|token|api[_-]?key)\\s*[:=]\\s*[^\\s]+', 'Secret : s3cr3 tV@lu3P@ ssw0rd!'", // Invalid secret key
            "'(?i)(secret|password|token|api[_-]?key)\\s*[:=]\\s*[^\\s]+', 'token: sormasSecu reToken12 345678!'" // Invalid token key
    })
    void testValidateSystemConfigurationValuePatternFail(String pattern, String value) {

        final SystemConfigurationValue configValue = createSystemConfigurationValue("VALUE_PATTERN_KEY", value, pattern);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());

        // Validate against pattern and expect exception
        assertThrows(ValidationRuntimeException.class, () -> {
            getSystemConfigurationValueFacade().save(configValueDto);
        });
    }

    /**
     * Test the validation of an optional system configuration value.
     */
    @Test
    void testValidateOptionalSystemConfigurationValue() {

        final SystemConfigurationValue configValue = createSystemConfigurationValue("OPTIONAL_KEY", null, null);
        final SystemConfigurationValueDto configValueDto = getSystemConfigurationValueFacade().getByUuid(configValue.getUuid());
        configValueDto.setOptional(true);

        // Validate optional value
        final SystemConfigurationValueDto updatedConfigValue = getSystemConfigurationValueFacade().save(configValueDto);

        assertThat(updatedConfigValue.getKey(), is("OPTIONAL_KEY"));
        assertThat(updatedConfigValue.getValue(), is((String) null));
        assertThat(updatedConfigValue.getOptional(), is(Boolean.TRUE));
    }

    /**
     * Create a new system configuration value with the specified key and value.
     *
     * @param key
     *            the key of the configuration value
     * @param value
     *            the value of the configuration value
     * @return the created SystemConfigurationValue
     */
    private SystemConfigurationValue createSystemConfigurationValue(final String key) {

        final SystemConfigurationValue configValue = new SystemConfigurationValue();
        configValue.setUuid(DataHelper.createUuid());
        configValue.setKey(key);
        configValue.setValue("test-value");
        configValue.setCategory(getOrCreateDefaultCategory());
        configValue.setEncrypt(false);
        configValue.setValidationMessage("validation-message");
        getSystemConfigurationValueService().ensurePersisted(configValue);
        return configValue;
    }

    /**
     * Create a new system configuration value with the specified key, value, and pattern.
     *
     * @param key
     *            the key of the configuration value
     * @param value
     *            the value of the configuration value
     * @param pattern
     *            the pattern of the configuration value
     * @return the created SystemConfigurationValue
     */
    private SystemConfigurationValue createSystemConfigurationValue(final String key, final String value, final String pattern) {

        final SystemConfigurationValue configValue = new SystemConfigurationValue();
        configValue.setUuid(DataHelper.createUuid());
        configValue.setKey(key);
        configValue.setValue(value);
        configValue.setCategory(getOrCreateDefaultCategory());
        configValue.setPattern(pattern);
        getSystemConfigurationValueService().ensurePersisted(configValue);
        return configValue;
    }

    /**
     * Get or create the default system configuration category.
     *
     * @return the default SystemConfigurationCategory
     */
    private SystemConfigurationCategory getOrCreateDefaultCategory() {

        try {
            return getSystemConfigurationCategoryService().getDefaultCategory();
        } catch (final IllegalStateException e) {
            return createSystemConfigurationDefaultCategory();
        }
    }

    /**
     * Creates the default category.
     *
     * @return the default SystemConfigurationCategory
     */
    private SystemConfigurationCategory createSystemConfigurationDefaultCategory() {

        final SystemConfigurationCategory category = new SystemConfigurationCategory();
        category.setUuid(DataHelper.createUuid());
        category.setName(SystemConfigurationCategoryService.DEFAULT_CATEGORY_NAME);
        getSystemConfigurationCategoryService().ensurePersisted(category);
        return category;
    }
}
