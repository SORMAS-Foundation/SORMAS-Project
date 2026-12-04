package de.symeda.sormas.ui.samples.diseasesection;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.vaadin.data.provider.ListDataProvider;
import com.vaadin.v7.data.fieldgroup.BeanFieldGroup;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.sample.AvidityInterpretation;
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

class RubellaSectionComponentTest extends AbstractUiBeanTest {

	private PathogenTestDto pathogenTest;
	private BeanFieldGroup<PathogenTestDto> fieldGroup;
	private FormEventBus eventBus;
	private PathogenTestFormConfig config;

	@BeforeEach
	void setUpForm() {
		pathogenTest = PathogenTestDto.build(new SampleReferenceDto(DataHelper.createUuid()), null);
		fieldGroup = new BeanFieldGroup<>(PathogenTestDto.class);
		fieldGroup.setItemDataSource(pathogenTest);
		eventBus = new FormEventBus();
		config = PathogenTestFormConfig.fromCurrentConfig();
	}

	@Test
	void positiveGenotypingShowsSequenceId() {
		RubellaSectionComponent section = activate(Disease.RUBELLA);

		selectTest(PathogenTestType.GENOTYPING, PathogenTestResultType.POSITIVE);

		assertTrue(section.sequenceIdField().isVisible());
	}

	@Test
	void congenitalRubellaAlsoShowsSequenceId() {
		RubellaSectionComponent section = activate(Disease.CONGENITAL_RUBELLA);

		selectTest(PathogenTestType.GENOTYPING, PathogenTestResultType.POSITIVE);

		assertTrue(section.sequenceIdField().isVisible());
	}

