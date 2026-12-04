package de.symeda.sormas.ui.samples.diseasesection;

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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.data.provider.ListDataProvider;
import com.vaadin.v7.data.fieldgroup.BeanFieldGroup;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.sample.SerotypingMethod;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.samples.events.SetTestResultEvent;
import de.symeda.sormas.ui.samples.events.TestResultChangedEvent;
import de.symeda.sormas.ui.samples.events.TestTypeChangedEvent;
import de.symeda.sormas.ui.utils.FormEventBus;

class IpiSectionComponentTest extends AbstractUiBeanTest {

	private PathogenTestDto pathogenTest;
	private BeanFieldGroup<PathogenTestDto> fieldGroup;
	private FormEventBus eventBus;
	private PathogenTestFormConfig config;

	@BeforeEach
	void setUpForm() {
		pathogenTest = PathogenTestDto.build(new SampleReferenceDto(DataHelper.createUuid()), null);
		pathogenTest.setTestedDisease(Disease.INVASIVE_PNEUMOCOCCAL_INFECTION);
		fieldGroup = new BeanFieldGroup<>(PathogenTestDto.class);
		fieldGroup.setItemDataSource(pathogenTest);
		eventBus = new FormEventBus();
		config = PathogenTestFormConfig.fromCurrentConfig();
	}

	@Test
	void serotypingPositiveShowsSerotypeAndMethod() {
		IpiSectionComponent section = activate();

		positive(PathogenTestType.SEROTYPING);

		assertTrue(section.serotypeField().isVisible());
		assertTrue(section.serotypingMethodField().isVisible());
	}

	@Test
	void serotypingMethodOffersPneumococcalMethodsOnly() {
		IpiSectionComponent section = activate();

		positive(PathogenTestType.SEROTYPING);

		assertThat(
			items(section),
			containsInAnyOrder(QUELLUNG_REACTION, COAGGLUTINATION, GEL_DIFFUSION, PNEUMOTEST, SLIDE_AGGLUTINATION, MULTIPLEX_PCR, OTHER));
	}

	@Test
	void serotypingFiresPositiveResult() {
		activate();
		AtomicReference<PathogenTestResultType> requested = new AtomicReference<>();
		eventBus.on(SetTestResultEvent.class, e -> requested.set(e.getTestResult()));

		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.SEROTYPING));

		assertEquals(PathogenTestResultType.POSITIVE, requested.get());
	}

	@Test
	void otherMethodOnSerotypingRevealsMethodText() {
		IpiSectionComponent section = activate();
		positive(PathogenTestType.SEROTYPING);

		section.serotypingMethodField().setValue(OTHER);
		assertTrue(section.serotypingMethodTextField().isVisible());
		assertTrue(section.serotypingMethodTextField().getParent().isVisible());

		section.serotypingMethodField().setValue(QUELLUNG_REACTION);
		assertFalse(section.serotypingMethodTextField().isVisible());
		assertFalse(section.serotypingMethodTextField().getParent().isVisible());
	}

	@Test
	void leavingSerotypingForMlstClearsMethod() {
		IpiSectionComponent section = activate();
		positive(PathogenTestType.SEROTYPING);
		section.serotypingMethodField().setValue(OTHER);
		section.serotypingMethodTextField().setValue("Latex");

		positive(PathogenTestType.MULTILOCUS_SEQUENCE_TYPING);

		assertFalse(section.serotypingMethodField().isVisible());
		assertNull(pathogenTest.getSeroTypingMethod());
		assertTrue(pathogenTest.getSeroTypingMethodText() == null || pathogenTest.getSeroTypingMethodText().isEmpty());
		assertTrue(section.serotypeField().isVisible());
	}

	@Test
	void savedSerogroupingMultiplexPcrSurvivesLoad() {
		pathogenTest.setTestType(PathogenTestType.SEROGROUPING);
		pathogenTest.setTestResult(PathogenTestResultType.POSITIVE);
		pathogenTest.setSeroTypingMethod(MULTIPLEX_PCR);
		IpiSectionComponent section = new IpiSectionComponent();
		section.initialize(fieldGroup, eventBus, config, Disease.INVASIVE_PNEUMOCOCCAL_INFECTION);

		positive(PathogenTestType.SEROGROUPING);
		section.setDto(pathogenTest);

		assertTrue(section.serotypingMethodField().isVisible());
		assertEquals(MULTIPLEX_PCR, section.serotypingMethodField().getValue());
		assertThat(items(section), hasItem(MULTIPLEX_PCR));
	}

	private void positive(PathogenTestType testType) {
		eventBus.fire(new TestTypeChangedEvent(testType));
		eventBus.fire(new TestResultChangedEvent(PathogenTestResultType.POSITIVE));
	}

	@SuppressWarnings("unchecked")
	private static List<SerotypingMethod> items(IpiSectionComponent section) {
		return new ArrayList<>(((ListDataProvider<SerotypingMethod>) section.serotypingMethodField().getDataProvider()).getItems());
	}

	private IpiSectionComponent activate() {
		IpiSectionComponent section = new IpiSectionComponent();
		section.initialize(fieldGroup, eventBus, config, Disease.INVASIVE_PNEUMOCOCCAL_INFECTION);
		section.setDto(pathogenTest);
		return section;
	}
}
