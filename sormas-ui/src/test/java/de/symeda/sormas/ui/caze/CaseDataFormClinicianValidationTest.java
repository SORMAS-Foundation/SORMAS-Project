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

package de.symeda.sormas.ui.caze;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import java.util.Collections;
import java.util.Date;
import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.vaadin.server.VaadinSession;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.TextField;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.backend.TestDataCreator;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.UserProvider;
import de.symeda.sormas.ui.utils.SormasDefaultConverterFactory;
import de.symeda.sormas.ui.utils.ViewMode;

/**
 * #13401 - Phone number and email address of the responsible clinician in the "Additional medical information" section of
 * the case data form must be validated: a phone number must not contain letters, an email address must be a valid address.
 * Empty values stay allowed, and a value the user can neither see nor change must not block saving the case.
 */
class CaseDataFormClinicianValidationTest extends AbstractUiBeanTest {

	private CaseDataDto caze;

	@Override
	public void init() {
		super.init();

		// v7 fields get their converters from the current VaadinSession, which tests do not have
		VaadinSession session = mock(VaadinSession.class);
		when(session.getConverterFactory()).thenReturn(new SormasDefaultConverterFactory());
		when(session.getLocale()).thenReturn(Locale.ENGLISH);
		when(session.hasLock()).thenReturn(true);
		VaadinSession.setCurrent(session);

		// the clinician fields require the user right CASE_CLINICIAN_VIEW, which the admin role has
		UserDto user = useNationalAdminLogin();
		UI ui = mock(UI.class, withSettings().extraInterfaces(UserProvider.HasUserProvider.class));
		when(((UserProvider.HasUserProvider) ui).getUserProvider()).thenReturn(new UserProvider());
		UI.setCurrent(ui);

		// created by the StartupShutdownService on a real server; the point of entry combo of the form lists the "other"
		// points of entry of the case's district and fails if they are missing
		getFacilityService().createConstantFacilities();
		getPointOfEntryService().createConstantPointsOfEntry();

		TestDataCreator.RDCF rdcf = creator.createRDCF();
		caze = creator.createCase(
			user.toReference(),
			creator.createPerson().toReference(),
			Disease.AFP,
			CaseClassification.SUSPECT,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
	}

	@AfterEach
	void resetVaadinSession() {
		VaadinSession.setCurrent(null);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"abc123",
		"0171-CALL-ME",
		"+49 30 12345x7",
		"phone" })
	void phoneNumberWithLettersIsRejected(String phoneNumber) {

		TextField phoneField = clinicianField(createHospitalForm(), CaseDataDto.CLINICIAN_PHONE);

		phoneField.setValue(phoneNumber);

		assertFalse(phoneField.isValid(), "'" + phoneNumber + "' must not be accepted as phone number");
	}

