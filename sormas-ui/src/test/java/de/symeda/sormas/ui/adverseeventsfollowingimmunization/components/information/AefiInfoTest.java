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

package de.symeda.sormas.ui.adverseeventsfollowingimmunization.components.information;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.vaadin.ui.Component;
import com.vaadin.ui.HasComponents;
import com.vaadin.ui.Label;

import de.symeda.sormas.api.adverseeventsfollowingimmunization.AdverseEventState;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AdverseEventsDto;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiDto;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiType;
import de.symeda.sormas.api.caze.Vaccine;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.vaccination.VaccinationDto;
import de.symeda.sormas.ui.AbstractUiBeanTest;

/**
 * Builds the AEFI info of the AEFI investigation view. The primary suspect vaccination may have no vaccine name, and the
 * primary suspect vaccination or the adverse events may be missing; the info must show the AEFI instead of failing.
 */
class AefiInfoTest extends AbstractUiBeanTest {

	private static final String DOSE = "2";

	@Test
	void shouldShowAefiWhenPrimarySuspectVaccinationHasNoVaccineName() {
		AefiDto aefi = aefi(vaccination(null, null), YesNoUnknown.NO);

		List<String> texts = labelTexts(new AefiInfo(aefi, Runnable::run));

		assertTrue(texts.contains(missingVaccineNameText()), texts.toString());
		assertTrue(texts.contains(AefiType.NON_SERIOUS.toString()), texts.toString());
		assertTrue(texts.contains(feverishFeelingCaption()), texts.toString());
	}

	@Test
	void shouldShowVaccineNameAndDose() {
		AefiDto aefi = aefi(vaccination(Vaccine.COMIRNATY, DOSE), YesNoUnknown.YES);

		List<String> texts = labelTexts(new AefiInfo(aefi, Runnable::run));

		assertTrue(texts.contains(Vaccine.COMIRNATY.toString()), texts.toString());
		assertTrue(texts.contains(AefiType.SERIOUS.toString()), texts.toString());
		assertTrue(
			texts.contains(I18nProperties.getPrefixCaption(VaccinationDto.I18N_PREFIX, VaccinationDto.VACCINE_DOSE) + AefiInfo.SEPARATOR + DOSE),
			texts.toString());
		assertFalse(texts.contains(missingVaccineNameText()), texts.toString());
	}

	@Test
	void shouldShowAefiWhenPrimarySuspectVaccinationIsMissing() {
		AefiDto aefi = aefi(null, null);

		List<String> texts = labelTexts(new AefiInfo(aefi, Runnable::run));

		assertTrue(texts.contains(missingVaccineNameText()), texts.toString());
		assertTrue(texts.contains(AefiType.NON_SERIOUS.toString()), texts.toString());
	}

	@Test
	void shouldShowAefiWhenAdverseEventsAreMissing() {
		AefiDto aefi = aefi(vaccination(Vaccine.COMIRNATY, null), YesNoUnknown.NO);
		aefi.setAdverseEvents(null);

		List<String> texts = labelTexts(new AefiInfo(aefi, Runnable::run));

		assertTrue(texts.contains(Vaccine.COMIRNATY.toString()), texts.toString());
		assertTrue(texts.contains(""), texts.toString());
	}

	private AefiDto aefi(VaccinationDto primarySuspectVaccine, YesNoUnknown serious) {
		AefiDto aefi = AefiDto.build(nationalAdmin.toReference());
		aefi.setPrimarySuspectVaccine(primarySuspectVaccine);
		aefi.setSerious(serious);
		aefi.getAdverseEvents().setFeverishFeeling(AdverseEventState.YES);
		return aefi;
	}

	private VaccinationDto vaccination(Vaccine vaccine, String dose) {
		VaccinationDto vaccination = VaccinationDto.build(nationalAdmin.toReference());
		vaccination.setVaccineName(vaccine);
		vaccination.setVaccineDose(dose);
		vaccination.setVaccinationDate(new Date());
		return vaccination;
	}

	private String missingVaccineNameText() {
		return I18nProperties.getPrefixCaption(VaccinationDto.I18N_PREFIX, VaccinationDto.VACCINE_NAME)
			+ AefiInfo.SEPARATOR
			+ AefiInfo.MISSING_VALUE;
	}

	private String feverishFeelingCaption() {
		return I18nProperties.getPrefixCaption(AdverseEventsDto.I18N_PREFIX, AdverseEventsDto.FEVERISH_FEELING);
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
