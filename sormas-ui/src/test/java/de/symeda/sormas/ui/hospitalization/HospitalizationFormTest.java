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

package de.symeda.sormas.ui.hospitalization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.vaadin.v7.ui.DateField;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.hospitalization.HospitalizationDto;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.utils.SoftWarnings;
import de.symeda.sormas.ui.utils.ViewMode;

class HospitalizationFormTest extends AbstractUiBeanTest {

	@Test
	void admissionBeforeOnsetShowsInlineText() {
		HospitalizationForm form = createFormWithOnsetOn(2024, 3, 10);
		DateField admissionDate = form.getField(HospitalizationDto.ADMISSION_DATE);

		admissionDate.setValue(DateHelper.getDateZero(2024, 3, 1));

		assertEquals(
			Optional.of(
				I18nProperties.getValidationError(
					Validations.afterDateSoft,
					admissionDate.getCaption(),
					I18nProperties.getPrefixCaption(SymptomsDto.I18N_PREFIX, SymptomsDto.ONSET_DATE))),
			SoftWarnings.getText(admissionDate));
	}

	@Test
	void admissionAfterOnsetClearsInlineText() {
		HospitalizationForm form = createFormWithOnsetOn(2024, 3, 10);
		DateField admissionDate = form.getField(HospitalizationDto.ADMISSION_DATE);
		admissionDate.setValue(DateHelper.getDateZero(2024, 3, 1));
		assertTrue(SoftWarnings.getText(admissionDate).isPresent());

		admissionDate.setValue(DateHelper.getDateZero(2024, 3, 12));

		assertEquals(Optional.empty(), SoftWarnings.getText(admissionDate));
		assertNull(admissionDate.getComponentError());
	}

	private HospitalizationForm createFormWithOnsetOn(int year, int month, int day) {
		mockCurrentUiWithFullDataAccess();
		CaseDataDto caze = CaseDataDto.build(null, Disease.CORONAVIRUS);
		caze.getSymptoms().setOnsetDate(DateHelper.getDateZero(year, month, day));
		HospitalizationForm form = new HospitalizationForm(caze, ViewMode.NORMAL, false, true, true);
		form.setValue(HospitalizationDto.build());
		return form;
	}
}
