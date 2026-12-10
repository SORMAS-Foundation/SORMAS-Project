package de.symeda.sormas.backend.news;

import java.util.List;

import de.symeda.sormas.api.news.eios.EiosConfiguration;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationCategoryDto;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationCategoryFacade;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationCategoryReferenceDto;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueDto;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueFacade;
import de.symeda.sormas.backend.AbstractBeanTest;

/**
 * Sets EIOS system configuration values in tests; the test database has no EIOS category or values until one is set.
 */
final class EiosTestSettings {

	private EiosTestSettings() {
	}

	static void set(AbstractBeanTest test, String key, String value) {

		SystemConfigurationValueFacade facade = test.getSystemConfigurationValueFacade();
		List<String> uuids = facade.getAllUuids();
		SystemConfigurationValueDto setting =
			uuids.isEmpty() ? null : facade.getByUuids(uuids).stream().filter(v -> key.equals(v.getKey())).findFirst().orElse(null);
		if (setting == null) {
			setting = SystemConfigurationValueDto.build();
			setting.setKey(key);
			setting.setCategory(category(test.getSystemConfigurationCategoryFacade()));
			setting.setOptional(true);
			setting.setEncrypt(false);
		}
		setting.setValue(value);
		facade.save(setting);
	}

	private static SystemConfigurationCategoryReferenceDto category(SystemConfigurationCategoryFacade categoryFacade) {

		SystemConfigurationCategoryReferenceDto existing = categoryFacade.getCategoryReferenceDtoByName(EiosConfiguration.CATEGORY_NAME);
		if (existing != null) {
			return existing;
		}
		SystemConfigurationCategoryDto category = SystemConfigurationCategoryDto.build();
		category.setName(EiosConfiguration.CATEGORY_NAME);
		category.setCaption("EIOS");
		return categoryFacade.getReferenceByUuid(categoryFacade.save(category).getUuid());
	}
}
