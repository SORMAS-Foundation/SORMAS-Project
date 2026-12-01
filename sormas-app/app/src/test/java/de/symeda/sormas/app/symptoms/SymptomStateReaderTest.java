package de.symeda.sormas.app.symptoms;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.app.backend.symptoms.Symptoms;

public class SymptomStateReaderTest {

	@Test
	public void readsASymptomTheAppStores() {
		Symptoms symptoms = new Symptoms();
		symptoms.setFever(SymptomState.YES);

		assertEquals(SymptomState.YES, SymptomStateReader.read(symptoms, "fever"));
	}

	@Test
	public void returnsNothingForAServerSymptomTheAppDoesNotStore() {
		assertNull(SymptomStateReader.read(new Symptoms(), "acuteBleeding"));
	}
}
