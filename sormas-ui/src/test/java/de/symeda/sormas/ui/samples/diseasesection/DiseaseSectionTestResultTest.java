package de.symeda.sormas.ui.samples.diseasesection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.vaadin.v7.data.fieldgroup.BeanFieldGroup;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.ResultValueType;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.Diseases;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.samples.components.TestResultComponent;
import de.symeda.sormas.ui.samples.events.TestTypeChangedEvent;
import de.symeda.sormas.ui.utils.FormEventBus;

class DiseaseSectionTestResultTest extends AbstractUiBeanTest {

	@Test
	void rsvWholeGenomeSequencingIsPositive() {
		assertEquals(PathogenTestResultType.POSITIVE, resultAfterSelecting(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, PathogenTestType.WHOLE_GENOME_SEQUENCING));
	}

	@Test
	void rsvSangerSequencingIsNotApplicable() {
		assertEquals(PathogenTestResultType.NOT_APPLICABLE, resultAfterSelecting(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, PathogenTestType.SANGER_SEQUENCING));
	}

	@Test
	void syphilisWesternBlotIsNotApplicable() {
		assertEquals(PathogenTestResultType.NOT_APPLICABLE, resultAfterSelecting(Disease.SYPHILIS, PathogenTestType.WESTERN_BLOT));
	}

	@Test
	void everyMethodWithoutPositiveNegativeGetsASaveableResult() {
		List<String> unsaveable = new ArrayList<>();
		for (Disease disease : Disease.values()) {
			for (PathogenTestType testType : Diseases.DiseasesConfiguration.getVisibleValues(PathogenTestType.class, disease)) {
				if (!PathogenTestType.getResultValueTypes(testType).contains(ResultValueType.QUALITATIVE)
					&& resultAfterSelecting(disease, testType) == null) {
					unsaveable.add(disease + " / " + testType);
				}
			}
		}

		assertTrue(unsaveable.isEmpty(), "Hidden result selector left empty for: " + unsaveable);
	}

	@Test
	void everyDiseaseOfferingNeutralizationGetsPositive() {
		List<String> notPositive = new ArrayList<>();
		for (Disease disease : Disease.values()) {
			if (Diseases.DiseasesConfiguration.getVisibleValues(PathogenTestType.class, disease).contains(PathogenTestType.NEUTRALIZING_ANTIBODIES)
				&& resultAfterSelecting(disease, PathogenTestType.NEUTRALIZING_ANTIBODIES) != PathogenTestResultType.POSITIVE) {
				notPositive.add(disease.name());
			}
		}
		assertTrue(notPositive.isEmpty(), "Neutralization not Positive for: " + notPositive);
	}

	@Test
	void savedNotApplicableNeutralizationLoadsAsPositive() {
		assertEquals(
			PathogenTestResultType.POSITIVE,
			resultAfterLoading(Disease.MUMPS, PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.NOT_APPLICABLE));
	}

	@Test
	void savedNotApplicableSequencingStaysNotApplicable() {
		assertEquals(
			PathogenTestResultType.NOT_APPLICABLE,
			resultAfterLoading(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, PathogenTestType.SANGER_SEQUENCING, PathogenTestResultType.NOT_APPLICABLE));
	}

	private PathogenTestResultType resultAfterLoading(Disease disease, PathogenTestType testType, PathogenTestResultType stored) {
		PathogenTestDto saved = PathogenTestDto.build(new SampleReferenceDto(DataHelper.createUuid()), null);
		saved.setTestedDisease(disease);
		saved.setTestType(testType);
		saved.setTestResult(stored);
		new TestResultComponent(new FormEventBus(), false, disease, true).setDto(saved);
		return saved.getTestResult();
	}

	private PathogenTestResultType resultAfterSelecting(Disease disease, PathogenTestType testType) {
		PathogenTestDto pathogenTest = PathogenTestDto.build(new SampleReferenceDto(DataHelper.createUuid()), null);
		pathogenTest.setTestResult(PathogenTestResultType.PENDING);
		BeanFieldGroup<PathogenTestDto> fieldGroup = new BeanFieldGroup<>(PathogenTestDto.class);
		fieldGroup.setItemDataSource(pathogenTest);
		FormEventBus eventBus = new FormEventBus();

		TestResultComponent resultComponent = new TestResultComponent(eventBus, false, disease, true);
		resultComponent.setDto(pathogenTest);
		AbstractDiseaseSectionComponent section = DiseaseSectionFactory.forDisease(disease);
		section.initialize(fieldGroup, eventBus, PathogenTestFormConfig.fromCurrentConfig(), disease);
		section.setDto(pathogenTest);

		// Picking a test category resets the type first, which clears the preset result.
		eventBus.fire(new TestTypeChangedEvent(null));
		eventBus.fire(new TestTypeChangedEvent(testType));
		return pathogenTest.getTestResult();
	}
}
