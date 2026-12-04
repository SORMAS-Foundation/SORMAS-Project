package de.symeda.sormas.app.backend.sample;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import de.symeda.sormas.api.therapy.DrugSusceptibilityDto;
import de.symeda.sormas.api.therapy.DrugSusceptibilityType;
import de.symeda.sormas.api.therapy.SusceptibilityMethod;

public class DrugSusceptibilityDtoHelperTest {

	@Test
	public void nullAndEmptyGridsHaveNoData() {
		assertFalse(DrugSusceptibilityDtoHelper.hasData(null));
		assertFalse(DrugSusceptibilityDtoHelper.hasData(DrugSusceptibilityDto.build()));
	}

	@Test
	public void pseudonymizedFlagAloneIsNoData() {
		DrugSusceptibilityDto dto = DrugSusceptibilityDto.build();
		dto.setPseudonymized(true);
		assertFalse(DrugSusceptibilityDtoHelper.hasData(dto));
	}

	@Test
	public void anyMicSusceptibilityOrMethodIsData() {
		DrugSusceptibilityDto mic = DrugSusceptibilityDto.build();
		mic.setPyrazinamideMic("0.5");
		assertTrue(DrugSusceptibilityDtoHelper.hasData(mic));

		DrugSusceptibilityDto susceptibility = DrugSusceptibilityDto.build();
		susceptibility.setAmikacinSusceptibility(DrugSusceptibilityType.RESISTANT);
		assertTrue(DrugSusceptibilityDtoHelper.hasData(susceptibility));

		DrugSusceptibilityDto method = DrugSusceptibilityDto.build();
		method.setErythromycinMethod(SusceptibilityMethod.values()[0]);
		assertTrue(DrugSusceptibilityDtoHelper.hasData(method));
	}
}
