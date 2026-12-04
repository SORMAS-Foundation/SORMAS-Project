package de.symeda.sormas.ui.samples.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.samples.events.TestTypeChangedEvent;
import de.symeda.sormas.ui.utils.FormEventBus;

class AntibodyTitreComponentTest extends AbstractUiBeanTest {

	private FormEventBus eventBus;
	private AntibodyTitreComponent component;
	private PathogenTestDto dto;

	@BeforeEach
	void setUpComponent() {
		eventBus = new FormEventBus();
		component = new AntibodyTitreComponent(eventBus);
		dto = PathogenTestDto.build(new SampleReferenceDto(DataHelper.createUuid()), null);
	}

	@Test
	void showsForNeutralization() {
		component.setDto(dto);

		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.NEUTRALIZING_ANTIBODIES));

		assertTrue(component.antibodyTitreField().isVisible());
		assertTrue(component.isVisible());
	}

	@Test
	void hiddenAndClearedForOtherTypes() {
		dto.setAntibodyTitre("1:64");
		component.setDto(dto);
		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.NEUTRALIZING_ANTIBODIES));

		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.PCR_RT_PCR));

		assertFalse(component.antibodyTitreField().isVisible());
		assertFalse(component.isVisible());
		assertTrue(StringUtils.isEmpty(dto.getAntibodyTitre()));
	}

	@Test
	void savedTitreSurvivesLoad() {
		dto.setTestType(PathogenTestType.NEUTRALIZING_ANTIBODIES);
		dto.setAntibodyTitre("1:128");

		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.NEUTRALIZING_ANTIBODIES));
		component.setDto(dto);

		assertTrue(component.antibodyTitreField().isVisible());
		assertEquals("1:128", component.antibodyTitreField().getValue());
	}
}
