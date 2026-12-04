package de.symeda.sormas.app.backend.parity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;

import de.symeda.sormas.api.EntityDto;
import de.symeda.sormas.api.ReferenceDto;
import de.symeda.sormas.api.campaign.data.CampaignFormDataEntry;
import de.symeda.sormas.api.customizableenum.CustomizableEnum;
import de.symeda.sormas.api.utils.DataHelper;

public final class ParityValues {

	public static final Date DATE = new Date(1_700_000_000_000L);
	public static final String CUSTOMIZABLE_ENUM_VALUE = "PARITY";
	private static final Object NOT_FILLED = new Object();
	private static final int DEFAULT_COLUMN_LENGTH = 255;

	private final Map<Class<?>, String> referenceUuids;

	public ParityValues(Map<Class<?>, String> referenceUuids) {
		this.referenceUuids = referenceUuids;
	}

	public static <T extends EntityDto> T newDto(Class<T> dtoClass) {
		try {
			T dto = dtoClass.newInstance();
			dto.setUuid(DataHelper.createUuid());
			dto.setCreationDate(DATE);
			dto.setChangeDate(DATE);
			return dto;
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	public Map<String, Object> fill(EntityDto dto) {
		ParityArea area = ParityAreas.find(dto.getClass());
		Map<String, Object> filled = new LinkedHashMap<>();
		for (Map.Entry<String, Method> setter : ParityProperties.writableDtoProperties(dto.getClass()).entrySet()) {
			String property = setter.getKey();
			if (area != null && (area.knownGaps.containsKey(property) || area.exclusions.containsKey(property))) {
				continue;
			}
			Object value = valueFor(setter.getValue().getGenericParameterTypes()[0], property, area);
			if (value != NOT_FILLED) {
				invoke(setter.getValue(), dto, value);
				filled.put(property, value);
			}
		}
		return filled;
	}

	public Object valueFor(Type type, String property, ParityArea area) {
		Class<?> raw = rawClass(type);
		if (raw == String.class) {
			String value = "parity-" + property;
			return value.substring(0, Math.min(value.length(), columnLength(area, property)));
		}
		if (raw.isEnum()) {
			Object[] constants = raw.getEnumConstants();
			return constants[constants.length - 1];
		}
		if (raw == Boolean.class || raw == boolean.class) {
			return Boolean.TRUE;
		}
		if (raw == Integer.class || raw == int.class) {
			return 7;
		}
		if (raw == Float.class || raw == float.class) {
			return 7.5f;
		}
		if (raw == Double.class || raw == double.class) {
			return 7.5;
		}
		if (raw == Long.class || raw == long.class) {
			return 7L;
		}
		if (Date.class.isAssignableFrom(raw)) {
			return DATE;
		}
		if (List.class.isAssignableFrom(raw)) {
			return listOf(typeArgument(type, 0), property, area);
		}
		if (Collection.class.isAssignableFrom(raw)) {
			return setOf(typeArgument(type, 0), property, area);
		}
		if (Map.class.isAssignableFrom(raw)) {
			Map<Object, Object> map = new HashMap<>();
			map.put(single(typeArgument(type, 0), property, area), single(typeArgument(type, 1), property, area));
			return map;
		}
		if (EntityDto.class.isAssignableFrom(raw)) {
			EntityDto embedded = newDto(raw.asSubclass(EntityDto.class));
			if (referenceUuids.containsKey(raw)) {
				embedded.setUuid(referenceUuids.get(raw));
				return embedded;
			}
			if (ParityAreas.find(raw) == null) {
				throw new IllegalStateException(raw.getSimpleName() + " would only be compared by uuid: add a ParityArea");
			}
			fill(embedded);
			return embedded;
		}
		if (raw == CampaignFormDataEntry.class) {
			return new CampaignFormDataEntry("parity-id", "parity-" + property);
		}
		if (ReferenceDto.class.isAssignableFrom(raw)) {
			return reference(raw);
		}
		if (CustomizableEnum.class.isAssignableFrom(raw)) {
			return customizableEnum(raw);
		}
		throw new IllegalStateException("No parity value for " + type + " " + property);
	}

	private Object listOf(Type elementType, String property, ParityArea area) {
		Class<?> element = rawClass(elementType);
		if (EntityDto.class.isAssignableFrom(element) && ParityOwners.isRoutedThrough(element.asSubclass(EntityDto.class), property)) {
			return NOT_FILLED;
		}
		return new ArrayList<>(Collections.singletonList(valueFor(elementType, property, area)));
	}

	public static Object otherValue(Object value) {
		if (value instanceof String) {
			return "changed-" + ((String) value).substring(0, Math.max(0, ((String) value).length() - 8));
		}
		if (value instanceof Date) {
			return new Date(((Date) value).getTime() + 86_400_000L);
		}
		if (value instanceof Boolean) {
			return !(Boolean) value;
		}
		if (value instanceof Integer) {
			return (Integer) value + 1;
		}
		if (value instanceof Enum && ((Enum<?>) value).getDeclaringClass().getEnumConstants().length > 1) {
			return ((Enum<?>) value).getDeclaringClass().getEnumConstants()[0];
		}
		return null;
	}

	@SuppressWarnings({
		"unchecked",
		"rawtypes" })
	private Object setOf(Type elementType, String property, ParityArea area) {
		Class<?> element = rawClass(elementType);
		if (element.isEnum()) {
			return EnumSet.of((Enum) element.getEnumConstants()[0]);
		}
		return new HashSet<>(Collections.singletonList(single(elementType, property, area)));
	}

	private Object single(Type type, String property, ParityArea area) {
		Class<?> raw = rawClass(type);
		if (raw.isEnum()) {
			return raw.getEnumConstants()[0];
		}
		return valueFor(type, property, area);
	}

	public Object reference(Class<?> referenceClass) {
		String uuid = referenceUuids.get(referenceClass);
		if (uuid == null) {
			throw new IllegalStateException("No fixture row for " + referenceClass.getSimpleName());
		}
		try {
			ReferenceDto reference = (ReferenceDto) referenceClass.newInstance();
			reference.setUuid(uuid);
			return reference;
		} catch (InstantiationException e) {
			return referenceFromUuidConstructor(referenceClass, uuid);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	// Some references, like TravelEntryReferenceDto, only have a uuid constructor
	private static Object referenceFromUuidConstructor(Class<?> referenceClass, String uuid) {
		try {
			return referenceClass.getConstructor(String.class).newInstance(uuid);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private static Object customizableEnum(Class<?> enumClass) {
		try {
			CustomizableEnum value = (CustomizableEnum) enumClass.newInstance();
			value.setValue(CUSTOMIZABLE_ENUM_VALUE);
			return value;
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private static int columnLength(ParityArea area, String property) {
		if (area == null) {
			return DEFAULT_COLUMN_LENGTH;
		}
		String entityProperty = area.entityProperty(property);
		for (Class<?> type = area.entity; type != null; type = type.getSuperclass()) {
			try {
				Field field = type.getDeclaredField(entityProperty);
				Column column = field.getAnnotation(Column.class);
				return column != null ? column.length() : DEFAULT_COLUMN_LENGTH;
			} catch (NoSuchFieldException ignored) {
				// look further up the hierarchy
			}
		}
		return DEFAULT_COLUMN_LENGTH;
	}

	private static Class<?> rawClass(Type type) {
		if (type instanceof ParameterizedType) {
			return (Class<?>) ((ParameterizedType) type).getRawType();
		}
		return (Class<?>) type;
	}

	private static Type typeArgument(Type type, int index) {
		return ((ParameterizedType) type).getActualTypeArguments()[index];
	}

	private static void invoke(Method setter, Object target, Object value) {
		try {
			setter.invoke(target, value);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(setter.getName(), e);
		}
	}
}
