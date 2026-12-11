/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 SORMAS Foundation gGmbH
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package de.symeda.sormas.ui.person;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.Field;
import com.vaadin.v7.ui.TextField;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.person.BurialConductor;
import de.symeda.sormas.api.person.OccupationType;
import de.symeda.sormas.api.person.PersonContext;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.PresentCondition;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.backend.MockProducer;
import de.symeda.sormas.backend.common.ConfigFacadeEjb;
import de.symeda.sormas.backend.customizableenum.CustomizableEnumValue;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.utils.ViewMode;

/**
 * Tests the value change listener of the occupation type field in {@link PersonEditForm}: the occupation details have to be cleared
 * whenever the user selects a different occupation type, but stored details must survive opening and discarding the form.
 * <p>
 * Also tests the burial fields (#14593): the burial date, burial place and burial conductor of a buried person were only shown in the
 * person form of a case with AFP, EVD, GUINEA_WORM, LASSA, POLIO, UNSPECIFIED_VHF, UNDEFINED or OTHER. They are now shown for every
 * disease, e.g. a measles case; on German servers they stay hidden.
 */
class PersonEditFormOccupationDetailsTest extends AbstractUiBeanTest {

	private static final String OCCUPATION_A = "TEST_OCCUPATION_A";
	private static final String OCCUPATION_B = "TEST_OCCUPATION_B";
	private static final String OCCUPATION_WITHOUT_DETAILS = "TEST_OCCUPATION_WITHOUT_DETAILS";
	private static final String BURIAL_PLACE = "Cemetery Lindenhof";
	private static final String[] BURIAL_FIELDS = {
		PersonDto.BURIAL_DATE,
		PersonDto.BURIAL_PLACE_DESCRIPTION,
		PersonDto.BURIAL_CONDUCTOR };

	@Override
	public void init() {
		super.init();

		createOccupationType(OCCUPATION_A, "Occupation A", true);
		createOccupationType(OCCUPATION_B, "Occupation B", true);
		createOccupationType(OCCUPATION_WITHOUT_DETAILS, "Occupation without details", false);
		getCustomizableEnumFacade().loadData();

		mockCurrentUiWithFullDataAccess();
	}

	@Test
	void shouldKeepStoredDetailsWhenFormIsOpened() {
		PersonEditForm form = createForm(OCCUPATION_A, "TA");

		assertEquals(OCCUPATION_A, getSelectedValue(form));
		assertTrue(getDetailsField(form).isVisible());
		assertEquals("TA", getDetailsField(form).getValue());
	}

	@Test
	void shouldClearDetailsWhenSwitchingBetweenTypesWithDetails() {
		PersonEditForm form = createForm(OCCUPATION_A, "TA");

		selectOccupationType(form, OCCUPATION_B);

		assertTrue(getDetailsField(form).isVisible());
		assertDetailsEmpty(form);
	}

	@Test
	void shouldClearDetailsWhenSwitchingBackToStoredType() {
		// A (stored, "TA") -> B, enter "TB" -> back to A: "TB" belongs to B and must not stay for A
		PersonEditForm form = createForm(OCCUPATION_A, "TA");

		selectOccupationType(form, OCCUPATION_B);
		getDetailsField(form).setValue("TB");
		selectOccupationType(form, OCCUPATION_A);

		assertTrue(getDetailsField(form).isVisible());
		assertDetailsEmpty(form);
	}

	@Test
	void shouldClearDetailsOnEverySwitchForNewPerson() {
		// nothing stored: A, enter "TA" -> B, enter "TB" -> A
		PersonEditForm form = createForm(null, null);

		selectOccupationType(form, OCCUPATION_A);
		getDetailsField(form).setValue("TA");
		selectOccupationType(form, OCCUPATION_B);
		assertDetailsEmpty(form);

		getDetailsField(form).setValue("TB");
		selectOccupationType(form, OCCUPATION_A);
		assertDetailsEmpty(form);
	}

	@Test
	void shouldClearAndHideDetailsWhenSwitchingToTypeWithoutDetails() {
		PersonEditForm form = createForm(OCCUPATION_A, "TA");

		selectOccupationType(form, OCCUPATION_WITHOUT_DETAILS);

		assertFalse(getDetailsField(form).isVisible());
		assertDetailsEmpty(form);
	}

	@Test
	void shouldClearDetailsWhenOccupationTypeIsRemoved() {
		PersonEditForm form = createForm(OCCUPATION_A, "TA");

		selectOccupationType(form, null);

		assertFalse(getDetailsField(form).isVisible());
		assertDetailsEmpty(form);
	}

