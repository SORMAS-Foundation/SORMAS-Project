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

package de.symeda.sormas.ui.therapy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Component;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.ui.AbstractField;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Field;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.therapy.PrescriptionDto;
import de.symeda.sormas.api.therapy.TreatmentCriteria;
import de.symeda.sormas.api.therapy.TreatmentDto;
import de.symeda.sormas.api.therapy.TreatmentIndexDto;
import de.symeda.sormas.api.therapy.TreatmentType;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.backend.TestDataCreator;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.UserProvider;
import de.symeda.sormas.ui.utils.CommitDiscardWrapperComponent;
import de.symeda.sormas.ui.utils.DateFormatHelper;
import de.symeda.sormas.ui.utils.DateTimeField;
import de.symeda.sormas.ui.utils.SormasDefaultConverterFactory;

/**
 * #13444 - A prescription has to be issued on or before the day of every treatment that belongs to it: its own start and end, and
 * every documented treatment. Only the days are compared, the same day is allowed at any time.
 * <p>
 * The first part checks {@link PrescriptionForm} and {@link TreatmentForm} directly, the second part opens the forms through
 * {@link TherapyController} with prescriptions and treatments saved in the database, the same way the therapy tab does.
 * <p>
 * Dates are relative to today, because the issue date and the treatment date must not be in the future: with today = 18 Dec 2026,
 * the prescription is issued on 8 Dec 2026.
 */
class TherapyDateValidationTest extends AbstractUiBeanTest {

	private final LocalDate issueDay = LocalDate.now().minusDays(10);

	private UI ui;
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

		UserDto user = useNationalAdminLogin();
		ui = mock(UI.class, withSettings().extraInterfaces(UserProvider.HasUserProvider.class));
		when(((UserProvider.HasUserProvider) ui).getUserProvider()).thenReturn(new UserProvider());
		UI.setCurrent(ui);

