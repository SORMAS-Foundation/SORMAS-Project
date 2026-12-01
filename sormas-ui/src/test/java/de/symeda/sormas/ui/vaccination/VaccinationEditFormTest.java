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

package de.symeda.sormas.ui.vaccination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.vaadin.v7.ui.Field;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.Vaccine;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.vaccination.VaccinationDto;
import de.symeda.sormas.ui.AbstractUiBeanTest;

class VaccinationEditFormTest extends AbstractUiBeanTest {

	private static final String BATCH_NUMBER = "BATCH-42";
	private static final String DOSE = "2";

	@Test
	void shouldKeepBatchNumberAndDoseWhenLoadingSavedVaccination() {
		VaccinationEditForm form = createForm(vaccination(Vaccine.DENGVAXIA));

		assertEquals(BATCH_NUMBER, form.getField(VaccinationDto.VACCINE_BATCH_NUMBER).getValue());
		assertEquals(DOSE, form.getField(VaccinationDto.VACCINE_DOSE).getValue());
	}

	@Test
	void shouldClearBatchNumberAndDoseWhenVaccineChanges() {
		VaccinationEditForm form = createForm(vaccination(Vaccine.DENGVAXIA));

		selectVaccine(form, Vaccine.QDENGA);

		assertNull(form.getField(VaccinationDto.VACCINE_BATCH_NUMBER).getValue());
		assertNull(form.getField(VaccinationDto.VACCINE_DOSE).getValue());
	}

	@Test
	void shouldKeepBatchNumberAndDoseWhenFirstVaccineIsPicked() {
		VaccinationEditForm form = createForm(vaccination(null));

		selectVaccine(form, Vaccine.QDENGA);

		assertEquals(BATCH_NUMBER, form.getField(VaccinationDto.VACCINE_BATCH_NUMBER).getValue());
		assertEquals(DOSE, form.getField(VaccinationDto.VACCINE_DOSE).getValue());
	}

	private VaccinationDto vaccination(Vaccine vaccine) {
		VaccinationDto vaccination = VaccinationDto.build(creator.createUser(creator.createRDCF()).toReference());
		vaccination.setVaccineName(vaccine);
		vaccination.setVaccineBatchNumber(BATCH_NUMBER);
		vaccination.setVaccineDose(DOSE);
		return vaccination;
	}

	@SuppressWarnings({
		"unchecked",
		"rawtypes" })
	private static void selectVaccine(VaccinationEditForm form, Vaccine vaccine) {
		((Field) form.getField(VaccinationDto.VACCINE_NAME)).setValue(vaccine);
	}

	private static VaccinationEditForm createForm(VaccinationDto vaccination) {
		VaccinationEditForm form = new VaccinationEditForm(false, Disease.DENGUE, Sex.FEMALE, UiFieldAccessCheckers.getNoop());
		form.setValue(vaccination);
		return form;
	}
}
