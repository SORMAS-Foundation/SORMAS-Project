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

package de.symeda.sormas.ui.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.importexport.ExportPropertyMetaInfo;
import de.symeda.sormas.api.importexport.ImportExportUtils;

/**
 * The names of the checkboxes in the contact custom export window (#14508).
 */
class ContactExportPropertyCaptionsTest {

	private final List<ExportPropertyMetaInfo> properties =
		ImportExportUtils.getContactExportProperties(ContactDownloadUtil::getPropertyCaption, "en", Collections.emptyList());

	/**
	 * The region, district and community of the person's address were named like those the contact is assigned to.
	 */
	@Test
	void shouldNameAddressJurisdictionLikeTheExportFile() {

		assertEquals("Address Region", caption("person.address.region"));
		assertEquals("Address District", caption("person.address.district"));
		assertEquals("Address Community", caption("person.address.community"));

		assertEquals("Responsible region", caption("region"));
		assertEquals("Responsible district", caption("district"));
		assertEquals("Responsible community", caption("community"));
	}

	@Test
	void shouldNotGiveTwoCheckboxesTheSameName() {

		Map<String, List<String>> propertiesByCaption = properties.stream()
			.collect(
				Collectors.groupingBy(ExportPropertyMetaInfo::getCaption, Collectors.mapping(ExportPropertyMetaInfo::getPropertyId, Collectors.toList())));
		propertiesByCaption.values().removeIf(propertyIds -> propertyIds.size() == 1);

		assertEquals(Collections.emptyMap(), propertiesByCaption);
	}

	private String caption(String propertyId) {
		return properties.stream()
			.filter(property -> property.getPropertyId().equals(propertyId))
			.findFirst()
			.orElseThrow(() -> new AssertionError("No export property " + propertyId))
			.getCaption();
	}
}
