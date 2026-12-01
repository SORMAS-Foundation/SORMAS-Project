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
package de.symeda.sormas.api.importexport;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.CharUtils;
import org.apache.commons.lang3.StringUtils;

import de.symeda.sormas.api.caze.CaseExportDto;
import de.symeda.sormas.api.contact.ContactExportDto;
import de.symeda.sormas.api.event.EventExportDto;
import de.symeda.sormas.api.event.EventParticipantExportDto;
import de.symeda.sormas.api.feature.FeatureConfigurationDto;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.person.PersonExportDto;
import de.symeda.sormas.api.task.TaskExportDto;
import de.symeda.sormas.api.utils.Order;
import de.symeda.sormas.api.utils.fieldvisibility.checkers.CountryFieldVisibilityChecker;
import de.symeda.sormas.api.utils.fieldvisibility.checkers.FeatureTypeFieldVisibilityChecker;

public final class ImportExportUtils {

	public static final String TEMP_FILE_PREFIX = "sormas_temp";

	private ImportExportUtils() {
		// Hide Utility Class Constructor
	}

	public static List<ExportPropertyMetaInfo> getCaseExportProperties(
		PropertyCaptionProvider propertyCaptionProvider,
		final boolean withFollowUp,
		final boolean withClinicalCourse,
		final boolean withTherapy,
		String countryLocale,
		List<FeatureConfigurationDto> activeServerFeatureConfigurations) {
		return getExportProperties(CaseExportDto.class, groupType -> {
			if (ExportGroupType.CLINICAL_COURSE == groupType && !withClinicalCourse) {
				return false;
			} else if (ExportGroupType.THERAPY == groupType && !withTherapy) {
				return false;
			}

			return ExportGroupType.FOLLOW_UP != groupType || withFollowUp;
		}, propertyCaptionProvider, countryLocale, activeServerFeatureConfigurations);
	}

	public static List<ExportPropertyMetaInfo> getEventExportProperties(
		PropertyCaptionProvider propertyCaptionProvider,
		final boolean withEventGroups,
		String countryLocale,
		List<FeatureConfigurationDto> activeServerFeatureConfigurations) {
		return getExportProperties(
			EventExportDto.class,
			groupType -> ExportGroupType.EVENT_GROUP != groupType || withEventGroups,
			propertyCaptionProvider,
			countryLocale,
			activeServerFeatureConfigurations);
	}

	public static List<ExportPropertyMetaInfo> getContactExportProperties(
		PropertyCaptionProvider propertyCaptionProvider,
		String countryLocale,
		List<FeatureConfigurationDto> activeServerFeatureConfigurations) {
		// The contact's own captions come first: the region, district and community of the person's address would otherwise
		// get the captions of the region, district and community the contact is assigned to (e.g. "Responsible region")
		return getExportProperties(
			ContactExportDto.class,
			type -> true,
			propertyCaptionProvider,
			countryLocale,
			activeServerFeatureConfigurations,
			ContactExportDto.I18N_PREFIX);
	}

	public static List<ExportPropertyMetaInfo> getEventParticipantExportProperties(
		PropertyCaptionProvider propertyCaptionProvider,
		String countryLocale,
		List<FeatureConfigurationDto> activeServerFeatureConfigurations) {
		return getExportProperties(
			EventParticipantExportDto.class,
			type -> true,
			propertyCaptionProvider,
			countryLocale,
			activeServerFeatureConfigurations);
	}

	public static List<ExportPropertyMetaInfo> getTaskExportProperties(
		PropertyCaptionProvider propertyCaptionProvider,
		String countryLocale,
		List<FeatureConfigurationDto> activeServerFeatureConfigurations) {
		return getExportProperties(TaskExportDto.class, type -> true, propertyCaptionProvider, countryLocale, activeServerFeatureConfigurations);
	}

	public static List<ExportPropertyMetaInfo> getPersonExportProperties(
		PropertyCaptionProvider propertyCaptionProvider,
		String countryLocale,
		List<FeatureConfigurationDto> activeServerFeatureConfigurations) {
		return getExportProperties(PersonExportDto.class, type -> true, propertyCaptionProvider, countryLocale, activeServerFeatureConfigurations);
	}

	private static List<ExportPropertyMetaInfo> getExportProperties(
		Class<?> exportDtoClass,
		PropertyTypeFilter filterExportGroup,
		PropertyCaptionProvider propertyCaptionProvider,
		String countryLocale,
		List<FeatureConfigurationDto> activeServerFeatureConfigurations) {
		return getExportProperties(
			exportDtoClass,
			filterExportGroup,
			propertyCaptionProvider,
			countryLocale,
			activeServerFeatureConfigurations,
			null);
	}

