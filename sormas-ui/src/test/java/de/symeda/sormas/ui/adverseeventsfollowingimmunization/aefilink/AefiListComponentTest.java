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

package de.symeda.sormas.ui.adverseeventsfollowingimmunization.aefilink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.vaadin.ui.Component;
import com.vaadin.ui.HasComponents;
import com.vaadin.ui.Label;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AdverseEventState;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AdverseEventsDto;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiDto;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiListCriteria;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiListEntryDto;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiOutcome;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiType;
import de.symeda.sormas.api.caze.Vaccine;
import de.symeda.sormas.api.clinicalcourse.HealthConditionsDto;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.immunization.ImmunizationDto;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.vaccination.VaccinationDto;
import de.symeda.sormas.ui.AbstractUiBeanTest;

/**
 * Builds the adverse events side list of the immunization view the same way {@code ImmunizationDataView} does, with AEFIs
 * saved through the real facade, so the query, the result transformer and the list entries all run. A vaccination may be saved
 * without a vaccine name and still be the primary suspect vaccine of an AEFI; the list must show it instead of failing.
 */
class AefiListComponentTest extends AbstractUiBeanTest {

	private static final String DOSE = "2";

	@Test
	void shouldListAefiWhenPrimarySuspectVaccinationHasNoVaccineName() {
		ImmunizationDto immunization = createImmunization();
		VaccinationDto vaccinationWithoutName = creator.createVaccination(nationalAdmin.toReference(), immunization.toReference());
		createAefi(immunization, vaccinationWithoutName, YesNoUnknown.NO);

		AefiListComponent component = createComponent(immunization);

		assertEquals(1, entries(component).size());
		List<String> texts = labelTexts(component);
		assertTrue(texts.contains(missingVaccineNameText()), texts.toString());
		assertTrue(texts.contains(AefiType.NON_SERIOUS.toString()), texts.toString());
		assertTrue(texts.contains(feverishFeelingCaption()), texts.toString());
	}

	@Test
	void shouldListAefiWithVaccineNameAndDose() {
		ImmunizationDto immunization = createImmunization();
		VaccinationDto vaccination = createNamedVaccination(immunization, Vaccine.COMIRNATY);
		createAefi(immunization, vaccination, YesNoUnknown.YES);

		AefiListComponent component = createComponent(immunization);

		assertEquals(1, entries(component).size());
		List<String> texts = labelTexts(component);
		assertTrue(texts.contains(Vaccine.COMIRNATY.toString()), texts.toString());
		assertTrue(texts.contains(AefiType.SERIOUS.toString()), texts.toString());
		assertTrue(texts.contains(doseText(DOSE)), texts.toString());
		assertFalse(texts.contains(missingVaccineNameText()), texts.toString());
	}

	@Test
	void shouldListAefiWithOtherVaccineByItsEnumCaption() {
		ImmunizationDto immunization = createImmunization();
		VaccinationDto vaccination = createNamedVaccination(immunization, Vaccine.OTHER);
		createAefi(immunization, vaccination, YesNoUnknown.UNKNOWN);

		AefiListComponent component = createComponent(immunization);

		List<String> texts = labelTexts(component);
		assertTrue(texts.contains(Vaccine.OTHER.toString()), texts.toString());
		assertTrue(texts.contains(AefiType.NON_SERIOUS.toString()), texts.toString());
	}

	@Test
	void shouldListAllAefisWhenOneHasNoVaccineName() {
		ImmunizationDto immunization = createImmunization();
		VaccinationDto vaccinationWithoutName = creator.createVaccination(nationalAdmin.toReference(), immunization.toReference());
		VaccinationDto namedVaccination = createNamedVaccination(immunization, Vaccine.COMIRNATY);
		createAefi(immunization, vaccinationWithoutName, YesNoUnknown.NO);
		createAefi(immunization, namedVaccination, YesNoUnknown.YES);

		AefiListComponent component = createComponent(immunization);

		assertEquals(2, entries(component).size());
		List<String> texts = labelTexts(component);
		assertTrue(texts.contains(missingVaccineNameText()), texts.toString());
		assertTrue(texts.contains(Vaccine.COMIRNATY.toString()), texts.toString());
	}

	@Test
	void shouldListNoAefiWhenImmunizationHasNone() {
		ImmunizationDto immunization = createImmunization();
		creator.createVaccination(nationalAdmin.toReference(), immunization.toReference());

		AefiListComponent component = createComponent(immunization);

		assertTrue(entries(component).isEmpty());
	}

