package de.symeda.sormas.app.backend.parity;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import de.symeda.sormas.api.EntityDto;
import de.symeda.sormas.app.TestHelper;
import de.symeda.sormas.app.backend.common.EmbeddedAdo;

@RunWith(Parameterized.class)
public class DtoRoundTripParityTest {

	@Parameterized.Parameter
	public ParityArea area;

	private ParityValues values;

	@Parameterized.Parameters(name = "{0}")
	public static Collection<ParityArea> areas() {
		return ParityAreas.ALL;
	}

	@Before
	public void createReferencedRows() throws Exception {
		TestHelper.initTestEnvironment(false);
		values = new ParityValues(ParityFixtures.createReferencedRows());
	}

	@Test
	public void everyMappedPropertySurvivesARoundTrip() throws Exception {
		Trip trip = filledTrip();
		assertNoNewGaps(trip.mismatches());

		String changed = trip.changeOneValue();
		trip.pullAgain();

		if (changed != null) {
			assertTrue(changed, same(area.dto, changed, trip.expected.get(changed), ParityOwners.read(trip.back, changed)));
		}
		assertNoNewGaps(trip.mismatches());
	}

	@Test
	public void nullsAndEmptiesSurviveARoundTrip() throws Exception {
		assertNoNewGaps(nullTrip().mismatches());
	}

	@Test
	public void knownRoundTripGapsStillFail() throws Exception {
		Set<String> failing = new HashSet<>(filledTrip().mismatches().keySet());
		failing.addAll(nullTrip().mismatches().keySet());

		Set<String> nowSurviving = new TreeSet<>(area.knownRoundTripGaps.keySet());
		nowSurviving.removeAll(failing);
		assertTrue("Remove from knownRoundTripGaps: " + nowSurviving, nowSurviving.isEmpty());
	}

	private void assertNoNewGaps(Map<String, String> mismatches) {
		Map<String, String> newGaps = new TreeMap<>(mismatches);
		newGaps.keySet().removeAll(area.knownRoundTripGaps.keySet());
		assertTrue(area + " lost " + newGaps.size() + ": " + newGaps, newGaps.isEmpty());
	}

	private Trip filledTrip() throws Exception {
		Class<? extends EntityDto> ownerClass = ParityOwners.ownerOf(area.dto);
		EntityDto owner = ParityValues.newDto(ownerClass);
		Map<String, Object> ownerValues = values.fill(owner);
		List<String> path = ParityOwners.pathTo(area.dto);
		if (path.isEmpty()) {
			return new Trip(owner, path, owner, ownerValues, false);
		}
		EntityDto part = ParityValues.newDto(area.dto);
		Map<String, Object> partValues = values.fill(part);
		ParityOwners.placeAt(owner, path, part);
		return new Trip(owner, path, part, partValues, false);
	}

	private Trip nullTrip() throws Exception {
		Class<? extends EntityDto> ownerClass = ParityOwners.ownerOf(area.dto);
		EntityDto owner = ParityValues.newDto(ownerClass);
		ParityArea ownerArea = ParityAreas.find(ownerClass);
		Map<String, Method> ownerSetters = ParityProperties.writableDtoProperties(ownerClass);
		for (String required : ParityFixtures.requiredProperties(ownerClass)) {
			Method setter = ownerSetters.get(required);
			setter.invoke(owner, values.valueFor(setter.getGenericParameterTypes()[0], required, ownerArea));
		}
		List<String> path = ParityOwners.pathTo(area.dto);
		EntityDto part = owner;
		if (!path.isEmpty()) {
			part = ParityValues.newDto(area.dto);
			ParityOwners.placeAt(owner, path, part);
		}
		Map<String, Object> expected = new LinkedHashMap<>();
		for (String property : ParityProperties.writableDtoProperties(area.dto).keySet()) {
			if (!area.knownGaps.containsKey(property) && !area.exclusions.containsKey(property)) {
				expected.put(property, ParityOwners.read(part, property));
			}
		}
		return new Trip(owner, path, part, expected, isNullable(area));
	}

	private final class Trip {

		private final EntityDto owner;
		private final List<String> path;
		private final EntityDto part;
		private final Map<String, Object> expected;
		private final boolean emptyMayBeAbsent;
		private EntityDto back;

		private Trip(EntityDto owner, List<String> path, EntityDto part, Map<String, Object> expected, boolean emptyMayBeAbsent)
			throws Exception {
			this.owner = owner;
			this.path = path;
			this.part = part;
			this.expected = expected;
			this.emptyMayBeAbsent = emptyMayBeAbsent;
			pullAgain();
		}

