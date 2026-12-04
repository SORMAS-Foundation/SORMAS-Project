package de.symeda.sormas.ui.samples;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseReferenceDto;
import de.symeda.sormas.api.sample.GenoType;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.sample.Serotype;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.ui.AbstractUiBeanTest;

class PathogenTestFormLoadTest extends AbstractUiBeanTest {

	@Test
	void mumpsNeutralizationKeepsItsSerotypeOnAMeaslesForm() {
		PathogenTestDto test = savedTest(Disease.MUMPS, PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.NOT_APPLICABLE);
		test.setSerotype(Serotype.MUMPV_C);

		loadOnForm(Disease.MEASLES, test);

		assertEquals(Serotype.MUMPV_C, test.getSerotype());
		assertEquals(PathogenTestResultType.POSITIVE, test.getTestResult());
	}

	@Test
	void rubellaGenotypingKeepsItsGenotypeOnAMeaslesForm() {
		PathogenTestDto test = savedTest(Disease.RUBELLA, PathogenTestType.GENOTYPING, PathogenTestResultType.POSITIVE);
		test.setGenoType(GenoType.GENOTYPE_1A);

		loadOnForm(Disease.MEASLES, test);

		assertEquals(GenoType.GENOTYPE_1A, test.getGenoType());
		assertEquals(PathogenTestResultType.POSITIVE, test.getTestResult());
	}

	private void loadOnForm(Disease formDisease, PathogenTestDto test) {
		mockCurrentUiWithFullDataAccess();
		SampleDto sample = SampleDto.build(new UserReferenceDto(DataHelper.createUuid()), new CaseReferenceDto(DataHelper.createUuid()));
		PathogenTestForm form = new PathogenTestForm(sample, false, 0, false, true, formDisease);
		form.setValue(test);
	}

	private static PathogenTestDto savedTest(Disease testedDisease, PathogenTestType type, PathogenTestResultType result) {
		PathogenTestDto test = PathogenTestDto.build(SampleDto.build(new UserReferenceDto(DataHelper.createUuid()), new CaseReferenceDto(DataHelper.createUuid())).toReference(), null);
		test.setTestedDisease(testedDisease);
		test.setTestType(type);
		test.setTestResult(result);
		return test;
	}
}
