package de.symeda.sormas.app.backend.parity;

import static org.junit.Assert.assertEquals;

import java.util.LinkedHashSet;
import java.util.Set;

import org.junit.Test;

import de.symeda.sormas.api.exposure.ExposureContactFactor;
import de.symeda.sormas.api.exposure.ExposureProtectiveMeasure;
import de.symeda.sormas.api.exposure.ExposureSubSetting;
import de.symeda.sormas.api.exposure.InfectionSource;
import de.symeda.sormas.api.symptoms.syphilis.SyphilisInfectionSite;
import de.symeda.sormas.app.backend.epidata.EpiData;
import de.symeda.sormas.app.backend.exposure.Exposure;
import de.symeda.sormas.app.backend.symptoms.Symptoms;

public class EnumSetJsonOrderTest {

	private static <T> Set<T> inOrder(T[] values, boolean reversed) {
		Set<T> set = new LinkedHashSet<>();
		for (int i = 0; i < values.length; i++) {
			set.add(values[reversed ? values.length - 1 - i : i]);
		}
		return set;
	}

	private static <T extends Enum<T>> T[] firstThree(T[] all) {
		return java.util.Arrays.copyOf(all, 3);
	}

	@Test
	public void exposureSetsSerializeInTheSameOrder() {
		Exposure a = new Exposure();
		Exposure b = new Exposure();
		a.setSubSettings(inOrder(firstThree(ExposureSubSetting.values()), false));
		b.setSubSettings(inOrder(firstThree(ExposureSubSetting.values()), true));
		a.setContactFactors(inOrder(firstThree(ExposureContactFactor.values()), false));
		b.setContactFactors(inOrder(firstThree(ExposureContactFactor.values()), true));
		a.setProtectiveMeasures(inOrder(firstThree(ExposureProtectiveMeasure.values()), false));
		b.setProtectiveMeasures(inOrder(firstThree(ExposureProtectiveMeasure.values()), true));

		assertEquals(a.getSubSettingsJson(), b.getSubSettingsJson());
		assertEquals(a.getContactFactorsJson(), b.getContactFactorsJson());
		assertEquals(a.getProtectiveMeasuresJson(), b.getProtectiveMeasuresJson());
	}

	@Test
	public void epiDataAndSymptomsSetsSerializeInTheSameOrder() {
		EpiData a = new EpiData();
		EpiData b = new EpiData();
		a.setInfectionSource(inOrder(firstThree(InfectionSource.values()), false));
		b.setInfectionSource(inOrder(firstThree(InfectionSource.values()), true));
		assertEquals(a.getInfectionSourceJson(), b.getInfectionSourceJson());

		Symptoms s1 = new Symptoms();
		Symptoms s2 = new Symptoms();
		s1.setSyphilisInfectionSites(inOrder(firstThree(SyphilisInfectionSite.values()), false));
		s2.setSyphilisInfectionSites(inOrder(firstThree(SyphilisInfectionSite.values()), true));
		assertEquals(s1.getSyphilisInfectionSitesJson(), s2.getSyphilisInfectionSitesJson());
	}
}