	@Test
	void shouldShowEntryWithOnlyUuidSet() {
		AefiListEntry entry = new AefiListEntry(new AefiListEntryDto("AEFI-UUID", null, null, null, null, null));

		List<String> texts = labelTexts(entry);
		assertTrue(texts.contains(AefiType.NON_SERIOUS.toString()), texts.toString());
		assertTrue(texts.contains(missingVaccineNameText()), texts.toString());
		// no dose label, the date label keeps its caption with an empty value
		assertTrue(texts.stream().noneMatch(text -> text != null && text.startsWith(doseText(""))), texts.toString());
		assertTrue(texts.contains(vaccinationDateText("")), texts.toString());
	}

	@Test
	void shouldShowNoDoseWhenDoseIsBlank() {
		AefiListEntry entry = new AefiListEntry(new AefiListEntryDto("AEFI-UUID", YesNoUnknown.NO, Vaccine.COMIRNATY, "   ", new Date(), ""));

		List<String> texts = labelTexts(entry);
		assertTrue(texts.contains(Vaccine.COMIRNATY.toString()), texts.toString());
		assertTrue(texts.stream().noneMatch(text -> text != null && text.startsWith(doseText(""))), texts.toString());
	}

	private ImmunizationDto createImmunization() {
		return creator.createImmunization(
			Disease.CORONAVIRUS,
			creator.createPerson().toReference(),
			nationalAdmin.toReference(),
			creator.createRDCF());
	}

	private VaccinationDto createNamedVaccination(ImmunizationDto immunization, Vaccine vaccine) {
		return creator.createVaccinationWithDetails(
			nationalAdmin.toReference(),
			immunization.toReference(),
			new HealthConditionsDto(),
			new Date(),
			vaccine,
			null,
			null,
			null,
			null,
			null,
			DOSE);
	}

	private AefiDto createAefi(ImmunizationDto immunization, VaccinationDto primarySuspectVaccine, YesNoUnknown serious) {
		AefiDto aefi = AefiDto.build(immunization.toReference());
		aefi.setReportingUser(nationalAdmin.toReference());
		aefi.setVaccinations(new ArrayList<>(Arrays.asList(primarySuspectVaccine)));
		aefi.setPrimarySuspectVaccine(primarySuspectVaccine);
		aefi.setSerious(serious);
		// required by the AEFI form and NOT NULL in the database
		aefi.setOutcome(AefiOutcome.RECOVERED);
		aefi.getAdverseEvents().setFeverishFeeling(AdverseEventState.YES);
		return FacadeProvider.getAefiFacade().save(aefi);
	}

	private AefiListComponent createComponent(ImmunizationDto immunization) {
		// not editable, so the create button (which needs a UI with user rights) is not added
		return new AefiListComponent(new AefiListCriteria.Builder(immunization.toReference()).build(), Runnable::run, false, 1);
	}

	private String missingVaccineNameText() {
		return I18nProperties.getPrefixCaption(VaccinationDto.I18N_PREFIX, VaccinationDto.VACCINE_NAME)
			+ AefiListEntry.SEPARATOR
			+ AefiListEntry.MISSING_VALUE;
	}

	private String doseText(String dose) {
		return I18nProperties.getPrefixCaption(VaccinationDto.I18N_PREFIX, VaccinationDto.VACCINE_DOSE) + AefiListEntry.SEPARATOR + dose;
	}

	private String vaccinationDateText(String date) {
		return I18nProperties.getPrefixCaption(AefiListEntryDto.I18N_PREFIX, AefiListEntryDto.PRIMARY_VACCINE_VACCINATION_DATE)
			+ AefiListEntry.SEPARATOR
			+ date;
	}

	private String feverishFeelingCaption() {
		return I18nProperties.getPrefixCaption(AdverseEventsDto.I18N_PREFIX, AdverseEventsDto.FEVERISH_FEELING);
	}

	private List<AefiListEntry> entries(Component component) {
		List<AefiListEntry> entries = new ArrayList<>();
		if (component instanceof AefiListEntry) {
			entries.add((AefiListEntry) component);
		}
		if (component instanceof HasComponents) {
			for (Component child : (HasComponents) component) {
				entries.addAll(entries(child));
			}
		}
		return entries;
	}

	private List<String> labelTexts(Component component) {
		List<String> texts = new ArrayList<>();
		if (component instanceof Label) {
			texts.add(((Label) component).getValue());
		}
		if (component instanceof HasComponents) {
			for (Component child : (HasComponents) component) {
				texts.addAll(labelTexts(child));
			}
		}
		return texts;
	}
}
