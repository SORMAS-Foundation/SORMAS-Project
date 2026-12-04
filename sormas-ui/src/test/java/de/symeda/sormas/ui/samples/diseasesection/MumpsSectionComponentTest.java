package de.symeda.sormas.ui.samples.diseasesection;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.data.provider.ListDataProvider;
import com.vaadin.v7.data.fieldgroup.BeanFieldGroup;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.sample.Serotype;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.samples.events.TestResultChangedEvent;
import de.symeda.sormas.ui.samples.events.TestTypeChangedEvent;
import de.symeda.sormas.ui.utils.FormEventBus;

class MumpsSectionComponentTest extends AbstractUiBeanTest {

	private PathogenTestDto pathogenTest;
	private BeanFieldGroup<PathogenTestDto> fieldGroup;
	private FormEventBus eventBus;
	private PathogenTestFormConfig config;

	@BeforeEach
	void setUpForm() {
		pathogenTest = PathogenTestDto.build(new SampleReferenceDto(DataHelper.createUuid()), null);
		pathogenTest.setTestedDisease(Disease.MUMPS);
		fieldGroup = new BeanFieldGroup<>(PathogenTestDto.class);
		fieldGroup.setItemDataSource(pathogenTest);
		eventBus = new FormEventBus();
		config = PathogenTestFormConfig.fromCurrentConfig();
	}

	@Test
	void positiveNeutralizationShowsSerotypeNotGenotype() {
		MumpsSectionComponent section = activate();

		positive(PathogenTestType.NEUTRALIZING_ANTIBODIES);

		assertTrue(section.serotypeField().isVisible());
		assertFalse(section.genoTypeField().isVisible());
	}

	@Test
	void serotypeOffersMumpvValuesThenUnknownAndOther() {
		MumpsSectionComponent section = activate();

		positive(PathogenTestType.NEUTRALIZING_ANTIBODIES);

		assertThat(
			items(section),
			containsInAnyOrder(
				Serotype.MUMPV_A,
				Serotype.MUMPV_B,
				Serotype.MUMPV_C,
				Serotype.MUMPV_D,
				Serotype.MUMPV_F,
				Serotype.MUMPV_G,
				Serotype.MUMPV_H,
				Serotype.MUMPV_I,
				Serotype.MUMPV_J,
				Serotype.MUMPV_K,
				Serotype.MUMPV_L,
				Serotype.MUMPV_N,
				Serotype.UNKNOWN,
				Serotype.OTHER));
	}

	@Test
	void otherRevealsSerotypeText() {
		MumpsSectionComponent section = activate();
		positive(PathogenTestType.NEUTRALIZING_ANTIBODIES);

		section.serotypeField().setValue(Serotype.OTHER);
		assertTrue(section.serotypeTextField().isVisible());
		assertTrue(section.serotypeTextField().getParent().isVisible());

		section.serotypeField().setValue(Serotype.MUMPV_A);
		assertFalse(section.serotypeTextField().isVisible());
		assertTrue(section.serotypeTextField().getParent().isVisible());
	}

	@Test
	void switchingToGenotypingClearsSerotype() {
		MumpsSectionComponent section = activate();
		positive(PathogenTestType.NEUTRALIZING_ANTIBODIES);
		section.serotypeField().setValue(Serotype.MUMPV_C);
		section.serotypeTextField().setValue("text");

		positive(PathogenTestType.GENOTYPING);

		assertNull(pathogenTest.getSerotype());
		assertFalse(section.serotypeField().isVisible());
		assertFalse(section.serotypeField().getParent().isVisible());
		assertTrue(section.genoTypeField().isVisible());
	}

	@Test
	void savedNeutralizationSerotypeSurvivesLoad() {
		pathogenTest.setTestType(PathogenTestType.NEUTRALIZING_ANTIBODIES);
		pathogenTest.setTestResult(PathogenTestResultType.POSITIVE);
		pathogenTest.setSerotype(Serotype.MUMPV_C);
		MumpsSectionComponent section = new MumpsSectionComponent();
		section.initialize(fieldGroup, eventBus, config, Disease.MUMPS);

		positive(PathogenTestType.NEUTRALIZING_ANTIBODIES);
		section.setDto(pathogenTest);

		assertTrue(section.serotypeField().isVisible());
		assertEquals(Serotype.MUMPV_C, section.serotypeField().getValue());
	}

	private void positive(PathogenTestType testType) {
		eventBus.fire(new TestTypeChangedEvent(testType));
		eventBus.fire(new TestResultChangedEvent(PathogenTestResultType.POSITIVE));
	}

	@SuppressWarnings("unchecked")
	private static List<Serotype> items(MumpsSectionComponent section) {
		return new ArrayList<>(((ListDataProvider<Serotype>) section.serotypeField().getDataProvider()).getItems());
	}

	private MumpsSectionComponent activate() {
		MumpsSectionComponent section = new MumpsSectionComponent();
		section.initialize(fieldGroup, eventBus, config, Disease.MUMPS);
		section.setDto(pathogenTest);
		return section;
	}
}
