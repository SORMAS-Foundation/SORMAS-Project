package de.symeda.sormas.app.symptoms;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.api.symptoms.SymptomsHelper;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.app.backend.symptoms.Symptoms;

public final class SymptomStateReader {

	private static final Map<String, Method> GETTERS = buildGetters();

	private SymptomStateReader() {
	}

	public static SymptomState read(Symptoms symptoms, String symptomPropertyId) {
		Method getter = GETTERS.get(symptomPropertyId);
		if (getter == null) {
			return null;
		}
		try {
			return (SymptomState) getter.invoke(symptoms);
		} catch (IllegalAccessException | InvocationTargetException e) {
			throw new RuntimeException(e);
		}
	}

	public static List<String> propertyIdsMissingInApp() {
		return SymptomsHelper.getSymptomPropertyIds().stream().filter(id -> !GETTERS.containsKey(id)).sorted().collect(Collectors.toList());
	}

	private static Map<String, Method> buildGetters() {
		Map<String, Method> getters = new HashMap<>();
		for (String symptomPropertyId : SymptomsHelper.getSymptomPropertyIds()) {
			try {
				getters.put(symptomPropertyId, Symptoms.class.getDeclaredMethod("get" + DataHelper.capitalize(symptomPropertyId)));
			} catch (NoSuchMethodException e) {
				// the server knows this symptom but the app entity does not store it yet
			}
		}
		return getters;
	}
}