	@Test
	void shouldRestoreStoredDetailsWhenFormIsDiscarded() {
		PersonEditForm form = createForm(OCCUPATION_A, "TA");

		selectOccupationType(form, OCCUPATION_B);
		getDetailsField(form).setValue("TB");
		assertDoesNotThrow(form::discard);

		assertEquals(OCCUPATION_A, getSelectedValue(form));
		assertTrue(getDetailsField(form).isVisible());
		assertEquals("TA", getDetailsField(form).getValue());
	}

	/**
	 * #14593, the reported bug: a measles case, present condition set to "Buried" → the burial fields stayed hidden.
	 */
	@Test
	void shouldShowBurialFieldsWhenBuriedIsSelectedForAMeaslesCase() {

		PersonEditForm form = createCaseForm(Disease.MEASLES, createAlivePerson());

		selectPresentCondition(form, PresentCondition.BURIED);

		assertBurialFieldsVisible(form);
	}

	/**
	 * #14593: diseases that showed the burial fields before must still show them.
	 */
	@Test
	void shouldStillShowBurialFieldsWhenBuriedIsSelectedForAnEbolaCase() {

		PersonEditForm form = createCaseForm(Disease.EVD, createAlivePerson());

		selectPresentCondition(form, PresentCondition.BURIED);

		assertBurialFieldsVisible(form);
	}

	/**
	 * #14593: a stored buried person of a measles case shows the burial details with their stored values when the form is
	 * opened.
	 */
	@Test
	void shouldShowStoredBurialDetailsWhenTheFormOfAMeaslesCaseIsOpened() {

		Date burialDate = DateHelper.subtractDays(new Date(), 3);
		PersonEditForm form = createCaseForm(Disease.MEASLES, createBuriedPerson(burialDate));

		assertBurialFieldsVisible(form);
		Object shownBurialDate = getField(form, PersonDto.BURIAL_DATE).getValue();
		assertTrue(shownBurialDate instanceof Date, "Expected the stored burial date, but was: " + shownBurialDate);
		assertEquals(DateHelper.getStartOfDay(burialDate), DateHelper.getStartOfDay((Date) shownBurialDate));
		assertEquals(BURIAL_PLACE, getField(form, PersonDto.BURIAL_PLACE_DESCRIPTION).getValue());
		assertEquals(BurialConductor.FAMILY_COMMUNITY, getField(form, PersonDto.BURIAL_CONDUCTOR).getValue());
	}

	/**
	 * #14593: "Buried" is not offered for COVID-19, but a person stored as buried keeps the condition as a selectable item.
	 * Its burial details are then shown too.
	 */
	@Test
	void shouldShowStoredBurialDetailsOfACoronavirusCaseAlthoughBuriedIsNotOfferedForNewEntries() {

		PersonEditForm form = createCaseForm(Disease.CORONAVIRUS, createBuriedPerson(DateHelper.subtractDays(new Date(), 3)));

		assertEquals(PresentCondition.BURIED, getField(form, PersonDto.PRESENT_CONDITION).getValue());
		assertBurialFieldsVisible(form);
		assertEquals(BURIAL_PLACE, getField(form, PersonDto.BURIAL_PLACE_DESCRIPTION).getValue());
	}

	/**
	 * #14593, unchanged behaviour: "Dead" has no burial, so switching from "Buried" to "Dead" hides and clears the burial
	 * details, now also for diseases that did not show them before.
	 */
	@Test
	void shouldHideAndClearBurialDetailsWhenSwitchingFromBuriedToDead() {

		PersonEditForm form = createCaseForm(Disease.MEASLES, createBuriedPerson(DateHelper.subtractDays(new Date(), 3)));

		selectPresentCondition(form, PresentCondition.DEAD);

		for (String burialField : BURIAL_FIELDS) {
			assertFalse(getField(form, burialField).isVisible(), burialField + " must be hidden for a dead person");
			assertNull(getField(form, burialField).getValue(), burialField + " must be cleared for a dead person");
		}
	}

	/**
	 * #14593, unchanged behaviour: "Alive" hides the burial fields.
	 */
	@Test
	void shouldHideBurialFieldsWhenSwitchingFromBuriedToAlive() {

		PersonEditForm form = createCaseForm(Disease.MEASLES, createAlivePerson());

		selectPresentCondition(form, PresentCondition.BURIED);
		selectPresentCondition(form, PresentCondition.ALIVE);

		assertBurialFieldsHidden(form);
	}

	/**
	 * #14593: the burial fields keep {@code @HideForCountries} (Germany by default), so the removed disease restriction must
	 * not make them appear on a German server.
	 */
	@Test
	void shouldKeepBurialFieldsHiddenOnAGermanServer() {

		MockProducer.getProperties().setProperty(ConfigFacadeEjb.COUNTRY_LOCALE, "de");
		PersonEditForm form = createCaseForm(Disease.MEASLES, createAlivePerson());

		selectPresentCondition(form, PresentCondition.BURIED);

		assertBurialFieldsHidden(form);
	}

