package de.symeda.sormas.app.backend.parity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import de.symeda.sormas.api.EntityDto;
import de.symeda.sormas.app.backend.common.AbstractDomainObject;

public final class ParityArea {

	public static final String SERVER_IGNORES_IT = "server ignores it on save";
	public static final String PARENT_LINK_SET_BY_OWNER = "parent link set by owner";
	public static final String NO_APP_MODULE = "no app module";
	public static final String SERVER_KEEPS_IT_WHEN_APP_SENDS_NONE = "server keeps it when the app sends none";
	public static final List<String> EXCLUSION_REASONS =
		Arrays.asList(SERVER_IGNORES_IT, PARENT_LINK_SET_BY_OWNER, NO_APP_MODULE, SERVER_KEEPS_IT_WHEN_APP_SENDS_NONE);

	public final Class<? extends EntityDto> dto;
	public final Class<? extends AbstractDomainObject> entity;
	public final Map<String, String> knownGaps;
	public final Map<String, String> knownRoundTripGaps;
	public final Map<String, String> exclusions;
	public final Map<String, String> entityNames;

	private ParityArea(Builder builder) {
		dto = builder.dto;
		entity = builder.entity;
		knownGaps = Collections.unmodifiableMap(builder.knownGaps);
		knownRoundTripGaps = Collections.unmodifiableMap(builder.knownRoundTripGaps);
		exclusions = Collections.unmodifiableMap(builder.exclusions);
		entityNames = Collections.unmodifiableMap(builder.entityNames);
	}

	public static Builder area(Class<? extends EntityDto> dto, Class<? extends AbstractDomainObject> entity) {
		return new Builder(dto, entity);
	}

	public String entityProperty(String dtoProperty) {
		return entityNames.getOrDefault(dtoProperty, dtoProperty);
	}

	@Override
	public String toString() {
		return dto.getSimpleName();
	}

	public static final class Builder {

		private final Class<? extends EntityDto> dto;
		private final Class<? extends AbstractDomainObject> entity;
		private final Map<String, String> knownGaps = new TreeMap<>();
		private final Map<String, String> knownRoundTripGaps = new TreeMap<>();
		private final Map<String, String> exclusions = new TreeMap<>();
		private final Map<String, String> entityNames = new TreeMap<>();

		private Builder(Class<? extends EntityDto> dto, Class<? extends AbstractDomainObject> entity) {
			this.dto = dto;
			this.entity = entity;
		}

		public Builder gaps(String closingTask, String... properties) {
			for (String property : properties) {
				knownGaps.put(property, closingTask);
			}
			return this;
		}

		public Builder roundTripGap(String property, String symptom) {
			knownRoundTripGaps.put(property, "pre-existing: " + symptom);
			return this;
		}

		public Builder exclude(String property, String reason) {
			exclusions.put(property, reason);
			return this;
		}

		public Builder storedAs(String dtoProperty, String entityProperty) {
			entityNames.put(dtoProperty, entityProperty);
			return this;
		}

		public ParityArea build() {
			return new ParityArea(this);
		}
	}
}