		TestDataCreator.RDCF rdcf = creator.createRDCF();
		caze = creator.createCase(
			user.toReference(),
			creator.createPerson().toReference(),
			Disease.EVD,
			CaseClassification.SUSPECT,
			InvestigationStatus.PENDING,
			date(issueDay.minusDays(30)),
			rdcf);
	}

	@AfterEach
	void resetVaadinSession() {
		VaadinSession.setCurrent(null);
	}

	// ---------------------------------------------------------------------------------------------------------------------------
	// PrescriptionForm: issue date vs. start and end of the prescription
	// ---------------------------------------------------------------------------------------------------------------------------

	// Issued 8 Dec, start 8 Dec, end 12 Dec -> allowed
	@Test
	void prescriptionStartOnTheIssueDayIsAllowed() {

		PrescriptionForm form = createPrescriptionForm(false, prescription(date(issueDay)));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);
		DateField start = form.getField(PrescriptionDto.PRESCRIPTION_START);
		DateField end = form.getField(PrescriptionDto.PRESCRIPTION_END);

		start.setValue(date(issueDay));
		end.setValue(date(issueDay.plusDays(4)));

		assertTrue(prescriptionDate.isValid());
		assertTrue(start.isValid());
		assertTrue(end.isValid());
	}

	// Issued 8 Dec, start 7 Dec -> blocked on both fields; start corrected to 8 Dec -> both valid again
	@Test
	void prescriptionStartBeforeTheIssueDayIsBlocked() {

		PrescriptionForm form = createPrescriptionForm(false, prescription(date(issueDay)));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);
		DateField start = form.getField(PrescriptionDto.PRESCRIPTION_START);

		start.setValue(date(issueDay.minusDays(1)));

		assertFalse(start.isValid());
		assertTrue(messages(start).contains(afterDate(start, prescriptionDate.getCaption())), String.valueOf(messages(start)));
		assertFalse(prescriptionDate.isValid());
		assertTrue(
			messages(prescriptionDate).contains(beforeDate(prescriptionDate, start.getCaption())),
			String.valueOf(messages(prescriptionDate)));

		start.setValue(date(issueDay));

		assertTrue(start.isValid());
		assertTrue(prescriptionDate.isValid(), "correcting the start also removes the error on the issue date");
	}

	// Issued 8 Dec, no start, end 1 Dec -> blocked, although there is no start to compare with
	@Test
	void prescriptionEndBeforeTheIssueDayWithoutStartIsBlocked() {

		PrescriptionForm form = createPrescriptionForm(false, prescription(date(issueDay)));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);
		DateField end = form.getField(PrescriptionDto.PRESCRIPTION_END);

		end.setValue(date(issueDay.minusDays(7)));

		assertFalse(end.isValid());
		assertTrue(messages(end).contains(afterDate(end, prescriptionDate.getCaption())), String.valueOf(messages(end)));
		assertFalse(prescriptionDate.isValid());
		assertTrue(
			messages(prescriptionDate).contains(beforeDate(prescriptionDate, end.getCaption())),
			String.valueOf(messages(prescriptionDate)));
	}

	// Start 8 Dec, end 12 Dec, then the issue date is changed from 8 Dec to 9 Dec -> blocked; back to 8 Dec -> allowed
	@Test
	void issueDateMovedAfterTheStartIsBlocked() {

		PrescriptionForm form = createPrescriptionForm(false, prescription(date(issueDay)));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);
		DateField start = form.getField(PrescriptionDto.PRESCRIPTION_START);
		DateField end = form.getField(PrescriptionDto.PRESCRIPTION_END);
		start.setValue(date(issueDay));
		end.setValue(date(issueDay.plusDays(4)));

		prescriptionDate.setValue(date(issueDay.plusDays(1)));

		assertFalse(prescriptionDate.isValid());
		assertTrue(
			messages(prescriptionDate).contains(beforeDate(prescriptionDate, start.getCaption())),
			String.valueOf(messages(prescriptionDate)));
		assertFalse(start.isValid());
		assertTrue(end.isValid(), "the end is still after the issue date");

		prescriptionDate.setValue(date(issueDay));

		assertTrue(prescriptionDate.isValid());
		assertTrue(start.isValid());
	}

	// Issued 8 Dec at 23:00 (the time of the stored value does not matter), start 8 Dec -> allowed
	@Test
	void prescriptionTimeOfDayIsIgnored() {

		PrescriptionForm form = createPrescriptionForm(false, prescription(dateTime(issueDay, 23, 0)));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);
		DateField start = form.getField(PrescriptionDto.PRESCRIPTION_START);

		start.setValue(date(issueDay));

		assertTrue(prescriptionDate.isValid());
		assertTrue(start.isValid());
	}

	// New prescription: opening the form shows no errors, also not "required" on the empty prescription type
	@Test
	void newPrescriptionOpensWithoutVisibleErrors() {

		PrescriptionForm form = createPrescriptionForm(true, PrescriptionDto.buildPrescription(caze.getTherapy().toReference()));

		for (String propertyId : new String[] {
			PrescriptionDto.PRESCRIPTION_DATE,
			PrescriptionDto.PRESCRIPTION_START,
			PrescriptionDto.PRESCRIPTION_END,
			PrescriptionDto.PRESCRIPTION_TYPE }) {
			AbstractField<?> field = form.getField(propertyId);
			assertFalse(field.isValidationVisible(), propertyId + " must not show an error before the user did anything");
		}
	}

	// New prescription (errors are normally hidden until "Save"): start 10 Dec, end 9 Dec -> the error is shown at once on start and
	// end; end corrected to 11 Dec -> the error disappears from the start as well
	@Test
	void newPrescriptionShowsDateErrorsWhileTyping() {

		PrescriptionForm form = createPrescriptionForm(true, prescription(date(issueDay)));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);
		DateField start = form.getField(PrescriptionDto.PRESCRIPTION_START);
		DateField end = form.getField(PrescriptionDto.PRESCRIPTION_END);

		start.setValue(date(issueDay.plusDays(2)));
		end.setValue(date(issueDay.plusDays(1)));

		assertTrue(start.isValidationVisible());
		assertTrue(end.isValidationVisible());
		assertFalse(prescriptionDate.isValidationVisible(), "the issue date is correct");

		end.setValue(date(issueDay.plusDays(3)));

		assertTrue(start.isValid());
		assertFalse(start.isValidationVisible(), "the corrected end removes the error from the start");
		assertFalse(end.isValidationVisible());
	}

	// New prescription: start 7 Dec before the issue date 8 Dec -> the issue date shows its error at once as well
	@Test
	void newPrescriptionShowsTheIssueDateErrorWhileTyping() {

		PrescriptionForm form = createPrescriptionForm(true, prescription(date(issueDay)));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);
		DateField start = form.getField(PrescriptionDto.PRESCRIPTION_START);

		start.setValue(date(issueDay.minusDays(1)));

		assertTrue(start.isValidationVisible());
		assertTrue(prescriptionDate.isValidationVisible());

		prescriptionDate.setValue(date(issueDay.minusDays(1)));

		assertFalse(start.isValidationVisible());
		assertFalse(prescriptionDate.isValidationVisible());
	}

	// Saved earlier (e.g. by the mobile app, which has no such rule) with start 5 Dec before the issue date 8 Dec -> the edit form
	// blocks saving until the dates are corrected, also when only another field was changed
	@Test
	void savedPrescriptionStartBeforeTheIssueDayBlocksSaving() {

		PrescriptionDto saved = prescription(date(issueDay));
		saved.setPrescriptionType(TreatmentType.BLOOD_TRANSFUSION);
		saved.setPrescriptionStart(date(issueDay.minusDays(3)));

		PrescriptionForm form = createPrescriptionForm(false, saved);
		DateField start = form.getField(PrescriptionDto.PRESCRIPTION_START);

		assertFalse(start.isValid());
		assertTrue(start.isValidationVisible(), "the error is shown when the form is opened");
		assertFalse(form.getFieldGroup().isValid(), "saving is blocked");
	}

	// ---------------------------------------------------------------------------------------------------------------------------
	// PrescriptionForm: issue date vs. the first documented treatment
	// ---------------------------------------------------------------------------------------------------------------------------

	// First treatment 10 Dec 14:30 -> issue date 10 Dec allowed, 11 Dec blocked with the treatment date in the message, 9 Dec allowed
	@Test
	void issueDateAfterTheFirstTreatmentIsBlocked() {

		PrescriptionForm form = createPrescriptionForm(false, prescription(date(issueDay)));
		Date firstTreatment = dateTime(issueDay.plusDays(2), 14, 30);
		form.addFirstTreatmentDateValidator(firstTreatment);
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);

		prescriptionDate.setValue(date(issueDay.plusDays(2)));
		assertTrue(prescriptionDate.isValid(), "the day of the first treatment is allowed");

		prescriptionDate.setValue(date(issueDay.plusDays(3)));
		assertFalse(prescriptionDate.isValid());
		assertTrue(
			messages(prescriptionDate).contains(beforeFirstTreatment(prescriptionDate, firstTreatment)),
			String.valueOf(messages(prescriptionDate)));

		prescriptionDate.setValue(date(issueDay.plusDays(1)));
		assertTrue(prescriptionDate.isValid());
	}

	// First treatment 10 Dec 00:15, issue date 10 Dec 23:45 -> allowed, only the days are compared
	@Test
	void issueDateOnTheDayOfAnEarlyFirstTreatmentIsAllowed() {

		PrescriptionForm form = createPrescriptionForm(false, prescription(dateTime(issueDay.plusDays(2), 23, 45)));
		form.addFirstTreatmentDateValidator(dateTime(issueDay.plusDays(2), 0, 15));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);

		assertTrue(prescriptionDate.isValid());
	}

	// No treatment documented yet (null) -> no rule is added, the issue date can be moved to today
	@Test
	void noFirstTreatmentAddsNoRule() {

		PrescriptionForm form = createPrescriptionForm(false, prescription(date(issueDay)));
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);
		int validatorCount = prescriptionDate.getValidators().size();

		form.addFirstTreatmentDateValidator(null);

		assertEquals(validatorCount, prescriptionDate.getValidators().size());
		prescriptionDate.setValue(date(LocalDate.now()));
		assertTrue(prescriptionDate.isValid());
	}

	// ---------------------------------------------------------------------------------------------------------------------------
	// TreatmentForm: treatment date vs. issue date of its prescription
	// ---------------------------------------------------------------------------------------------------------------------------

	// Issued 8 Dec 15:00, treatment 8 Dec 00:15 -> allowed (same day, earlier time)
	@Test
	void treatmentOnTheIssueDayIsAllowedAtAnyTime() {

		PrescriptionDto prescription = prescription(dateTime(issueDay, 15, 0));
		TreatmentForm form = createTreatmentForm(true, TreatmentDto.build(prescription), prescription);
		DateTimeField treatmentDate = form.getField(TreatmentDto.TREATMENT_DATE_TIME);

		treatmentDate.setValue(dateTime(issueDay, 0, 15));

		assertTrue(treatmentDate.isValid());
	}

	// Issued 8 Dec, treatment 7 Dec 23:45 -> blocked with the issue date in the message
	@Test
	void treatmentBeforeTheIssueDayIsBlocked() {

		PrescriptionDto prescription = prescription(date(issueDay));
		TreatmentForm form = createTreatmentForm(true, TreatmentDto.build(prescription), prescription);
		DateTimeField treatmentDate = form.getField(TreatmentDto.TREATMENT_DATE_TIME);

		treatmentDate.setValue(dateTime(issueDay.minusDays(1), 23, 45));

		assertFalse(treatmentDate.isValid());
		assertTrue(
			messages(treatmentDate).contains(afterIssueDate(treatmentDate, prescription.getPrescriptionDate())),
			String.valueOf(messages(treatmentDate)));
	}

	// New treatment (errors are normally hidden until "Save"): 7 Dec -> error shown at once; 9 Dec -> error removed
	@Test
	void newTreatmentShowsTheErrorWhileTyping() {

		PrescriptionDto prescription = prescription(date(issueDay));
		TreatmentForm form = createTreatmentForm(true, TreatmentDto.build(prescription), prescription);
		DateTimeField treatmentDate = form.getField(TreatmentDto.TREATMENT_DATE_TIME);
		assertFalse(treatmentDate.isValidationVisible(), "precondition: no error when the form is opened");

		treatmentDate.setValue(dateTime(issueDay.minusDays(1), 10, 0));
		assertTrue(treatmentDate.isValidationVisible());

		treatmentDate.setValue(dateTime(issueDay.plusDays(1), 10, 0));
		assertTrue(treatmentDate.isValid());
		assertFalse(treatmentDate.isValidationVisible());
	}

	// "Document treatment" from a prescription issued today: the default treatment date (now) is valid
	@Test
	void newTreatmentFromAPrescriptionIssuedTodayOpensValid() {

		PrescriptionDto prescription = PrescriptionDto.buildPrescription(caze.getTherapy().toReference());
		TreatmentForm form = createTreatmentForm(true, TreatmentDto.build(prescription), prescription);
		DateTimeField treatmentDate = form.getField(TreatmentDto.TREATMENT_DATE_TIME);

		assertNotNull(treatmentDate.getValue(), "precondition: the treatment date is filled in");
		assertTrue(treatmentDate.isValid());
	}

	// Treatment without prescription (null) -> no rule is added, any past date is allowed
	@Test
	void treatmentWithoutPrescriptionIsNotRestricted() {

		TreatmentForm form = createTreatmentForm(true, TreatmentDto.build(caze.getTherapy().toReference()), null);
		DateTimeField treatmentDate = form.getField(TreatmentDto.TREATMENT_DATE_TIME);
		int validatorCount = treatmentDate.getValidators().size();

		form.addPrescriptionDateValidator(null);

		assertEquals(validatorCount, treatmentDate.getValidators().size());
		treatmentDate.setValue(dateTime(issueDay.minusDays(100), 10, 0));
		assertTrue(treatmentDate.isValid());
	}

	// Prescription without issue date (e.g. old data from the mobile app) -> no rule is added
	@Test
	void prescriptionWithoutIssueDateAddsNoRule() {

		PrescriptionDto prescription = prescription(null);
		TreatmentForm form = createTreatmentForm(true, TreatmentDto.build(prescription), null);
		DateTimeField treatmentDate = form.getField(TreatmentDto.TREATMENT_DATE_TIME);
		int validatorCount = treatmentDate.getValidators().size();

		form.addPrescriptionDateValidator(prescription);

		assertEquals(validatorCount, treatmentDate.getValidators().size());
		treatmentDate.setValue(dateTime(issueDay.minusDays(100), 10, 0));
		assertTrue(treatmentDate.isValid());
	}

	// Saved earlier on 5 Dec for a prescription issued on 8 Dec (e.g. by the mobile app) -> the edit form blocks saving until the
	// treatment date is corrected
	@Test
	void savedTreatmentBeforeTheIssueDayBlocksSaving() {

		PrescriptionDto prescription = prescription(date(issueDay));
		TreatmentDto saved = TreatmentDto.build(prescription);
		saved.setTreatmentType(TreatmentType.BLOOD_TRANSFUSION);
		saved.setTreatmentDateTime(dateTime(issueDay.minusDays(3), 10, 0));
		TreatmentForm form = createTreatmentForm(false, saved, prescription);
		DateTimeField treatmentDate = form.getField(TreatmentDto.TREATMENT_DATE_TIME);

		assertFalse(treatmentDate.isValid());
		assertFalse(form.getFieldGroup().isValid(), "saving is blocked");
	}

	// ---------------------------------------------------------------------------------------------------------------------------
	// TherapyController with saved prescriptions and treatments
	// ---------------------------------------------------------------------------------------------------------------------------

	// Issued 8 Dec; its treatments on 12 Dec 09:00 and 10 Dec 14:30; a treatment of another prescription and one without a
	// prescription on 9 Dec -> only 10 Dec limits the issue date: 10 Dec allowed, 11 Dec blocked naming 10 Dec
	@Test
	void editedPrescriptionCannotBeIssuedAfterItsFirstTreatment() {

		PrescriptionDto prescription = savedPrescription(date(issueDay));
		savedTreatment(prescription, dateTime(issueDay.plusDays(4), 9, 0));
		Date firstTreatment = dateTime(issueDay.plusDays(2), 14, 30);
		savedTreatment(prescription, firstTreatment);
		savedTreatment(savedPrescription(date(issueDay)), dateTime(issueDay.plusDays(1), 10, 0));
		savedTreatment(null, dateTime(issueDay.plusDays(1), 10, 0));

		new TherapyController().openPrescriptionEditForm(prescription.toReference(), null, true, true);
		PrescriptionForm form = openedForm(PrescriptionForm.class);
		DateField prescriptionDate = form.getField(PrescriptionDto.PRESCRIPTION_DATE);

		prescriptionDate.setValue(date(issueDay.plusDays(2)));
		assertTrue(prescriptionDate.isValid(), "only the treatments of this prescription count, the earliest is on 10 Dec");

		prescriptionDate.setValue(date(issueDay.plusDays(3)));
		assertFalse(prescriptionDate.isValid());
		assertTrue(
			messages(prescriptionDate).contains(beforeFirstTreatment(prescriptionDate, firstTreatment)),
			String.valueOf(messages(prescriptionDate)));
	}

	// Prescription without treatments -> the issue date can be moved to today
	@Test
	void editedPrescriptionWithoutTreatmentsIsNotRestricted() {

		PrescriptionDto prescription = savedPrescription(date(issueDay));

		new TherapyController().openPrescriptionEditForm(prescription.toReference(), null, true, true);
		DateField prescriptionDate = openedForm(PrescriptionForm.class).getField(PrescriptionDto.PRESCRIPTION_DATE);

		prescriptionDate.setValue(date(LocalDate.now()));
		assertTrue(prescriptionDate.isValid());
	}

	// "Document treatment" in the prescription list: issued 8 Dec -> today (default) allowed, 7 Dec blocked, 8 Dec allowed
	@Test
	void treatmentDocumentedForAPrescriptionCannotBeBeforeIt() {

		PrescriptionDto prescription = savedPrescription(date(issueDay));

		new TherapyController().openTreatmentCreateForm(getPrescriptionFacade().getPrescriptionByUuid(prescription.getUuid()), () -> {
		});
		DateTimeField treatmentDate = openedForm(TreatmentForm.class).getField(TreatmentDto.TREATMENT_DATE_TIME);
		assertTrue(treatmentDate.isValid(), "precondition: the default date (now) is valid");

		treatmentDate.setValue(dateTime(issueDay.minusDays(1), 10, 0));
		assertFalse(treatmentDate.isValid());
		assertTrue(
			messages(treatmentDate).contains(afterIssueDate(treatmentDate, date(issueDay))),
			String.valueOf(messages(treatmentDate)));

		treatmentDate.setValue(dateTime(issueDay, 10, 0));
		assertTrue(treatmentDate.isValid());
	}

	// Saved treatment of a prescription issued 8 Dec, moved to 7 Dec -> blocked
	@Test
	void editedTreatmentCannotBeMovedBeforeItsPrescription() {

		PrescriptionDto prescription = savedPrescription(date(issueDay));
		TreatmentDto treatment = savedTreatment(prescription, dateTime(issueDay.plusDays(1), 10, 0));

		openTreatmentEditForm(treatment);
		DateTimeField treatmentDate = openedForm(TreatmentForm.class).getField(TreatmentDto.TREATMENT_DATE_TIME);
		assertTrue(treatmentDate.isValid(), "precondition: the saved date is valid");

		treatmentDate.setValue(dateTime(issueDay.minusDays(1), 10, 0));
		assertFalse(treatmentDate.isValid());
		assertTrue(
			messages(treatmentDate).contains(afterIssueDate(treatmentDate, date(issueDay))),
			String.valueOf(messages(treatmentDate)));
	}

	// Treatment without prescription -> any past date is allowed
	@Test
	void editedTreatmentWithoutPrescriptionIsNotRestricted() {

		TreatmentDto treatment = savedTreatment(null, dateTime(issueDay.plusDays(1), 10, 0));

		openTreatmentEditForm(treatment);
		DateTimeField treatmentDate = openedForm(TreatmentForm.class).getField(TreatmentDto.TREATMENT_DATE_TIME);

		treatmentDate.setValue(dateTime(issueDay.minusDays(100), 10, 0));
		assertTrue(treatmentDate.isValid());
	}

	// Prescription deleted with "delete prescription alone": its treatment is kept without prescription and is no longer restricted
	@Test
	void treatmentOfADeletedPrescriptionIsNotRestricted() {

		PrescriptionDto prescription = savedPrescription(date(issueDay));
		TreatmentDto treatment = savedTreatment(prescription, dateTime(issueDay.plusDays(1), 10, 0));
		// same calls as TherapyController#handleDeletePrescriptionWithTreatments with "prescription alone"
		getTreatmentFacade().unlinkPrescriptionFromTreatments(Collections.singletonList(treatment.getUuid()));
		getPrescriptionFacade().deletePrescription(prescription.getUuid());

		openTreatmentEditForm(treatment);
		DateTimeField treatmentDate = openedForm(TreatmentForm.class).getField(TreatmentDto.TREATMENT_DATE_TIME);

		treatmentDate.setValue(dateTime(issueDay.minusDays(1), 10, 0));
		assertTrue(treatmentDate.isValid());
	}

	// ---------------------------------------------------------------------------------------------------------------------------
	// helpers
	// ---------------------------------------------------------------------------------------------------------------------------

	/**
	 * A prescription of the test case that is not saved, issued on the given date ({@code null} for none).
	 */
	private PrescriptionDto prescription(Date prescriptionDate) {

		PrescriptionDto prescription = PrescriptionDto.buildPrescription(caze.getTherapy().toReference());
		prescription.setPrescriptionDate(prescriptionDate);
		return prescription;
	}

	private PrescriptionDto savedPrescription(Date prescriptionDate) {
		return creator.createPrescription(caze, p -> p.setPrescriptionDate(prescriptionDate));
	}

	/**
	 * Saves a treatment of the test case on the given date, linked to the prescription ({@code null} for a treatment without one).
	 */
	private TreatmentDto savedTreatment(PrescriptionDto prescription, Date treatmentDateTime) {

		return creator.createTreatment(caze, t -> {
			t.setPrescription(prescription != null ? prescription.toReference() : null);
			t.setTreatmentDateTime(treatmentDateTime);
		});
	}

	/**
	 * Same arguments as TherapyController#openPrescriptionCreateForm (new) and #openPrescriptionEditForm (saved).
	 */
	private PrescriptionForm createPrescriptionForm(boolean create, PrescriptionDto prescription) {

		PrescriptionForm form = new PrescriptionForm(create, false, false, true);
		form.setValue(prescription);
		return form;
	}

	/**
	 * Same order as TherapyController#openTreatmentCreateForm: the value is set first, then the rule of the prescription is added.
	 */
	private TreatmentForm createTreatmentForm(boolean create, TreatmentDto treatment, PrescriptionDto prescription) {

		TreatmentForm form = new TreatmentForm(create, false, true);
		form.setValue(treatment);
		if (prescription != null) {
			form.addPrescriptionDateValidator(prescription);
		}
		return form;
	}

	private void openTreatmentEditForm(TreatmentDto treatment) {

		TreatmentIndexDto index = getTreatmentFacade().getIndexList(new TreatmentCriteria().therapy(caze.getTherapy().toReference()))
			.stream()
			.filter(t -> treatment.getUuid().equals(t.getUuid()))
			.findFirst()
			.orElse(null);
		assertNotNull(index, "precondition: the treatment is listed");

		// same flags as TreatmentGrid for a user who may edit and delete treatments and prescriptions
		new TherapyController().openTreatmentEditForm(index, () -> {
		}, true, true, true, true);
	}

	/**
	 * The form in the popup the controller opened last: TherapyController wraps it in a CommitDiscardWrapperComponent and shows it
	 * with VaadinUiUtil#showModalPopupWindow, which calls UI#addWindow.
	 */
	private <F> F openedForm(Class<F> formType) {

		ArgumentCaptor<Window> window = ArgumentCaptor.forClass(Window.class);
		verify(ui, atLeastOnce()).addWindow(window.capture());
		Component content = window.getValue().getContent();
		assertTrue(content instanceof CommitDiscardWrapperComponent, "the popup must contain the commit/discard wrapper");
		Component form = ((CommitDiscardWrapperComponent<?>) content).getWrappedComponent();
		assertTrue(formType.isInstance(form), "the popup must contain a " + formType.getSimpleName());
		return formType.cast(form);
	}

	/**
	 * All error messages the field shows, also when several rules fail at once; empty if it is valid.
	 */
	private List<String> messages(Field<?> field) {

		List<String> messages = new ArrayList<>();
		try {
			field.validate();
		} catch (InvalidValueException e) {
			collectMessages(e, messages);
		}
		return messages;
	}

	private void collectMessages(InvalidValueException exception, List<String> messages) {

		if (StringUtils.isNotEmpty(exception.getMessage())) {
			messages.add(exception.getMessage());
		}
		if (exception.getCauses() != null) {
			for (InvalidValueException cause : exception.getCauses()) {
				collectMessages(cause, messages);
			}
		}
	}

	private String beforeDate(Field<?> field, String otherCaption) {
		return I18nProperties.getValidationError(Validations.beforeDate, field.getCaption(), otherCaption);
	}

	private String afterDate(Field<?> field, String otherCaption) {
		return I18nProperties.getValidationError(Validations.afterDate, field.getCaption(), otherCaption);
	}

	/**
	 * E.g. "Date prescription issued has to be before or on the same day as Treatment date & time (12/10/2026)".
	 */
	private String beforeFirstTreatment(Field<?> prescriptionDate, Date firstTreatment) {
		return beforeDate(
			prescriptionDate,
			I18nProperties.getPrefixCaption(TreatmentDto.I18N_PREFIX, TreatmentDto.TREATMENT_DATE_TIME) + " ("
				+ DateFormatHelper.formatDate(firstTreatment) + ")");
	}

	/**
	 * E.g. "Treatment date & time has to be after or on the same day as Date prescription issued (12/8/2026)".
	 */
	private String afterIssueDate(Field<?> treatmentDate, Date issueDate) {
		return afterDate(
			treatmentDate,
			I18nProperties.getPrefixCaption(PrescriptionDto.I18N_PREFIX, PrescriptionDto.PRESCRIPTION_DATE) + " ("
				+ DateFormatHelper.formatDate(issueDate) + ")");
	}

	private Date date(LocalDate localDate) {
		return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}

	private Date dateTime(LocalDate localDate, int hour, int minute) {
		return Date.from(LocalDateTime.of(localDate, LocalTime.of(hour, minute)).atZone(ZoneId.systemDefault()).toInstant());
	}
}
