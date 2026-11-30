package de.symeda.sormas.app.backend.parity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

@RunWith(Parameterized.class)
public class DtoEntityParityTest {

	@Parameterized.Parameter
	public ParityArea area;

	@Parameterized.Parameters(name = "{0}")
	public static Collection<ParityArea> areas() {
		return ParityAreas.ALL;
	}

	@Test
	public void everyDtoPropertyHasAnEntityProperty() {
		assertEquals(
			area + " has server fields the app does not store: run python3 -I sormas-app/tools/parity/generate.py " + area.dto.getSimpleName()
				+ " to add them, or exclude a field the server ignores",
			new TreeSet<>(area.knownGaps.keySet()),
			ParityProperties.missingInEntity(area));
	}

	@Test
	public void noKnownGapsRemain() {
		assertTrue("knownGaps " + area.knownGaps, area.knownGaps.isEmpty());
		assertTrue("knownRoundTripGaps " + area.knownRoundTripGaps, area.knownRoundTripGaps.isEmpty());
	}

	@Test
	public void exclusionsHaveReasons() {
		for (Map.Entry<String, String> exclusion : area.exclusions.entrySet()) {
			assertTrue(exclusion.getKey() + ": " + exclusion.getValue(), ParityArea.EXCLUSION_REASONS.contains(exclusion.getValue()));
		}
	}

	@Test
	public void ratchetEntriesAreDtoPropertiesListedOnce() {
		Set<String> dtoProperties = ParityProperties.writableDtoProperties(area.dto).keySet();
		List<String> entries = new ArrayList<>();
		entries.addAll(area.knownGaps.keySet());
		entries.addAll(area.knownRoundTripGaps.keySet());
		entries.addAll(area.exclusions.keySet());
		entries.addAll(area.entityNames.keySet());

		assertEquals(new TreeSet<>(entries).size(), entries.size());
		assertTrue(entries.toString(), dtoProperties.containsAll(entries));
	}

	@Test
	public void roundTripGapsHaveAnEntityProperty() {
		Set<String> entityProperties = ParityProperties.entityProperties(area.entity);
		for (String property : area.knownRoundTripGaps.keySet()) {
			assertTrue(property, entityProperties.contains(area.entityProperty(property)));
		}
	}
}
