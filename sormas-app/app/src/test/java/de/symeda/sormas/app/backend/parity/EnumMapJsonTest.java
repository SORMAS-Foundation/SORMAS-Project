package de.symeda.sormas.app.backend.parity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;

import de.symeda.sormas.api.caze.ReinfectionDetail;
import de.symeda.sormas.app.backend.caze.Case;

public class EnumMapJsonTest {

	private static Map<ReinfectionDetail, Boolean> firstThree(boolean reversed) {
		ReinfectionDetail[] all = ReinfectionDetail.values();
		Map<ReinfectionDetail, Boolean> map = new LinkedHashMap<>();
		for (int i = 0; i < 3; i++) {
			map.put(all[reversed ? 2 - i : i], i % 2 == 0);
		}
		return map;
	}

	@Test
	public void reinfectionDetailsAreStoredByNameInAFixedOrder() {
		Case a = new Case();
		Case b = new Case();
		a.setReinfectionDetails(firstThree(false));
		b.setReinfectionDetails(firstThree(true));

		assertEquals(a.getReinfectionDetailsJson(), b.getReinfectionDetailsJson());
		assertTrue(a.getReinfectionDetailsJson(), a.getReinfectionDetailsJson().contains("\"" + ReinfectionDetail.values()[0].name() + "\""));
	}

	@Test
	public void reinfectionDetailsReadBackFromTheStoredJson() {
		Case written = new Case();
		written.setReinfectionDetails(firstThree(false));

		Case read = new Case();
		read.setReinfectionDetailsJson(written.getReinfectionDetailsJson());

		assertEquals(written.getReinfectionDetails(), read.getReinfectionDetails());
	}
}
