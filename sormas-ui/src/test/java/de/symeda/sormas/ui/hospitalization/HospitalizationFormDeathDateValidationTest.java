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

package de.symeda.sormas.ui.hospitalization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.vaadin.server.ErrorMessage;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.ErrorLevel;
import com.vaadin.ui.AbstractComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Field;
import com.vaadin.v7.ui.TextField;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.hospitalization.HospitalizationDto;
import de.symeda.sormas.api.hospitalization.PreviousHospitalizationDto;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.PresentCondition;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.backend.TestDataCreator;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.UserProvider;
import de.symeda.sormas.ui.utils.CommitDiscardWrapperComponent;
import de.symeda.sormas.ui.utils.DateFormatHelper;
import de.symeda.sormas.ui.utils.NullableOptionGroup;
import de.symeda.sormas.ui.utils.SormasDefaultConverterFactory;
import de.symeda.sormas.ui.utils.ViewMode;

/**
 * #13414 - The person's date of death is decisive: when it is set, no admission, isolation or ICU start may be after it (the
 * same day is allowed, a patient can die in hospital). Discharge and ICU end after it, and an already saved "currently
 * hospitalized" = YES, only get a warning. Without a date of death, a dead or buried person only gets a warning. The case
 * uses RSV, because only then the ICU and "still hospitalized" fields are shown.
 * Dates are relative to today, so that the future-date validator never interferes: with today = 8 Dec 2026, the date of death
 * is 1 Dec 2026.
 */
class HospitalizationFormDeathDateValidationTest extends AbstractUiBeanTest {

	private final LocalDate today = LocalDate.now();
	private final LocalDate deathDay = today.minusDays(7);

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
		UI ui = mock(UI.class, withSettings().extraInterfaces(UserProvider.HasUserProvider.class));
		when(((UserProvider.HasUserProvider) ui).getUserProvider()).thenReturn(new UserProvider());
		UI.setCurrent(ui);

		// created by the StartupShutdownService on a real server
		getFacilityService().createConstantFacilities();
		getPointOfEntryService().createConstantPointsOfEntry();

