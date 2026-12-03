package de.symeda.sormas.ui.utils;

import static de.symeda.sormas.api.sample.SerotypingMethod.AGGLUTINATION;
import static de.symeda.sormas.api.sample.SerotypingMethod.COAGGLUTINATION;
import static de.symeda.sormas.api.sample.SerotypingMethod.GEL_DIFFUSION;
import static de.symeda.sormas.api.sample.SerotypingMethod.MULTIPLEX_PCR;
import static de.symeda.sormas.api.sample.SerotypingMethod.OTHER;
import static de.symeda.sormas.api.sample.SerotypingMethod.PNEUMOTEST;
import static de.symeda.sormas.api.sample.SerotypingMethod.QUELLUNG_REACTION;
import static de.symeda.sormas.api.sample.SerotypingMethod.SLIDE_AGGLUTINATION;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.vaadin.data.provider.ListDataProvider;
import com.vaadin.ui.ComboBox;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SerotypingMethod;

public class FormComponentMethodItemsTest {

	static final Set<SerotypingMethod> IPI_METHODS =
		EnumSet.of(QUELLUNG_REACTION, COAGGLUTINATION, GEL_DIFFUSION, PNEUMOTEST, SLIDE_AGGLUTINATION, MULTIPLEX_PCR, OTHER);

	@SuppressWarnings("unchecked")
	private static List<SerotypingMethod> items(ComboBox<SerotypingMethod> combo) {
		return new ArrayList<>(((ListDataProvider<SerotypingMethod>) combo.getDataProvider()).getItems());
	}

	private static ComboBox<SerotypingMethod> filtered(Disease disease, PathogenTestType testType, SerotypingMethod saved) {
		ComboBox<SerotypingMethod> combo = new ComboBox<>();
		combo.setItems(SerotypingMethod.values());
		combo.setValue(saved);
		FormComponent.updateComboBoxByDiseaseAndTestType(combo, SerotypingMethod.class, disease, testType);
		return combo;
	}

	@Test
	public void ipiSerogroupingOffersPneumococcalMethods() {
		assertThat(
			items(filtered(Disease.INVASIVE_PNEUMOCOCCAL_INFECTION, PathogenTestType.SEROGROUPING, null)),
			containsInAnyOrder(IPI_METHODS.toArray()));
	}

	@Test
	public void ipiSerotypingOffersPneumococcalMethods() {
		assertThat(
			items(filtered(Disease.INVASIVE_PNEUMOCOCCAL_INFECTION, PathogenTestType.SEROTYPING, null)),
			containsInAnyOrder(IPI_METHODS.toArray()));
	}

	@Test
	public void shigellosisSerogroupingNowOffersOther() {
		assertThat(items(filtered(Disease.SHIGELLOSIS, PathogenTestType.SEROGROUPING, null)), hasItems(OTHER, MULTIPLEX_PCR));
	}

	@Test
	public void savedMethodOutsideFilterStaysSelected() {
		ComboBox<SerotypingMethod> combo = filtered(Disease.INVASIVE_PNEUMOCOCCAL_INFECTION, PathogenTestType.SEROTYPING, AGGLUTINATION);

		assertThat(items(combo), hasItem(AGGLUTINATION));
		assertEquals(AGGLUTINATION, combo.getValue());
	}
}
