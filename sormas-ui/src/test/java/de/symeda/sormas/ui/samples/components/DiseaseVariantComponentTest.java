package de.symeda.sormas.ui.samples.components;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;

class DiseaseVariantComponentTest {

	@Test
	void rsvPositiveNeutralizationShowsSubtype() {
		assertTrue(
			DiseaseVariantComponent
				.showsVariant(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE, true));
	}

	@Test
	void influenzaPositiveNeutralizationShowsSubtype() {
		assertTrue(
			DiseaseVariantComponent
				.showsVariant(Disease.INFLUENZA, PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE, true));
	}

	@Test
	void rsvPcrStillShowsSubtype() {
		assertTrue(
			DiseaseVariantComponent
				.showsVariant(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, PathogenTestType.PCR_RT_PCR, PathogenTestResultType.POSITIVE, true));
	}

	@Test
	void pendingNeutralizationHidesSubtype() {
		assertFalse(
			DiseaseVariantComponent
				.showsVariant(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.PENDING, true));
	}

	@Test
	void noVariantsHidesSubtype() {
		assertFalse(
			DiseaseVariantComponent
				.showsVariant(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, PathogenTestType.NEUTRALIZING_ANTIBODIES, PathogenTestResultType.POSITIVE, false));
	}
}