	@Test
	void leavingGenotypingClearsSequenceId() {
		pathogenTest.setSequenceId("RVs/Luxembourg.LUX/1.26");
		activate(Disease.RUBELLA);
		selectTest(PathogenTestType.GENOTYPING, PathogenTestResultType.POSITIVE);

		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.IGM_SERUM_ANTIBODY));

		assertTrue(StringUtils.isEmpty(pathogenTest.getSequenceId()));
	}

	@Test
	void positiveIggShowsAvidityPerformedOnly() {
		RubellaSectionComponent section = activate(Disease.RUBELLA);

		selectTest(PathogenTestType.IGG_SERUM_ANTIBODY, PathogenTestResultType.POSITIVE);

		assertTrue(section.avidityPerformedField().isVisible());
		assertFalse(section.avidityIndexField().isVisible());
		assertFalse(section.avidityInterpretationField().isVisible());
	}

	@Test
	void tickingAvidityPerformedRevealsIndexAndInterpretation() {
		RubellaSectionComponent section = activate(Disease.CONGENITAL_RUBELLA);
		selectTest(PathogenTestType.IGG_SERUM_ANTIBODY, PathogenTestResultType.POSITIVE);

		section.avidityPerformedField().setValue(true);

		assertTrue(section.avidityIndexField().isVisible());
		assertTrue(section.avidityInterpretationField().isVisible());
	}

	@Test
	void negativeIggClearsAvidity() {
		pathogenTest.setAvidityPerformed(true);
		pathogenTest.setAvidityIndex(42.5f);
		pathogenTest.setAvidityInterpretation(AvidityInterpretation.HIGH);
		activate(Disease.RUBELLA);
		selectTest(PathogenTestType.IGG_SERUM_ANTIBODY, PathogenTestResultType.POSITIVE);

		eventBus.fire(new TestResultChangedEvent(PathogenTestResultType.NEGATIVE));

		assertNotEquals(Boolean.TRUE, pathogenTest.getAvidityPerformed());
		assertNull(pathogenTest.getAvidityIndex());
		assertNull(pathogenTest.getAvidityInterpretation());
	}

	@Test
	void avidityHiddenForIgm() {
		RubellaSectionComponent section = activate(Disease.RUBELLA);

		selectTest(PathogenTestType.IGM_SERUM_ANTIBODY, PathogenTestResultType.POSITIVE);

		assertFalse(section.avidityPerformedField().isVisible());
	}

	@Test
	void positiveNeutralizationShowsSerotypeNotGenotype() {
		RubellaSectionComponent section = activate(Disease.RUBELLA);

		selectTest(PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE);

		assertTrue(section.serotypeField().isVisible());
		assertFalse(section.genoTypeField().isVisible());
	}

	@ParameterizedTest
	@EnumSource(value = Disease.class, names = {
		"RUBELLA",
		"CONGENITAL_RUBELLA" })
	void serotypeOffersRubvValuesThenUnknownAndOther(Disease disease) {
		RubellaSectionComponent section = activate(disease);

		selectTest(PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE);

		assertThat(
			items(section),
			containsInAnyOrder(
				Serotype.RUBV_1A,
				Serotype.RUBV_1B,
				Serotype.RUBV_1C,
				Serotype.RUBV_1D,
				Serotype.RUBV_1E,
				Serotype.RUBV_1F,
				Serotype.RUBV_1G,
				Serotype.RUBV_1H,
				Serotype.RUBV_1I,
				Serotype.RUBV_1J,
				Serotype.RUBV_2A,
				Serotype.RUBV_2B,
				Serotype.RUBV_2C,
				Serotype.RUBV_NA,
				Serotype.RUBV_UNK,
				Serotype.UNKNOWN,
				Serotype.OTHER));
	}

	@Test
	void otherRevealsSerotypeText() {
		RubellaSectionComponent section = activate(Disease.RUBELLA);
		selectTest(PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE);

		section.serotypeField().setValue(Serotype.OTHER);
		assertTrue(section.serotypeTextField().isVisible());
		assertTrue(section.serotypeTextField().getParent().isVisible());

		section.serotypeField().setValue(Serotype.RUBV_1A);
		assertFalse(section.serotypeTextField().isVisible());
		assertTrue(section.serotypeTextField().getParent().isVisible());
	}

	@Test
	void switchingToGenotypingClearsSerotype() {
		RubellaSectionComponent section = activate(Disease.RUBELLA);
		selectTest(PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE);
		section.serotypeField().setValue(Serotype.OTHER);
		section.serotypeTextField().setValue("text");

		selectTest(PathogenTestType.GENOTYPING, PathogenTestResultType.POSITIVE);

		assertNull(pathogenTest.getSerotype());
		assertTrue(StringUtils.isEmpty(pathogenTest.getSerotypeText()));
		assertFalse(section.serotypeField().isVisible());
		assertFalse(section.serotypeTextField().isVisible());
		assertFalse(section.serotypeTextField().getParent().isVisible());
		assertTrue(section.genoTypeField().isVisible());
	}

	@Test
	void savedNeutralizationSerotypeSurvivesLoad() {
		pathogenTest.setTestType(PathogenTestType.NEUTRALIZING_ANTIBODIES);
		pathogenTest.setTestResult(PathogenTestResultType.POSITIVE);
		pathogenTest.setSerotype(Serotype.OTHER);
		pathogenTest.setSerotypeText("2B-like");
		RubellaSectionComponent section = new RubellaSectionComponent();
		section.initialize(fieldGroup, eventBus, config, Disease.RUBELLA);

		selectTest(PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE);
		section.setDto(pathogenTest);

		assertTrue(section.serotypeField().isVisible());
		assertEquals(Serotype.OTHER, section.serotypeField().getValue());
		assertTrue(section.serotypeTextField().isVisible());
		assertEquals("2B-like", section.serotypeTextField().getValue());
	}

	@Test
	void neutralizationHidesAvidity() {
		RubellaSectionComponent section = activate(Disease.RUBELLA);

		selectTest(PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE);

		assertFalse(section.avidityPerformedField().isVisible());
	}

	@SuppressWarnings("unchecked")
	private static List<Serotype> items(RubellaSectionComponent section) {
		return new ArrayList<>(((ListDataProvider<Serotype>) section.serotypeField().getDataProvider()).getItems());
	}

	private void selectTest(PathogenTestType testType, PathogenTestResultType result) {
		eventBus.fire(new TestTypeChangedEvent(testType));
		eventBus.fire(new TestResultChangedEvent(result));
	}

	private RubellaSectionComponent activate(Disease disease) {
		RubellaSectionComponent section = new RubellaSectionComponent();
		section.initialize(fieldGroup, eventBus, config, disease);
		section.setDto(pathogenTest);
		return section;
	}
}