	@Test
	void rejectedPhoneNumberShowsTheFieldCaptionInTheMessage() {

		TextField phoneField = clinicianField(createHospitalForm(), CaseDataDto.CLINICIAN_PHONE);
		phoneField.setValue("abc123");

		InvalidValueException exception = assertThrows(InvalidValueException.class, phoneField::validate);

		assertEquals(
			I18nProperties.getValidationError(
				Validations.validPhoneNumber,
				I18nProperties.getPrefixCaption(CaseDataDto.I18N_PREFIX, CaseDataDto.CLINICIAN_PHONE)),
			findMessage(exception));
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"+49 30 1234567",
		"030/123-456",
		"(0049) 30 12 34 56",
		"0171 2345678",
		"+234 803 123 4567" })
	void realisticPhoneNumbersAreAccepted(String phoneNumber) {

		TextField phoneField = clinicianField(createHospitalForm(), CaseDataDto.CLINICIAN_PHONE);

		phoneField.setValue(phoneNumber);

		assertTrue(phoneField.isValid(), "'" + phoneNumber + "' must be accepted as phone number");
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = "   ")
	void emptyPhoneNumberIsAccepted(String phoneNumber) {

		TextField phoneField = clinicianField(createHospitalForm(), CaseDataDto.CLINICIAN_PHONE);

		phoneField.setValue(phoneNumber);

		assertTrue(phoneField.isValid(), "an empty phone number must be accepted, the field is optional");
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"12345",
		"dr.meier",
		"dr.meier@",
		"@klinik.de",
		"dr.meier@klinik",
		"dr meier@klinik.de",
		"dr.meier@@klinik.de" })
	void invalidEmailAddressIsRejected(String emailAddress) {

		TextField emailField = clinicianField(createHospitalForm(), CaseDataDto.CLINICIAN_EMAIL);

		emailField.setValue(emailAddress);

		assertFalse(emailField.isValid(), "'" + emailAddress + "' must not be accepted as email address");
	}

	@Test
	void rejectedEmailAddressShowsTheFieldCaptionInTheMessage() {

		TextField emailField = clinicianField(createHospitalForm(), CaseDataDto.CLINICIAN_EMAIL);
		emailField.setValue("12345");

		InvalidValueException exception = assertThrows(InvalidValueException.class, emailField::validate);

		assertEquals(
			I18nProperties.getValidationError(
				Validations.validEmailAddress,
				I18nProperties.getPrefixCaption(CaseDataDto.I18N_PREFIX, CaseDataDto.CLINICIAN_EMAIL)),
			findMessage(exception));
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"dr.meier@klinik.de",
		"anna.schmidt+icu@uniklinik-koeln.de",
		"j_doe@hospital.example.org",
		"clinician123@health.gov.ng" })
	void realisticEmailAddressesAreAccepted(String emailAddress) {

		TextField emailField = clinicianField(createHospitalForm(), CaseDataDto.CLINICIAN_EMAIL);

		emailField.setValue(emailAddress);

		assertTrue(emailField.isValid(), "'" + emailAddress + "' must be accepted as email address");
	}

	@ParameterizedTest
	@NullAndEmptySource
	void emptyEmailAddressIsAccepted(String emailAddress) {

		TextField emailField = clinicianField(createHospitalForm(), CaseDataDto.CLINICIAN_EMAIL);

		emailField.setValue(emailAddress);

		assertTrue(emailField.isValid(), "an empty email address must be accepted, the field is optional");
	}

	@Test
	void invalidValuesStoredWhileTheFieldsAreHiddenDoNotBlockSaving() {

		// e.g. imported before #13401 for a case without facility type, so the clinician fields are hidden
		caze.setFacilityType(null);
		caze.setClinicianPhone("abc123");
		caze.setClinicianEmail("12345");

		CaseDataForm form = createForm();
		TextField phoneField = clinicianField(form, CaseDataDto.CLINICIAN_PHONE);
		TextField emailField = clinicianField(form, CaseDataDto.CLINICIAN_EMAIL);

		assertFalse(phoneField.isVisible(), "precondition: clinician fields are hidden without a medical facility type");
		assertTrue(phoneField.isValid());
		assertTrue(emailField.isValid());
	}

	@Test
	void invalidValuesStoredEarlierAreRejectedOnceTheFieldsAreShown() {

		caze.setFacilityType(FacilityType.HOSPITAL);
		caze.setClinicianPhone("abc123");
		caze.setClinicianEmail("12345");

		CaseDataForm form = createForm();
		TextField phoneField = clinicianField(form, CaseDataDto.CLINICIAN_PHONE);
		TextField emailField = clinicianField(form, CaseDataDto.CLINICIAN_EMAIL);

		assertTrue(phoneField.isVisible(), "precondition: clinician fields are shown for a hospital");
		assertFalse(phoneField.isValid());
		assertFalse(emailField.isValid());
	}

	@Test
	void invalidValuesAreClearedWhenTheFacilityTypeIsRemoved() {

		CaseDataForm form = createHospitalForm();
		TextField phoneField = clinicianField(form, CaseDataDto.CLINICIAN_PHONE);
		TextField emailField = clinicianField(form, CaseDataDto.CLINICIAN_EMAIL);
		phoneField.setValue("abc123");
		emailField.setValue("12345");

		form.<ComboBox> getField(CaseDataDto.FACILITY_TYPE).setValue(null);

		assertFalse(phoneField.isVisible());
		assertTrue(phoneField.isEmpty());
		assertTrue(emailField.isEmpty());
		assertTrue(phoneField.isValid());
		assertTrue(emailField.isValid());
	}

	@Test
	void readOnlyFieldsWithInvalidValuesDoNotBlockSaving() {

		CaseDataForm form = createHospitalForm();
		TextField phoneField = clinicianField(form, CaseDataDto.CLINICIAN_PHONE);
		TextField emailField = clinicianField(form, CaseDataDto.CLINICIAN_EMAIL);
		phoneField.setValue("abc123");
		emailField.setValue("12345");

		phoneField.setReadOnly(true);
		emailField.setReadOnly(true);

		assertTrue(phoneField.isValid());
		assertTrue(emailField.isValid());
	}

	private CaseDataForm createHospitalForm() {

		caze.setFacilityType(FacilityType.HOSPITAL);
		CaseDataForm form = createForm();
		assertTrue(
			clinicianField(form, CaseDataDto.CLINICIAN_PHONE).isVisible(),
			"precondition: clinician fields are shown for a hospital");
		return form;
	}

	private CaseDataForm createForm() {

		// same arguments as CaseController#getCaseDataEditComponent, without customizable fields
		CaseDataForm form = new CaseDataForm(
			caze.getUuid(),
			getPersonFacade().getByUuid(caze.getPerson().getUuid()),
			caze.getDisease(),
			caze.getSymptoms(),
			ViewMode.NORMAL,
			false,
			true,
			Collections.emptyList(),
			Collections.emptyMap());
		form.setValue(caze);
		return form;
	}

	private TextField clinicianField(CaseDataForm form, String propertyId) {

		TextField field = form.getField(propertyId);
		assertNotNull(field, "precondition: field " + propertyId + " exists, i.e. the user may see clinician data for " + caze.getDisease());
		return field;
	}

	/**
	 * Returns the first non-empty message of {@code exception} or of its causes, as the field may wrap the message of the
	 * failing validator.
	 */
	private String findMessage(InvalidValueException exception) {

		if (exception.getMessage() != null && !exception.getMessage().isEmpty()) {
			return exception.getMessage();
		}
		for (InvalidValueException cause : exception.getCauses()) {
			String message = findMessage(cause);
			if (message != null) {
				return message;
			}
		}
		return null;
	}
}