		TestDataCreator.RDCF rdcf = creator.createRDCF();
		caze = creator.createCase(
			user.toReference(),
			creator.createPerson().toReference(),
			Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
			CaseClassification.SUSPECT,
			InvestigationStatus.PENDING,
			date(deathDay.minusDays(30)),
			rdcf);
	}

	@AfterEach
	void resetVaadinSession() {
		VaadinSession.setCurrent(null);
	}

	// Dead, death 1 Dec, admission 1 Dec -> allowed (admitted and died the same day)
	@Test
	void admissionOnTheDayOfDeathIsAllowed() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		DateField admissionDate = admit(createForm());

		admissionDate.setValue(date(deathDay));

		assertTrue(admissionDate.isValid());
	}

	// Dead, death 1 Dec, admission 25 Nov, discharge 1 Dec -> allowed (died in hospital)
	@Test
	void dischargeOnTheDayOfDeathIsAllowed() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		DateField admissionDate = admit(form);
		DateField dischargeDate = form.getField(HospitalizationDto.DISCHARGE_DATE);

		admissionDate.setValue(date(deathDay.minusDays(6)));
		dischargeDate.setValue(date(deathDay));

		assertTrue(admissionDate.isValid());
		assertTrue(dischargeDate.isValid());
	}

	// Dead, death 1 Dec, admission 25 Nov, discharge 2 Dec (recorded on the next day) -> warning, saved
	@Test
	void dischargeAfterTheDayOfDeathOnlyWarns() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		admit(form).setValue(date(deathDay.minusDays(6)));
		DateField dischargeDate = form.getField(HospitalizationDto.DISCHARGE_DATE);

		dischargeDate.setValue(date(deathDay.plusDays(1)));

		assertTrue(dischargeDate.isValid());
		assertTrue(form.getFieldGroup().isValid(), "saving must stay possible");
		assertWarning(dischargeDate, expectedAfterDeathWarning(dischargeDate.getCaption(), deathDay));

		dischargeDate.setValue(date(deathDay));
		assertNull(dischargeDate.getComponentError(), "no warning for a discharge on the day of death");
	}

	// Dead, death 1 Dec, ICU 25 Nov - 3 Dec -> ICU end only warns
	@Test
	void icuEndAfterTheDayOfDeathOnlyWarns() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		admit(form).setValue(date(deathDay.minusDays(6)));
		NullableOptionGroup intensiveCareUnit = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField icuStart = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_END);

		icuStart.setValue(date(deathDay.minusDays(6)));
		icuEnd.setValue(date(deathDay.plusDays(2)));

		assertTrue(icuEnd.isValid());
		assertWarning(icuEnd, expectedAfterDeathWarning(icuEnd.getCaption(), deathDay));
	}

	// Admitted and died on the same day, discharge recorded on the next day: admitted YES, currently hospitalized NO
	@Test
	void admittedAndDiedOnTheSameDayCanBeSaved() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		NullableOptionGroup currentlyHospitalized = form.getField(HospitalizationDto.CURRENTLY_HOSPITALIZED);
		DateField admissionDate = admit(form);
		DateField dischargeDate = form.getField(HospitalizationDto.DISCHARGE_DATE);

		currentlyHospitalized.setNullableValue(YesNoUnknown.NO);
		admissionDate.setValue(date(deathDay));
		dischargeDate.setValue(date(deathDay.plusDays(1)));

		assertTrue(form.getFieldGroup().isValid(), "saving must be possible");
		assertWarning(dischargeDate, expectedAfterDeathWarning(dischargeDate.getCaption(), deathDay));
	}

	// Currently hospitalized YES saved before the person was marked as dead -> warning, saved
	@Test
	void alreadySavedCurrentlyHospitalizedOnlyWarns() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		current.getHospitalization().setAdmittedToHealthFacility(YesNoUnknown.YES);
		current.getHospitalization().setCurrentlyHospitalized(YesNoUnknown.YES);
		current.getHospitalization().setAdmissionDate(date(deathDay.minusDays(6)));
		HospitalizationForm form = createForm(current);
		NullableOptionGroup currentlyHospitalized = form.getField(HospitalizationDto.CURRENTLY_HOSPITALIZED);
		assumeTrue(currentlyHospitalized.isVisible() && currentlyHospitalized.isEnabled(), "currently hospitalized is not shown");

		assertTrue(currentlyHospitalized.isValid());
		assertTrue(form.getFieldGroup().isValid(), "saving must stay possible");
		assertWarning(
			currentlyHospitalized,
			I18nProperties.getValidationError(Validations.deceasedPersonHospitalizedNowSoft, currentlyHospitalized.getCaption()));

		currentlyHospitalized.setNullableValue(YesNoUnknown.NO);
		assertNull(currentlyHospitalized.getComponentError(), "the warning disappears with NO");
	}

	// Dead, death today, admission today -> allowed
	@Test
	void admissionTodayWithDeathTodayIsAllowed() {

		setPerson(PresentCondition.DEAD, date(today), null);
		DateField admissionDate = admit(createForm());

		admissionDate.setValue(date(today));

		assertTrue(admissionDate.isValid());
	}

	// Dead, death 1 Dec, admission 10 Oct -> allowed; 2 Dec -> blocked with the date of death in the message
	@Test
	void admissionAfterTheDayOfDeathIsBlocked() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		DateField admissionDate = admit(form);

		admissionDate.setValue(date(deathDay.minusDays(52)));
		assertTrue(admissionDate.isValid());

		admissionDate.setValue(date(deathDay.plusDays(1)));
		assertFalse(admissionDate.isValid());
		InvalidValueException exception = assertThrows(InvalidValueException.class, admissionDate::validate);
		assertEquals(expectedSingleDeathMessage(deathDay, null, admissionDate.getCaption()), findMessage(exception));

		// same wrapper as CaseController#getHospitalizationComponent, which saves the case in a commit listener
		CommitDiscardWrapperComponent<HospitalizationForm> editView = new CommitDiscardWrapperComponent<>(form, form.getFieldGroup());
		assertThrows(InvalidValueException.class, editView::commit, "saving must fail like on the Hospitalization tab");
	}

	// Dead / Buried / case outcome Deceased -> currently hospitalized YES blocked
	@Test
	void deadPersonCannotBeCurrentlyHospitalized() {

		setPerson(PresentCondition.DEAD, null, null);
		assertCurrentlyHospitalizedBlocked(createForm());
	}

	@Test
	void buriedPersonCannotBeCurrentlyHospitalized() {

		setPerson(PresentCondition.BURIED, null, null);
		assertCurrentlyHospitalizedBlocked(createForm());
	}

	@Test
	void caseOutcomeDeceasedCannotBeCurrentlyHospitalized() {

		setPerson(PresentCondition.ALIVE, null, null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		current.setOutcome(CaseOutcome.DECEASED);
		assertCurrentlyHospitalizedBlocked(createForm(current));
	}

	// Dead or Buried -> still hospitalized YES blocked
	@Test
	void deadPersonCannotBeStillHospitalized() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		admit(form);
		NullableOptionGroup stillHospitalized = form.getField(HospitalizationDto.STILL_HOSPITALIZED);
		assumeTrue(stillHospitalized.isVisible() && stillHospitalized.isEnabled(), "still hospitalized is not shown");

		stillHospitalized.setNullableValue(YesNoUnknown.YES);

		assertFalse(stillHospitalized.isValid());
		InvalidValueException exception = assertThrows(InvalidValueException.class, stillHospitalized::validate);
		assertEquals(expectedSingleDeathMessage(deathDay, Validations.deceasedPersonStillHospitalized), findMessage(exception));
	}

	// Dead, death 1 Dec, ICU start 2 Dec -> blocked
	@Test
	void icuStartAfterTheDayOfDeathIsBlocked() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		admit(form).setValue(date(deathDay.minusDays(6)));
		NullableOptionGroup intensiveCareUnit = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField icuStart = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_START);

		icuStart.setValue(date(deathDay.plusDays(1)));

		assertFalse(icuStart.isValid());
		InvalidValueException exception = assertThrows(InvalidValueException.class, icuStart::validate);
		assertEquals(expectedSingleDeathMessage(deathDay, null, icuStart.getCaption()), findMessage(exception));
	}

	// Dead, death 1 Dec, isolated YES, isolation 2 Dec -> blocked
	@Test
	void isolationAfterTheDayOfDeathIsBlocked() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		admit(form);
		NullableOptionGroup isolated = form.getField(HospitalizationDto.ISOLATED);
		isolated.setNullableValue(YesNoUnknown.YES);
		DateField isolationDate = form.getField(HospitalizationDto.ISOLATION_DATE);

		isolationDate.setValue(date(deathDay.plusDays(1)));

		assertFalse(isolationDate.isValid());
		InvalidValueException exception = assertThrows(InvalidValueException.class, isolationDate::validate);
		assertEquals(expectedSingleDeathMessage(deathDay, null, isolationDate.getCaption()), findMessage(exception));
	}

	// Dead, death 1 Dec, previous hospitalization admission 3 Dec -> blocked; 25 Nov -> allowed
	@Test
	void previousHospitalizationAfterTheDayOfDeathIsBlocked() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		PreviousHospitalizationEditForm form = new PreviousHospitalizationEditForm(
			true,
			FieldVisibilityCheckers.withCountry(getConfigFacade().getCountryLocale()),
			UiFieldAccessCheckers.getNoop());
		// same as PreviousHospitalizationsField#editEntry with the rules set by HospitalizationForm
		form.addDeathDateValidators(new HospitalizationDeathDateRules(current, getPersonFacade().getByUuid(current.getPerson().getUuid())));
		form.setValue(PreviousHospitalizationDto.build(current));
		DateField admissionDate = form.getField(PreviousHospitalizationDto.ADMISSION_DATE);

		admissionDate.setValue(date(deathDay.minusDays(6)));
		assertTrue(admissionDate.isValid());

		admissionDate.setValue(date(deathDay.plusDays(2)));
		assertFalse(admissionDate.isValid());
		InvalidValueException exception = assertThrows(InvalidValueException.class, admissionDate::validate);
		assertEquals(expectedSingleDeathMessage(deathDay, null, admissionDate.getCaption()), findMessage(exception));
	}

	// Dead, death 1 Dec, previous hospitalization with ICU YES, ICU start 2 Dec and ICU end 2 Dec -> "Done" must not save.
	// Before the fix, the passing check "ICU start <= ICU end" set "invalid committed" on the ICU start, so the error was shown
	// but the value was saved anyway.
	@Test
	void previousHospitalizationIcuStartAfterTheDayOfDeathCannotBeSaved() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		PreviousHospitalizationEditForm form = createPreviousHospitalizationForm();
		NullableOptionGroup intensiveCareUnit = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField icuStart = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END);
		assumeTrue(icuStart.isVisible() && icuEnd.isVisible(), "the ICU dates are not shown");

		icuStart.setValue(date(deathDay.plusDays(1)));
		icuEnd.setValue(date(deathDay.plusDays(1)));

		assertFalse(icuStart.isValid());
		InvalidValueException fieldException = assertThrows(InvalidValueException.class, icuStart::commit, "the ICU start must not be saved");
		assertEquals(expectedSingleDeathMessage(deathDay, null, icuStart.getCaption()), findMessage(fieldException));

		// same wrapper as PreviousHospitalizationsField#editEntry ("Done"); region, district and hospital are empty as well, so
		// the death message must be among the causes
		CommitDiscardWrapperComponent<PreviousHospitalizationEditForm> editView =
			new CommitDiscardWrapperComponent<>(form, form.getFieldGroup());
		InvalidValueException commitException = assertThrows(InvalidValueException.class, editView::commit);
		assertTrue(
			editView.extractCauses(commitException)
				.stream()
				.map(this::findMessage)
				.anyMatch(expectedSingleDeathMessage(deathDay, null, icuStart.getCaption())::equals),
			"the date-of-death message must block saving");
	}

	// Dead, death 1 Dec, ICU start 30 Nov and ICU end 2 Dec -> ICU start is saved, ICU end only warns
	@Test
	void previousHospitalizationIcuStartBeforeTheDayOfDeathCanBeSaved() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		PreviousHospitalizationEditForm form = createPreviousHospitalizationForm();
		NullableOptionGroup intensiveCareUnit = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField icuStart = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END);
		assumeTrue(icuStart.isVisible() && icuEnd.isVisible(), "the ICU dates are not shown");

		icuStart.setValue(date(deathDay.minusDays(1)));
		icuEnd.setValue(date(deathDay.plusDays(1)));

		assertTrue(icuStart.isValid());
		icuStart.commit();
		assertTrue(icuEnd.isValid());
		icuEnd.commit();
		assertWarning(icuEnd, expectedAfterDeathWarning(icuEnd.getCaption(), deathDay));
	}

	// Alive, admission 20 Nov, ICU start 18 Nov, ICU end 25 Nov -> ICU start before admission must not be saved, although
	// "ICU start <= ICU end" passes (same "invalid committed" problem, also without a date of death)
	@Test
	void previousHospitalizationIcuStartBeforeAdmissionCannotBeSaved() {

		setPerson(PresentCondition.ALIVE, null, null);
		PreviousHospitalizationEditForm form = createPreviousHospitalizationForm();
		NullableOptionGroup intensiveCareUnit = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField admissionDate = form.getField(PreviousHospitalizationDto.ADMISSION_DATE);
		DateField icuStart = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END);
		assumeTrue(icuStart.isVisible() && icuEnd.isVisible(), "the ICU dates are not shown");

		admissionDate.setValue(date(deathDay.minusDays(11)));
		icuStart.setValue(date(deathDay.minusDays(13)));
		icuEnd.setValue(date(deathDay.minusDays(6)));

		assertFalse(icuStart.isValid());
		assertThrows(InvalidValueException.class, icuStart::commit, "the ICU start before the admission must not be saved");
	}

	// Alive, ICU start 25 Nov, ICU end 23 Nov, discharge 29 Nov -> ICU end before ICU start must not be saved, although
	// "ICU end <= discharge" passes
	@Test
	void previousHospitalizationIcuEndBeforeIcuStartCannotBeSaved() {

		setPerson(PresentCondition.ALIVE, null, null);
		PreviousHospitalizationEditForm form = createPreviousHospitalizationForm();
		NullableOptionGroup intensiveCareUnit = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField dischargeDate = form.getField(PreviousHospitalizationDto.DISCHARGE_DATE);
		DateField icuStart = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END);
		assumeTrue(icuStart.isVisible() && icuEnd.isVisible(), "the ICU dates are not shown");

		dischargeDate.setValue(date(deathDay.minusDays(2)));
		icuStart.setValue(date(deathDay.minusDays(6)));
		icuEnd.setValue(date(deathDay.minusDays(8)));

		assertFalse(icuEnd.isValid());
		assertThrows(InvalidValueException.class, icuEnd::commit, "the ICU end before the ICU start must not be saved");
	}

	// #14533: Alive, admission 20 Nov, no ICU start, ICU end 18 Nov -> must not be saved; ICU end 20 Nov -> allowed
	@Test
	void previousHospitalizationIcuEndBeforeAdmissionWithoutIcuStartCannotBeSaved() {

		setPerson(PresentCondition.ALIVE, null, null);
		PreviousHospitalizationEditForm form = createPreviousHospitalizationForm();
		NullableOptionGroup intensiveCareUnit = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField admissionDate = form.getField(PreviousHospitalizationDto.ADMISSION_DATE);
		DateField icuEnd = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END);

		admissionDate.setValue(date(deathDay.minusDays(11)));
		icuEnd.setValue(date(deathDay.minusDays(13)));
		assertThrows(InvalidValueException.class, icuEnd::commit, "the ICU end before the admission must not be saved");

		icuEnd.setValue(date(deathDay.minusDays(11)));
		assertTrue(icuEnd.isValid(), "the day of admission is allowed");
	}

	// #13446: Alive, admission 20 Nov, isolation 19 Nov -> must not be saved; isolation 20 Nov -> allowed
	@Test
	void previousHospitalizationIsolationBeforeAdmissionCannotBeSaved() {

		setPerson(PresentCondition.ALIVE, null, null);
		PreviousHospitalizationEditForm form = createPreviousHospitalizationForm();
		NullableOptionGroup isolated = form.getField(PreviousHospitalizationDto.ISOLATED);
		isolated.setNullableValue(YesNoUnknown.YES);
		DateField admissionDate = form.getField(PreviousHospitalizationDto.ADMISSION_DATE);
		DateField isolationDate = form.getField(PreviousHospitalizationDto.ISOLATION_DATE);

		admissionDate.setValue(date(deathDay.minusDays(11)));
		isolationDate.setValue(date(deathDay.minusDays(12)));
		assertThrows(InvalidValueException.class, isolationDate::commit, "the isolation before the admission must not be saved");

		isolationDate.setValue(date(deathDay.minusDays(11)));
		assertTrue(isolationDate.isValid(), "the day of admission is allowed");
	}

	// #14533: current hospitalization, only one ICU date entered: ICU end before admission and ICU start after discharge -> blocked
	@Test
	void singleIcuDateOutsideTheHospitalizationIsBlocked() {

		setPerson(PresentCondition.ALIVE, null, null);
		HospitalizationForm form = createForm();
		admit(form).setValue(date(deathDay.minusDays(11)));
		DateField dischargeDate = form.getField(HospitalizationDto.DISCHARGE_DATE);
		dischargeDate.setValue(date(deathDay.minusDays(5)));
		NullableOptionGroup intensiveCareUnit = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField icuStart = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_END);

		icuEnd.setValue(date(deathDay.minusDays(13)));
		assertFalse(icuEnd.isValid(), "ICU end before the admission");
		icuEnd.setValue(null);

		icuStart.setValue(date(deathDay.minusDays(4)));
		assertFalse(icuStart.isValid(), "ICU start after the discharge");
		icuStart.setValue(date(deathDay.minusDays(5)));
		assertTrue(icuStart.isValid(), "the day of discharge is allowed");
	}

	// #14533: current hospitalization, ICU 23 Nov - 25 Nov -> 3; ICU end changed to 21 Nov -> stays 3 instead of -1
	@Test
	void icuLengthOfStayIsNeverNegative() {

		setPerson(PresentCondition.ALIVE, null, null);
		HospitalizationForm form = createForm();
		admit(form);
		NullableOptionGroup intensiveCareUnit = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField icuStart = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_END);
		TextField icuLengthOfStay = form.getField(HospitalizationDto.ICU_LENGTH_OF_STAY);

		icuStart.setValue(date(deathDay.minusDays(8)));
		icuEnd.setValue(date(deathDay.minusDays(6)));
		assertEquals("3", icuLengthOfStay.getValue());

		icuEnd.setValue(date(deathDay.minusDays(10)));
		assertEquals("3", icuLengthOfStay.getValue());
		assertFalse(icuEnd.isValid());

		icuEnd.setValue(null);
		assertTrue(StringUtils.isEmpty(icuLengthOfStay.getValue()), "removing the wrong ICU end removes the calculated length");
	}

	// Current hospitalization saved with ICU 23 Nov - 25 Nov and length 3 -> ICU end removed: length empty, also after saving; ICU
	// end entered again -> 3; ICU start removed -> empty
	@Test
	void calculatedIcuLengthOfStayIsRemovedWithAnIcuDate() {

		setPerson(PresentCondition.ALIVE, null, null);
		HospitalizationForm form = createForm(caseWithSavedIcuStay(3));
		DateField icuStart = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_END);
		TextField icuLengthOfStay = form.getField(HospitalizationDto.ICU_LENGTH_OF_STAY);
		assertEquals("3", icuLengthOfStay.getValue(), "precondition: the saved length is shown");

		icuEnd.setValue(null);
		assertTrue(StringUtils.isEmpty(icuLengthOfStay.getValue()), "no length without an ICU end");
		icuLengthOfStay.commit();
		assertNull(form.getValue().getIcuLengthOfStay(), "the removed length is saved as empty");

		icuEnd.setValue(date(deathDay.minusDays(6)));
		assertEquals("3", icuLengthOfStay.getValue());

		icuStart.setValue(null);
		assertTrue(StringUtils.isEmpty(icuLengthOfStay.getValue()), "no length without an ICU start");
	}

	// Current hospitalization saved with ICU start 23 Nov, no ICU end and length 5 entered by hand -> 5 is kept when the ICU start
	// is removed or entered again
	@Test
	void manualIcuLengthOfStayIsKeptWithoutBothIcuDates() {

		setPerson(PresentCondition.ALIVE, null, null);
		CaseDataDto current = caseWithSavedIcuStay(5);
		current.getHospitalization().setIntensiveCareUnitEnd(null);
		HospitalizationForm form = createForm(current);
		DateField icuStart = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_START);
		TextField icuLengthOfStay = form.getField(HospitalizationDto.ICU_LENGTH_OF_STAY);
		assertEquals("5", icuLengthOfStay.getValue(), "opening the form keeps the length");

		icuStart.setValue(null);
		assertEquals("5", icuLengthOfStay.getValue());

		icuStart.setValue(date(deathDay.minusDays(8)));
		assertEquals("5", icuLengthOfStay.getValue());
	}

	// #13446: current hospitalization, admission 20 Nov, isolation 19 Nov -> blocked; isolation 20 Nov -> allowed
	@Test
	void isolationBeforeAdmissionIsBlocked() {

		setPerson(PresentCondition.ALIVE, null, null);
		HospitalizationForm form = createForm();
		admit(form).setValue(date(deathDay.minusDays(11)));
		NullableOptionGroup isolated = form.getField(HospitalizationDto.ISOLATED);
		isolated.setNullableValue(YesNoUnknown.YES);
		DateField isolationDate = form.getField(HospitalizationDto.ISOLATION_DATE);

		isolationDate.setValue(date(deathDay.minusDays(12)));
		assertFalse(isolationDate.isValid());

		isolationDate.setValue(date(deathDay.minusDays(11)));
		assertTrue(isolationDate.isValid());
	}

	// #13446: isolation before admission saved earlier, "admitted" not answered -> the fields are locked and must not block saving
	@Test
	void lockedOldIsolationBeforeAdmissionDoesNotBlockSaving() {

		setPerson(PresentCondition.ALIVE, null, null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		current.getHospitalization().setAdmittedToHealthFacility(null);
		current.getHospitalization().setCurrentlyHospitalized(null);
		current.getHospitalization().setAdmissionDate(date(deathDay.minusDays(11)));
		current.getHospitalization().setIsolated(YesNoUnknown.YES);
		current.getHospitalization().setIsolationDate(date(deathDay.minusDays(12)));
		HospitalizationForm form = createForm(current);
		DateField isolationDate = form.getField(HospitalizationDto.ISOLATION_DATE);
		assertFalse(isolationDate.isEnabled(), "precondition: the isolation date is locked");
		assertNotNull(isolationDate.getValue(), "precondition: the old isolation date is kept");

		assertTrue(isolationDate.isValid());
		assertTrue(form.getFieldGroup().isValid(), "saving must stay possible");
	}

	// #13446: left against advice YES, then discharge in 3 days -> answer removed and locked; discharge today -> can be answered
	@Test
	void leftAgainstAdviceIsLockedForAPlannedDischarge() {

		setPerson(PresentCondition.ALIVE, null, null);
		HospitalizationForm form = createForm();
		admit(form);
		NullableOptionGroup leftAgainstAdvice = form.getField(HospitalizationDto.LEFT_AGAINST_ADVICE);
		DateField dischargeDate = form.getField(HospitalizationDto.DISCHARGE_DATE);
		leftAgainstAdvice.setNullableValue(YesNoUnknown.YES);

		dischargeDate.setValue(date(today.plusDays(3)));
		assertTrue(dischargeDate.isValid(), "a discharge can be planned");
		assertFalse(leftAgainstAdvice.isEnabled());
		assertNull(leftAgainstAdvice.getNullableValue());

		dischargeDate.setValue(date(today));
		assertTrue(leftAgainstAdvice.isEnabled());
	}

	// #13446: discharge in 3 days and left against advice YES already saved -> opening the form locks the answer but keeps it
	@Test
	void savedLeftAgainstAdviceIsKeptWhenTheFormIsOpened() {

		setPerson(PresentCondition.ALIVE, null, null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		current.getHospitalization().setAdmittedToHealthFacility(YesNoUnknown.YES);
		current.getHospitalization().setDischargeDate(date(today.plusDays(3)));
		current.getHospitalization().setLeftAgainstAdvice(YesNoUnknown.YES);

		NullableOptionGroup leftAgainstAdvice = createForm(current).getField(HospitalizationDto.LEFT_AGAINST_ADVICE);

		assertFalse(leftAgainstAdvice.isEnabled());
		assertEquals(YesNoUnknown.YES, leftAgainstAdvice.getNullableValue());
	}

	// Previous hospitalization, ICU 23 Nov - 25 Nov -> length of stay 3 (both days included); 25 Nov - 25 Nov -> 1
	@Test
	void previousHospitalizationIcuLengthOfStayIsCalculated() {

		setPerson(PresentCondition.ALIVE, null, null);
		PreviousHospitalizationEditForm form = createPreviousHospitalizationForm();
		NullableOptionGroup intensiveCareUnit = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField icuStart = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END);
		TextField icuLengthOfStay = form.getField(PreviousHospitalizationDto.ICU_LENGTH_OF_STAY);
		assumeTrue(icuStart.isVisible() && icuEnd.isVisible() && icuLengthOfStay.isVisible(), "the ICU fields are not shown");

		icuStart.setValue(date(deathDay.minusDays(8)));
		assertTrue(StringUtils.isEmpty(icuLengthOfStay.getValue()), "no length without an ICU end");

		icuEnd.setValue(date(deathDay.minusDays(6)));
		assertEquals("3", icuLengthOfStay.getValue());

		icuStart.setValue(date(deathDay.minusDays(6)));
		assertEquals("1", icuLengthOfStay.getValue());

		icuLengthOfStay.commit();
		assertEquals(Integer.valueOf(1), form.getValue().getIcuLengthOfStay(), "the length is saved as a number");
	}

	// ICU end before ICU start -> the length is left as it is (no negative or 0 days); ICU end removed -> the length is removed;
	// a length entered by hand without an ICU end is kept when the ICU start is removed
	@Test
	void previousHospitalizationIcuLengthOfStayWithoutValidDates() {

		setPerson(PresentCondition.ALIVE, null, null);
		PreviousHospitalizationEditForm form = createPreviousHospitalizationForm();
		NullableOptionGroup intensiveCareUnit = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT);
		intensiveCareUnit.setNullableValue(YesNoUnknown.YES);
		DateField icuStart = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START);
		DateField icuEnd = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END);
		TextField icuLengthOfStay = form.getField(PreviousHospitalizationDto.ICU_LENGTH_OF_STAY);
		assumeTrue(icuStart.isVisible() && icuEnd.isVisible() && icuLengthOfStay.isVisible(), "the ICU fields are not shown");

		icuStart.setValue(date(deathDay.minusDays(8)));
		icuEnd.setValue(date(deathDay.minusDays(6)));
		assertEquals("3", icuLengthOfStay.getValue());

		icuEnd.setValue(date(deathDay.minusDays(10)));
		assertEquals("3", icuLengthOfStay.getValue(), "an ICU end before the start must not give 0 or negative days");

		icuEnd.setValue(null);
		assertTrue(StringUtils.isEmpty(icuLengthOfStay.getValue()), "a removed date removes the calculated length");

		icuLengthOfStay.setValue("5");
		icuStart.setValue(null);
		assertEquals("5", icuLengthOfStay.getValue(), "a length entered by hand is kept");
	}

	// Saved previous hospitalization with ICU 23 Nov - 25 Nov but without length (saved before this calculation existed) ->
	// opening it shows 3
	@Test
	void savedPreviousHospitalizationGetsIcuLengthOfStayWhenOpened() {

		setPerson(PresentCondition.ALIVE, null, null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		PreviousHospitalizationDto saved = PreviousHospitalizationDto.build(current);
		saved.setIntensiveCareUnit(YesNoUnknown.YES);
		saved.setIntensiveCareUnitStart(date(deathDay.minusDays(8)));
		saved.setIntensiveCareUnitEnd(date(deathDay.minusDays(6)));
		saved.setIcuLengthOfStay(null);

		PreviousHospitalizationEditForm form = new PreviousHospitalizationEditForm(
			false,
			FieldVisibilityCheckers.withCountry(getConfigFacade().getCountryLocale()),
			UiFieldAccessCheckers.getNoop());
		form.setValue(saved);
		TextField icuLengthOfStay = form.getField(PreviousHospitalizationDto.ICU_LENGTH_OF_STAY);
		assumeTrue(icuLengthOfStay.isVisible(), "the ICU length of stay is not shown");

		assertEquals("3", icuLengthOfStay.getValue());
	}

	// Admission 2 Dec saved before the date of death 1 Dec was entered -> only a warning, saving stays possible. Changing it to
	// 3 Dec is blocked, back to 2 Dec only warns again. Symptom onset 28 Nov: when the admission is changed to 26 Nov, the hint
	// "admission before symptom onset" must stay, the removed death warning must not take it away.
	@Test
	void savedAdmissionDateAfterTheDayOfDeathOnlyWarns() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		current.getSymptoms().setOnsetDate(date(deathDay.minusDays(3)));
		current.getHospitalization().setAdmittedToHealthFacility(YesNoUnknown.YES);
		current.getHospitalization().setAdmissionDate(date(deathDay.plusDays(1)));
		HospitalizationForm form = createForm(current);
		DateField admissionDate = form.getField(HospitalizationDto.ADMISSION_DATE);
		assumeTrue(admissionDate.isVisible() && admissionDate.isEnabled(), "the date of admission is not editable");

		assertTrue(admissionDate.isValid());
		assertTrue(form.getFieldGroup().isValid(), "saving must stay possible");
		assertWarning(admissionDate, expectedAfterDeathWarning(admissionDate.getCaption(), deathDay));

		admissionDate.setValue(date(deathDay.plusDays(2)));
		assertFalse(admissionDate.isValid(), "a newly entered date after the date of death is blocked");

		admissionDate.setValue(date(deathDay.plusDays(1)));
		assertTrue(admissionDate.isValid());
		assertWarning(admissionDate, expectedAfterDeathWarning(admissionDate.getCaption(), deathDay));

		admissionDate.setValue(date(deathDay.minusDays(5)));
		assertTrue(admissionDate.isValid());
		ErrorMessage onsetHint = admissionDate.getComponentError();
		assertNotNull(onsetHint, "the hint about the symptom onset must not be removed");
		assertEquals(ErrorLevel.INFO, onsetHint.getErrorLevel());
	}

	// Previous hospitalization saved with ICU 2 Dec - 4 Dec, date of death 1 Dec entered later -> "Done" works with a warning;
	// changing the ICU start to 3 Dec (still before the ICU end) is blocked by the date of death
	@Test
	void savedPreviousHospitalizationIcuStartAfterTheDayOfDeathOnlyWarns() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		PreviousHospitalizationDto saved = PreviousHospitalizationDto.build(current);
		saved.setIntensiveCareUnit(YesNoUnknown.YES);
		saved.setIntensiveCareUnitStart(date(deathDay.plusDays(1)));
		saved.setIntensiveCareUnitEnd(date(deathDay.plusDays(3)));

		PreviousHospitalizationEditForm form = new PreviousHospitalizationEditForm(
			false,
			FieldVisibilityCheckers.withCountry(getConfigFacade().getCountryLocale()),
			UiFieldAccessCheckers.getNoop());
		form.addDeathDateValidators(
			new HospitalizationDeathDateRules(current, getPersonFacade().getByUuid(current.getPerson().getUuid())).copyForAnotherForm());
		form.setValue(saved);
		DateField icuStart = form.getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START);
		assumeTrue(icuStart.isVisible() && icuStart.isEnabled(), "the ICU start is not editable");

		assertTrue(icuStart.isValid());
		icuStart.commit();
		assertWarning(icuStart, expectedAfterDeathWarning(icuStart.getCaption(), deathDay));

		icuStart.setValue(date(deathDay.plusDays(2)));
		assertThrows(InvalidValueException.class, icuStart::commit, "a newly entered ICU start after the date of death is blocked");
	}

	// Dead, death 1 Dec, currently hospitalized YES and admission 2 Dec -> only one message, which names both fields
	@Test
	void deadPersonWithDateOfDeathGetsOnlyOneMessage() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		HospitalizationForm form = createForm();
		NullableOptionGroup currentlyHospitalized = form.getField(HospitalizationDto.CURRENTLY_HOSPITALIZED);
		assumeTrue(currentlyHospitalized.isVisible() && currentlyHospitalized.isEnabled(), "currently hospitalized is not shown");
		DateField admissionDate = admit(form);

		currentlyHospitalized.setNullableValue(YesNoUnknown.YES);
		admissionDate.setValue(date(deathDay.plusDays(1)));

		// the message is on the first breaking field only
		InvalidValueException exception = assertThrows(InvalidValueException.class, currentlyHospitalized::validate);
		assertEquals(
			expectedSingleDeathMessage(deathDay, Validations.deceasedPersonCurrentlyHospitalized, admissionDate.getCaption()),
			findMessage(exception));
		assertTrue(admissionDate.isValid(), "no second message for the date of admission");

		// same as the notification after "Save": exactly one message
		CommitDiscardWrapperComponent<HospitalizationForm> editView = new CommitDiscardWrapperComponent<>(form, form.getFieldGroup());
		InvalidValueException commitException = assertThrows(InvalidValueException.class, editView::commit);
		assertEquals(1, editView.extractCauses(commitException).size());

		// after correcting currently hospitalized, the date of admission carries the message
		currentlyHospitalized.setNullableValue(YesNoUnknown.NO);
		admit(form);
		admissionDate.setValue(date(deathDay.plusDays(1)));
		assertTrue(currentlyHospitalized.isValid());
		InvalidValueException admissionException = assertThrows(InvalidValueException.class, admissionDate::validate);
		assertEquals(expectedSingleDeathMessage(deathDay, null, admissionDate.getCaption()), findMessage(admissionException));
	}

	// Old data the user cannot change must not block saving: admission date stored, but "admitted" is NO -> field disabled
	@Test
	void disabledOldAdmissionDateAfterDeathDoesNotBlockSaving() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		current.getHospitalization().setAdmittedToHealthFacility(YesNoUnknown.NO);
		current.getHospitalization().setAdmissionDate(date(deathDay.plusDays(1)));
		HospitalizationForm form = createForm(current);
		DateField admissionDate = form.getField(HospitalizationDto.ADMISSION_DATE);
		assertFalse(admissionDate.isEnabled(), "precondition: the admission date is locked");

		assertTrue(admissionDate.isValid());
		assertTrue(form.getFieldGroup().isValid(), "saving must stay possible");
	}

	// Old data the user cannot see must not block saving: ICU dates are hidden for diseases other than RSV/GIA/CRYPTO
	@Test
	void hiddenOldIcuDateAfterDeathDoesNotBlockSaving() {

		setPerson(PresentCondition.DEAD, date(deathDay), null);
		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		current.setDisease(Disease.EVD);
		current.getHospitalization().setAdmittedToHealthFacility(YesNoUnknown.YES);
		current.getHospitalization().setIntensiveCareUnit(YesNoUnknown.YES);
		current.getHospitalization().setIntensiveCareUnitStart(date(deathDay.plusDays(1)));
		HospitalizationForm form = createForm(current);
		DateField icuStart = form.getField(HospitalizationDto.INTENSIVE_CARE_UNIT_START);
		assertFalse(icuStart.isVisible(), "precondition: the ICU start is hidden for EVD");

		assertTrue(icuStart.isValid());
		assertTrue(form.getFieldGroup().isValid(), "saving must stay possible");
	}

	// Any (also Alive), admission in the future -> blocked
	@Test
	void admissionInTheFutureIsBlocked() {

		setPerson(PresentCondition.ALIVE, null, null);
		DateField admissionDate = admit(createForm());

		admissionDate.setValue(date(today.plusDays(2)));

		assertFalse(admissionDate.isValid());
		InvalidValueException exception = assertThrows(InvalidValueException.class, admissionDate::validate);
		assertEquals(I18nProperties.getValidationError(Validations.futureDateStrict, admissionDate.getCaption()), findMessage(exception));
	}

	// Dead or Buried without date of death and burial, admitted YES, admission 20 Nov -> warning, saved
	@Test
	void deceasedWithoutDatesOnlyWarns() {

		setPerson(PresentCondition.BURIED, null, null);
		HospitalizationForm form = createForm();
		NullableOptionGroup admitted = form.getField(HospitalizationDto.ADMITTED_TO_HEALTH_FACILITY);
		DateField admissionDate = admit(form);

		admissionDate.setValue(date(deathDay.minusDays(11)));

		assertTrue(admitted.isValid());
		assertTrue(admissionDate.isValid());
		assertTrue(form.getFieldGroup().isValid(), "saving must stay possible");
		assertDeathDateUnknownWarning(admitted);
	}

	@Test
	void deceasedWithoutDatesAnsweredNoHasNoWarning() {

		setPerson(PresentCondition.DEAD, null, null);
		HospitalizationForm form = createForm();
		NullableOptionGroup admitted = form.getField(HospitalizationDto.ADMITTED_TO_HEALTH_FACILITY);

		admitted.setNullableValue(YesNoUnknown.YES);
		assertDeathDateUnknownWarning(admitted);

		admitted.setNullableValue(YesNoUnknown.NO);
		assertTrue(admitted.isValid());
		assertNull(admitted.getComponentError(), "the warning disappears with NO");
	}

	// Buried without date of death: the date of burial limits the dates, on the burial day only the warning is shown
	@Test
	void dateOfBurialIsTheLimitWithoutDateOfDeath() {

		LocalDate burialDay = deathDay;
		setPerson(PresentCondition.BURIED, null, date(burialDay));
		HospitalizationForm form = createForm();
		NullableOptionGroup admitted = form.getField(HospitalizationDto.ADMITTED_TO_HEALTH_FACILITY);
		DateField admissionDate = admit(form);

		admissionDate.setValue(date(burialDay));
		assertTrue(admissionDate.isValid());
		assertDeathDateUnknownWarning(admitted);

		admissionDate.setValue(date(burialDay.plusDays(1)));
		assertFalse(admissionDate.isValid());
	}

	// Unknown with a date of death 1 Dec, admission 2 Dec -> blocked: the date of death is decisive. Saving the person clears the
	// date of death for UNKNOWN and ALIVE (PersonFacadeEjb#cleanup), so such a person can only come from data saved another way;
	// the rules are therefore checked with a person that is not saved.
	@Test
	void dateOfDeathBlocksWithPresentConditionUnknown() {

		DateField admissionDate = dateFieldWithRules(PresentCondition.UNKNOWN, date(deathDay), "Date of admission");

		admissionDate.setValue(date(deathDay.plusDays(1)));

		// not DEAD or BURIED: every field keeps its own message
		assertFalse(admissionDate.isValid());
		InvalidValueException exception = assertThrows(InvalidValueException.class, admissionDate::validate);
		assertEquals(expectedDeathDateMessage("Date of admission", deathDay), findMessage(exception));
	}

	@Test
	void dateOfDeathBlocksWithPresentConditionAlive() {

		DateField admissionDate = dateFieldWithRules(PresentCondition.ALIVE, date(deathDay), "Date of admission");

		admissionDate.setValue(date(deathDay));
		assertTrue(admissionDate.isValid(), "the day of death is allowed");

		admissionDate.setValue(date(deathDay.plusDays(1)));
		assertFalse(admissionDate.isValid());
	}

	/**
	 * A date field outside any form with the rules for the case person, who is given the present condition and date of death
	 * without being saved.
	 */
	private DateField dateFieldWithRules(PresentCondition presentCondition, Date deathDate, String caption) {

		PersonDto person = getPersonFacade().getByUuid(caze.getPerson().getUuid());
		person.setPresentCondition(presentCondition);
		person.setDeathDate(deathDate);
		DateField dateField = new DateField(caption);
		new HospitalizationDeathDateRules(caze, person).addLatestDateValidator(dateField);
		return dateField;
	}

	@Test
	void livingPersonWithoutDatesIsNotRestricted() {

		setPerson(PresentCondition.ALIVE, null, null);
		HospitalizationForm form = createForm();
		NullableOptionGroup admitted = form.getField(HospitalizationDto.ADMITTED_TO_HEALTH_FACILITY);
		NullableOptionGroup currentlyHospitalized = form.getField(HospitalizationDto.CURRENTLY_HOSPITALIZED);
		DateField admissionDate = admit(form);

		admissionDate.setValue(date(today));
		currentlyHospitalized.setNullableValue(YesNoUnknown.YES);

		assertTrue(admissionDate.isValid());
		assertTrue(currentlyHospitalized.isValid());
		assertNull(admitted.getComponentError());
	}

	private void assertCurrentlyHospitalizedBlocked(HospitalizationForm form) {

		NullableOptionGroup currentlyHospitalized = form.getField(HospitalizationDto.CURRENTLY_HOSPITALIZED);
		assertNotNull(currentlyHospitalized, "precondition: the currently hospitalized field exists");
		assumeTrue(currentlyHospitalized.isVisible() && currentlyHospitalized.isEnabled(), "currently hospitalized is not shown");

		currentlyHospitalized.setNullableValue(YesNoUnknown.YES);

		assertFalse(currentlyHospitalized.isValid());
		InvalidValueException exception = assertThrows(InvalidValueException.class, currentlyHospitalized::validate);
		assertEquals(I18nProperties.getValidationError(Validations.deceasedPersonCurrentlyHospitalized), findMessage(exception));
	}

	private void assertDeathDateUnknownWarning(NullableOptionGroup admitted) {

		ErrorMessage warning = admitted.getComponentError();
		assertNotNull(warning, "the unknown date of death must be pointed out");
		assertEquals(ErrorLevel.WARNING, warning.getErrorLevel());
		assertTrue(
			plainText(warning).contains(I18nProperties.getValidationError(Validations.deceasedPersonDeathDateUnknownHospitalization)),
			plainText(warning));
	}

	private String expectedDeathDateMessage(String fieldCaption, LocalDate deathDay) {
		return I18nProperties.getValidationError(
			Validations.beforeDateWithDate,
			fieldCaption,
			I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.DEATH_DATE),
			DateFormatHelper.formatDate(date(deathDay)));
	}

	/**
	 * Same structure as HospitalizationDeathDateRules#buildSingleDeathMessage, e.g. "The person died on 12/1/2026. A deceased
	 * person cannot be currently hospitalized. Please answer NO and enter the date of discharge or transfer. Date of visit or
	 * admission cannot be after the date of death."
	 *
	 * @param hospitalizedNowKey
	 *            validation key of a breaking "currently / still hospitalized" field, {@code null} if none breaks
	 */
	private String expectedSingleDeathMessage(LocalDate deathDay, String hospitalizedNowKey, String... dateCaptions) {

		List<String> parts = new ArrayList<>();
		parts.add(I18nProperties.getValidationError(Validations.deceasedPersonDiedOn, DateFormatHelper.formatDate(date(deathDay))));
		if (hospitalizedNowKey != null) {
			parts.add(I18nProperties.getValidationError(hospitalizedNowKey));
		}
		if (dateCaptions.length > 0) {
			parts.add(I18nProperties.getValidationError(Validations.deceasedPersonDatesAfterDeath, String.join(", ", dateCaptions)));
		}
		return String.join(" ", parts);
	}

	private String expectedAfterDeathWarning(String fieldCaption, LocalDate deathDay) {
		return I18nProperties.getValidationError(
			Validations.beforeDateSoft,
			fieldCaption,
			I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.DEATH_DATE) + " (" + DateFormatHelper.formatDate(date(deathDay))
				+ ")");
	}

	private void assertWarning(Field<?> field, String expectedMessage) {

		ErrorMessage warning = ((AbstractComponent) field).getComponentError();
		assertNotNull(warning, "a warning is expected on " + field.getCaption());
		assertEquals(ErrorLevel.WARNING, warning.getErrorLevel());
		assertTrue(plainText(warning).contains(expectedMessage), plainText(warning));
	}

	/**
	 * The text of a message as the user reads it. {@link ErrorMessage#getFormattedHtmlMessage()} escapes every character that is
	 * not a letter or digit of a text message, e.g. "Date of death" -> "Date&#32;of&#32;death".
	 */
	private String plainText(ErrorMessage message) {

		Matcher entity = Pattern.compile("&#(\\d+);").matcher(message.getFormattedHtmlMessage());
		StringBuffer text = new StringBuffer();
		while (entity.find()) {
			entity.appendReplacement(text, Matcher.quoteReplacement(String.valueOf((char) Integer.parseInt(entity.group(1)))));
		}
		entity.appendTail(text);
		return text.toString();
	}

	private void setPerson(PresentCondition presentCondition, Date deathDate, Date burialDate) {

		PersonDto person = getPersonFacade().getByUuid(caze.getPerson().getUuid());
		person.setPresentCondition(presentCondition);
		person.setDeathDate(deathDate);
		person.setBurialDate(burialDate);
		getPersonFacade().save(person);

		// precondition: the backend keeps the dates as entered
		PersonDto saved = getPersonFacade().getByUuid(caze.getPerson().getUuid());
		assertEquals(deathDate != null, saved.getDeathDate() != null, "precondition: date of death stored");
		assertEquals(burialDate != null, saved.getBurialDate() != null, "precondition: date of burial stored");
	}

	private HospitalizationForm createForm() {
		return createForm(getCaseFacade().getCaseDataByUuid(caze.getUuid()));
	}

	private HospitalizationForm createForm(CaseDataDto current) {

		// same arguments as CaseController#getHospitalizationComponent
		HospitalizationForm form = new HospitalizationForm(current, ViewMode.NORMAL, false, true, true);
		form.setValue(current.getHospitalization());
		return form;
	}

	/**
	 * The case with an answered ICU stay of three days, e.g. 23 Nov - 25 Nov 2026, and the given length of stay: 3 is the calculated
	 * length, any other number stands for a length entered by hand.
	 */
	private CaseDataDto caseWithSavedIcuStay(int icuLengthOfStay) {

		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		HospitalizationDto hospitalization = current.getHospitalization();
		hospitalization.setAdmittedToHealthFacility(YesNoUnknown.YES);
		hospitalization.setIntensiveCareUnit(YesNoUnknown.YES);
		hospitalization.setIntensiveCareUnitStart(date(deathDay.minusDays(8)));
		hospitalization.setIntensiveCareUnitEnd(date(deathDay.minusDays(6)));
		hospitalization.setIcuLengthOfStay(icuLengthOfStay);
		return current;
	}

	/**
	 * A new previous hospitalization popup with the rules of the current case person, built the same way as
	 * PreviousHospitalizationsField#editEntry does with the rules set by HospitalizationForm.
	 */
	private PreviousHospitalizationEditForm createPreviousHospitalizationForm() {

		CaseDataDto current = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		PreviousHospitalizationEditForm form = new PreviousHospitalizationEditForm(
			true,
			FieldVisibilityCheckers.withCountry(getConfigFacade().getCountryLocale()),
			UiFieldAccessCheckers.getNoop());
		form.addDeathDateValidators(
			new HospitalizationDeathDateRules(current, getPersonFacade().getByUuid(current.getPerson().getUuid())).copyForAnotherForm());
		form.setValue(PreviousHospitalizationDto.build(current));
		return form;
	}

	/**
	 * Answers "Was the patient admitted at the facility as an inpatient?" with YES and returns the admission date field.
	 */
	private DateField admit(HospitalizationForm form) {

		NullableOptionGroup admitted = form.getField(HospitalizationDto.ADMITTED_TO_HEALTH_FACILITY);
		admitted.setNullableValue(YesNoUnknown.YES);
		DateField admissionDate = form.getField(HospitalizationDto.ADMISSION_DATE);
		assertNotNull(admissionDate, "precondition: the admission date field exists");
		return admissionDate;
	}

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

	private Date date(LocalDate localDate) {
		return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}
}