		private void pullAgain() throws Exception {
			back = ParityOwners.pullAndReadPart(owner, area.dto, path);
			if (back == null && emptyMayBeAbsent) {
				back = ParityValues.newDto(area.dto);
			}
			assertNotNull(area + " was not read back", back);
		}

		private Map<String, String> mismatches() {
			Map<String, String> mismatches = new HashMap<>();
			for (Map.Entry<String, Object> property : expected.entrySet()) {
				Object actual = ParityOwners.read(back, property.getKey());
				if (!same(area.dto, property.getKey(), property.getValue(), actual)) {
					mismatches.put(property.getKey(), property.getValue() + " -> " + actual);
				}
			}
			return mismatches;
		}

		private String changeOneValue() throws Exception {
			for (Map.Entry<String, Object> property : expected.entrySet()) {
				Object other = ParityValues.otherValue(property.getValue());
				if (other != null && !area.knownRoundTripGaps.containsKey(property.getKey())) {
					ParityProperties.writableDtoProperties(part.getClass()).get(property.getKey()).invoke(part, other);
					expected.put(property.getKey(), other);
					owner.setChangeDate(new Date(owner.getChangeDate().getTime() + 1000));
					part.setChangeDate(new Date(part.getChangeDate().getTime() + 1000));
					return property.getKey();
				}
			}
			return null;
		}
	}

	// A nullable embedded part without data is stored as no row at all
	private static boolean isNullable(ParityArea area) {
		EmbeddedAdo embedded = area.entity.getAnnotation(EmbeddedAdo.class);
		return embedded != null && embedded.nullable();
	}

	// The app stores a list of embedded ADOs as rows, so none and empty look alike
	private static boolean same(Class<?> dto, String property, Object expected, Object actual) {
		if (isNullOrEmpty(expected) && isNullOrEmpty(actual) && holdsEmbeddedAdos(dto, property)) {
			return true;
		}
		return same(expected, actual);
	}

	private static boolean holdsEmbeddedAdos(Class<?> dto, String property) {
		Type type = ParityProperties.writableDtoProperties(dto).get(property).getGenericParameterTypes()[0];
		if (!(type instanceof ParameterizedType) || !Collection.class.isAssignableFrom((Class<?>) ((ParameterizedType) type).getRawType())) {
			return false;
		}
		Type element = ((ParameterizedType) type).getActualTypeArguments()[0];
		return element instanceof Class && EntityDto.class.isAssignableFrom((Class<?>) element);
	}

	private static boolean same(Object expected, Object actual) {
		if (expected == null || actual == null) {
			return expected == actual;
		}
		if (expected instanceof Date && actual instanceof Date) {
			return ((Date) expected).getTime() == ((Date) actual).getTime();
		}
		if (expected instanceof List && actual instanceof List) {
			return sameElements((List<?>) expected, (List<?>) actual);
		}
		if (expected instanceof Collection && actual instanceof Collection) {
			return new HashSet<>((Collection<?>) expected).equals(new HashSet<>((Collection<?>) actual));
		}
		return Objects.equals(expected, actual);
	}

	private static boolean sameElements(List<?> expected, List<?> actual) {
		if (expected.size() != actual.size()) {
			return false;
		}
		for (int i = 0; i < expected.size(); i++) {
			Object expectedElement = expected.get(i);
			boolean same = expectedElement instanceof EntityDto
				? sameContent((EntityDto) expectedElement, actual.get(i))
				: same(expectedElement, actual.get(i));
			if (!same) {
				return false;
			}
		}
		return true;
	}

	private static boolean sameContent(EntityDto expected, Object actual) {
		if (!expected.equals(actual)) {
			return false;
		}
		ParityArea elementArea = ParityAreas.find(expected.getClass());
		for (String property : ParityProperties.writableDtoProperties(expected.getClass()).keySet()) {
			boolean skipped = elementArea.knownGaps.containsKey(property)
				|| elementArea.exclusions.containsKey(property)
				|| elementArea.knownRoundTripGaps.containsKey(property);
			if (!skipped && !same(expected.getClass(), property, ParityOwners.read(expected, property), ParityOwners.read(actual, property))) {
				return false;
			}
		}
		return true;
	}

	private static boolean isNullOrEmpty(Object value) {
		return value == null
			|| value instanceof Collection && ((Collection<?>) value).isEmpty()
			|| value instanceof Map && ((Map<?, ?>) value).isEmpty();
	}
}