	/**
	 * @param exportI18nPrefix
	 *            when given, a property is named by the caption this prefix has for its export column, as the header of the
	 *            export file is; the caption of the property's path is only used when there is none. Example for
	 *            "ContactExport": the column {@code addressRegion} with the path {@code person.address.region} is named by
	 *            "ContactExport.addressRegion" ("Address Region"), not by the caption found for {@code region}
	 */
	private static List<ExportPropertyMetaInfo> getExportProperties(
		Class<?> exportDtoClass,
		PropertyTypeFilter filterExportGroup,
		PropertyCaptionProvider propertyCaptionProvider,
		String countryLocale,
		List<FeatureConfigurationDto> activeServerFeatureConfigurations,
		String exportI18nPrefix) {
		List<Method> readMethods = new ArrayList<>();
		for (Method method : exportDtoClass.getDeclaredMethods()) {
			if ((!method.getName().startsWith("get") && !method.getName().startsWith("is")) || !method.isAnnotationPresent(ExportGroup.class)) {
				continue;
			}
			readMethods.add(method);
		}
		readMethods.sort(Comparator.comparingInt(ImportExportUtils::getOrderValue));

		CountryFieldVisibilityChecker countryFieldVisibilityChecker = new CountryFieldVisibilityChecker(countryLocale);
		FeatureTypeFieldVisibilityChecker featureTypeFieldVisibilityChecker =
			new FeatureTypeFieldVisibilityChecker(activeServerFeatureConfigurations);
		Set<String> combinedProperties = new HashSet<>();
		List<ExportPropertyMetaInfo> properties = new ArrayList<>();
		for (Method method : readMethods) {

			if (!countryFieldVisibilityChecker.isVisible(method) || !featureTypeFieldVisibilityChecker.isVisible(method)) {
				continue;
			}

			ExportGroupType groupType = method.getAnnotation(ExportGroup.class).value();

			if (!filterExportGroup.accept(groupType)) {
				continue;
			}

			String[] propertyPath = method.getAnnotation(ExportProperty.class).value();
			String property = StringUtils.join(propertyPath, ".");
			if (method.getAnnotation(ExportProperty.class).combined()) {
				if (!combinedProperties.add(property)) {
					continue;
				}
			}

			// prepare ExportPropertyMetaInfo
			// In order to get the correct caption, we try to fetch the i18n-prefix of the methods declaring class
			String i18n_prefix = null;
			ExportEntity MethodClassEntity = method.getAnnotation(ExportEntity.class);
			if (MethodClassEntity != null) {
				try {
					i18n_prefix = (String) MethodClassEntity.value().getDeclaredField("I18N_PREFIX").get(null);
				} catch (NoSuchFieldException | IllegalAccessException ex) {
					// Field doesn't exist or is private
				}
			}
			// a combined property stands for several columns, so the caption of one of them would not describe it
			String caption = exportI18nPrefix != null && !method.getAnnotation(ExportProperty.class).combined()
				? I18nProperties.getCaption(exportI18nPrefix + "." + getColumnName(method), null)
				: null;
			if (caption == null) {
				caption = propertyCaptionProvider.get(propertyPath[propertyPath.length - 1], i18n_prefix);
			}
			properties.add(new ExportPropertyMetaInfo(property, caption, groupType));

		}

		return properties;
	}

	/**
	 * @return the name of the export column a getter stands for, e.g. {@code addressRegion} for {@code getAddressRegion}
	 */
	private static String getColumnName(Method method) {
		String name = method.getName().startsWith("get") ? method.getName().substring(3) : method.getName().substring(2);
		return Character.toLowerCase(name.charAt(0)) + name.substring(1);
	}

	private static int getOrderValue(Method method) {
		for (Annotation annotation : method.getAnnotations()) {
			if (annotation.annotationType() == Order.class) {
				return ((Order) annotation).value();
			}
		}
		// XXX throw an exception ?
		return -1;
	}

	public static char getCSVSeparatorDifferentFromCurrent(char currentSeparator) {
		char separator = ',';
		if (CharUtils.compare(',', currentSeparator) == 0) {
			separator = ';';
		}
		return separator;
	}

	public interface PropertyTypeFilter {

		boolean accept(ExportGroupType type);
	}

	public interface PropertyNameFilter {

		boolean accept(String name);
	}

	public interface PropertyCaptionProvider {

		String get(String propertyId, String prefixId);
	}
}
