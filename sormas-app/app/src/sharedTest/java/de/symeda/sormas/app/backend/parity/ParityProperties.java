package de.symeda.sormas.app.backend.parity;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

public final class ParityProperties {

	// EntityDto/PseudonymizableDto bookkeeping, set by the sync itself
	public static final Set<String> DTO_PLUMBING =
		new HashSet<>(Arrays.asList("uuid", "creationDate", "changeDate", "pseudonymized", "inJurisdiction"));

	private ParityProperties() {
	}

	public static SortedMap<String, Method> writableDtoProperties(Class<?> dtoClass) {
		SortedMap<String, Method> setters = new TreeMap<>();
		for (Method method : dtoClass.getMethods()) {
			if (isSetter(method)) {
				String property = propertyName(method.getName(), 3);
				if (!DTO_PLUMBING.contains(property) && getter(dtoClass, property) != null) {
					setters.put(property, method);
				}
			}
		}
		return setters;
	}

	public static Set<String> entityProperties(Class<?> entityClass) {
		Set<String> properties = new HashSet<>();
		for (Method method : entityClass.getMethods()) {
			if (method.getParameterCount() == 0 && !Modifier.isStatic(method.getModifiers())) {
				if (method.getName().startsWith("get") && method.getName().length() > 3) {
					properties.add(propertyName(method.getName(), 3));
				} else if (method.getName().startsWith("is") && method.getName().length() > 2) {
					properties.add(propertyName(method.getName(), 2));
				}
			}
		}
		return properties;
	}

	public static SortedSet<String> missingInEntity(ParityArea area) {
		Set<String> entityProperties = entityProperties(area.entity);
		SortedSet<String> missing = new TreeSet<>();
		for (String property : writableDtoProperties(area.dto).keySet()) {
			if (!entityProperties.contains(area.entityProperty(property)) && !area.exclusions.containsKey(property)) {
				missing.add(property);
			}
		}
		return missing;
	}

	public static Method getter(Class<?> type, String property) {
		String suffix = Character.toUpperCase(property.charAt(0)) + property.substring(1);
		for (String prefix : new String[] {
			"get",
			"is" }) {
			try {
				return type.getMethod(prefix + suffix);
			} catch (NoSuchMethodException ignored) {
				// try the next prefix
			}
		}
		return null;
	}

	private static boolean isSetter(Method method) {
		return method.getName().startsWith("set")
			&& method.getName().length() > 3
			&& method.getParameterCount() == 1
			&& !Modifier.isStatic(method.getModifiers())
			&& method.getDeclaringClass() != Object.class;
	}

	private static String propertyName(String methodName, int prefixLength) {
		String name = methodName.substring(prefixLength);
		if (name.length() > 1 && Character.isUpperCase(name.charAt(1))) {
			return name;
		}
		return Character.toLowerCase(name.charAt(0)) + name.substring(1);
	}
}