	private void createOccupationType(String value, String caption, boolean hasDetails) {
		CustomizableEnumValue enumValue = new CustomizableEnumValue();
		enumValue.setDataType(CustomizableEnumType.OCCUPATION_TYPE);
		enumValue.setValue(value);
		enumValue.setCaption(caption);
		enumValue.setActive(true);
		enumValue.setProperties(Map.of(OccupationType.HAS_DETAILS, hasDetails));
		getCustomizableEnumValueService().ensurePersisted(enumValue);
	}

	private PersonEditForm createForm(String occupationTypeValue, String occupationDetails) {
		PersonEditForm form = new PersonEditForm(true, false, true);
		PersonDto person = createPerson(occupationTypeValue, occupationDetails);
		assertDoesNotThrow(() -> form.setValue(person));
		return form;
	}

	private PersonDto createPerson(String occupationTypeValue, String occupationDetails) {
		PersonDto person = PersonDto.build();
		person.setFirstName("John");
		person.setLastName("Doe");
		person.setOccupationType(getOccupationType(occupationTypeValue));
		person.setOccupationDetails(occupationDetails);
		return person;
	}

	private OccupationType getOccupationType(String value) {
		if (value == null) {
			return null;
		}

		return getCustomizableEnumFacade().<OccupationType> getEnumValues(CustomizableEnumType.OCCUPATION_TYPE, null)
			.stream()
			.filter(occupationType -> value.equals(occupationType.getValue()))
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("Occupation type " + value + " was not created"));
	}

	private void selectOccupationType(PersonEditForm form, String value) {
		// the same call a selection in the combo box ends in: ComboBox.setValue marks the bound field as modified
		getOccupationTypeField(form).setValue(getOccupationType(value));
	}

	private static String getSelectedValue(PersonEditForm form) {
		Object selected = getOccupationTypeField(form).getValue();
		return selected instanceof OccupationType ? ((OccupationType) selected).getValue() : null;
	}

	private static void assertDetailsEmpty(PersonEditForm form) {
		String details = getDetailsField(form).getValue();
		assertTrue(details == null || details.isEmpty(), "Expected empty occupation details, but was: " + details);
	}

	private static ComboBox getOccupationTypeField(PersonEditForm form) {
		return form.getField(PersonDto.OCCUPATION_TYPE);
	}

	private static TextField getDetailsField(PersonEditForm form) {
		return form.getField(PersonDto.OCCUPATION_DETAILS);
	}

	private PersonEditForm createCaseForm(Disease disease, PersonDto person) {

		// the form of a case person, as PersonController opens it: with the case disease, which decides the visible fields
		PersonEditForm form = new PersonEditForm(PersonContext.CASE, disease, null, ViewMode.NORMAL, false, true, true);
		assertDoesNotThrow(() -> form.setValue(person));
		return form;
	}

	private PersonDto createAlivePerson() {

		PersonDto person = createPerson(null, null);
		person.setPresentCondition(PresentCondition.ALIVE);
		return person;
	}

	private PersonDto createBuriedPerson(Date burialDate) {

		PersonDto person = createPerson(null, null);
		person.setPresentCondition(PresentCondition.BURIED);
		person.setDeathDate(DateHelper.subtractDays(burialDate, 4));
		person.setBurialDate(burialDate);
		person.setBurialPlaceDescription(BURIAL_PLACE);
		person.setBurialConductor(BurialConductor.FAMILY_COMMUNITY);
		return person;
	}

	private void selectPresentCondition(PersonEditForm form, PresentCondition presentCondition) {

		Field<?> field = getField(form, PersonDto.PRESENT_CONDITION);
		assertTrue(field instanceof ComboBox, "The present condition field is expected to be a combo box");
		// the same call a selection in the combo box ends in; it triggers the present condition change listener
		((ComboBox) field).setValue(presentCondition);
	}

	private Field<?> getField(PersonEditForm form, String propertyId) {

		Field<?> field = form.getField(propertyId);
		assertNotNull(field, "The person form has no field " + propertyId);
		return field;
	}

	private void assertBurialFieldsVisible(PersonEditForm form) {
		for (String burialField : BURIAL_FIELDS) {
			assertTrue(getField(form, burialField).isVisible(), burialField + " must be visible for a buried person");
		}
	}

	private void assertBurialFieldsHidden(PersonEditForm form) {
		for (String burialField : BURIAL_FIELDS) {
			assertFalse(getField(form, burialField).isVisible(), burialField + " must be hidden");
		}
	}
}
