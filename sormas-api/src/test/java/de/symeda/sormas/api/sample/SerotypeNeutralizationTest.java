package de.symeda.sormas.api.sample;

import static de.symeda.sormas.api.sample.Serotype.DENV_1;
import static de.symeda.sormas.api.sample.Serotype.DENV_2;
import static de.symeda.sormas.api.sample.Serotype.DENV_3;
import static de.symeda.sormas.api.sample.Serotype.DENV_4;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_A;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_B;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_C;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_D;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_F;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_G;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_H;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_I;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_J;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_K;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_L;
import static de.symeda.sormas.api.sample.Serotype.MUMPV_N;
import static de.symeda.sormas.api.sample.Serotype.OTHER;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1A;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1B;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1C;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1D;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1E;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1F;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1G;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1H;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1I;
import static de.symeda.sormas.api.sample.Serotype.RUBV_1J;
import static de.symeda.sormas.api.sample.Serotype.RUBV_2A;
import static de.symeda.sormas.api.sample.Serotype.RUBV_2B;
import static de.symeda.sormas.api.sample.Serotype.RUBV_2C;
import static de.symeda.sormas.api.sample.Serotype.RUBV_NA;
import static de.symeda.sormas.api.sample.Serotype.RUBV_UNK;
import static de.symeda.sormas.api.sample.Serotype.UNKNOWN;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.utils.Diseases.DiseasesConfiguration;

class SerotypeNeutralizationTest {

	@Test
	void mumpsOffersMumpvValuesThenUnknownAndOther() {
		assertThat(
			DiseasesConfiguration.getVisibleValues(Serotype.class, Disease.MUMPS),
			contains(MUMPV_A, MUMPV_B, MUMPV_C, MUMPV_D, MUMPV_F, MUMPV_G, MUMPV_H, MUMPV_I, MUMPV_J, MUMPV_K, MUMPV_L, MUMPV_N, UNKNOWN, OTHER));
	}

	@ParameterizedTest
	@EnumSource(value = Disease.class, names = {
		"RUBELLA",
		"CONGENITAL_RUBELLA" })
	void rubellaOffersRubvValuesThenUnknownAndOther(Disease disease) {
		assertThat(
			DiseasesConfiguration.getVisibleValues(Serotype.class, disease),
			contains(
				RUBV_1A,
				RUBV_1B,
				RUBV_1C,
				RUBV_1D,
				RUBV_1E,
				RUBV_1F,
				RUBV_1G,
				RUBV_1H,
				RUBV_1I,
				RUBV_1J,
				RUBV_2A,
				RUBV_2B,
				RUBV_2C,
				RUBV_NA,
				RUBV_UNK,
				UNKNOWN,
				OTHER));
	}

	@Test
	void dengueKeepsOnlyDenvValues() {
		assertThat(DiseasesConfiguration.getVisibleValues(Serotype.class, Disease.DENGUE), contains(DENV_1, DENV_2, DENV_3, DENV_4, UNKNOWN, OTHER));
	}

	@Test
	void captionsMatchTheIssueList() {
		assertEquals("MUMPV A", MUMPV_A.toString());
		assertEquals("1A", RUBV_1A.toString());
		assertEquals("NA", RUBV_NA.toString());
		assertEquals("UNK", RUBV_UNK.toString());
	}

	@Test
	void antibodyTitreIsAvailableForEveryDisease() {
		assertTrue(DiseasesConfiguration.isMissing(PathogenTestDto.class, PathogenTestDto.ANTIBODY_TITRE));
	}
}
