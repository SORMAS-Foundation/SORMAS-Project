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

import static de.symeda.sormas.ui.utils.CssStyles.H3;
import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;
import static de.symeda.sormas.ui.utils.LayoutUtil.loc;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

import org.apache.commons.lang3.StringUtils;

import com.vaadin.server.UserError;
import com.vaadin.ui.Label;
import com.vaadin.v7.data.Property;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Field;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.hospitalization.HospitalizationDto;
import de.symeda.sormas.api.hospitalization.HospitalizationReasonType;
import de.symeda.sormas.api.hospitalization.PreviousHospitalizationDto;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.DateComparator;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.ui.UiUtil;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.CssStyles;
import de.symeda.sormas.ui.utils.DateComparisonValidator;
import de.symeda.sormas.ui.utils.FieldAccessHelper;
import de.symeda.sormas.ui.utils.FieldHelper;
import de.symeda.sormas.ui.utils.NullableOptionGroup;
import de.symeda.sormas.ui.utils.OutbreakFieldVisibilityChecker;
import de.symeda.sormas.ui.utils.SoftWarnings;
import de.symeda.sormas.ui.utils.ViewMode;

public class HospitalizationForm extends AbstractEditForm<HospitalizationDto> {

	private static final long serialVersionUID = 1L;

	private static final String HOSPITALIZATION_HEADING_LOC = "hospitalizationHeadingLoc";
	private static final String PREVIOUS_HOSPITALIZATIONS_HEADING_LOC = "previousHospitalizationsHeadingLoc";
	private static final String HEALTH_FACILITY = Captions.CaseHospitalization_healthFacility;
	private static final String HEALTH_FACILITY_DEPARTMENT = Captions.CaseData_department;
	private static final String HOSPITAL_NAME_DETAIL = " ( %s )";
	//@formatter:off
	private static final String HTML_LAYOUT =
			loc(HOSPITALIZATION_HEADING_LOC) +
			fluidRowLocs(HospitalizationDto.ADMITTED_TO_HEALTH_FACILITY) +
			fluidRowLocs(HospitalizationDto.CURRENTLY_HOSPITALIZED) +
			fluidRowLocs(HEALTH_FACILITY, HEALTH_FACILITY_DEPARTMENT) +
			fluidRowLocs(HospitalizationDto.ADMISSION_DATE, HospitalizationDto.DISCHARGE_DATE, HospitalizationDto.LEFT_AGAINST_ADVICE, "") +
			fluidRowLocs( HospitalizationDto.DURATION_OF_HOSPITALIZATION,  HospitalizationDto.HOSPITALIZATION_REASON,  HospitalizationDto.OTHER_HOSPITALIZATION_REASON, "") +
			fluidRowLocs(3, HospitalizationDto.INTENSIVE_CARE_UNIT,
						3, HospitalizationDto.INTENSIVE_CARE_UNIT_START,
						3, HospitalizationDto.INTENSIVE_CARE_UNIT_END,
						3, HospitalizationDto.ICU_LENGTH_OF_STAY) +
			fluidRowLocs(HospitalizationDto.OXYGEN_PRESCRIBED, HospitalizationDto.STILL_HOSPITALIZED) +
			fluidRowLocs(HospitalizationDto.ISOLATED, HospitalizationDto.ISOLATION_DATE, "") +
			fluidRowLocs(HospitalizationDto.DESCRIPTION) +
			loc(PREVIOUS_HOSPITALIZATIONS_HEADING_LOC) +
			fluidRowLocs(HospitalizationDto.HOSPITALIZED_PREVIOUSLY) +
			fluidRowLocs(HospitalizationDto.PREVIOUS_HOSPITALIZATIONS);
	//@formatter:on
	private final CaseDataDto caze;
	private final ViewMode viewMode;
	private NullableOptionGroup intensiveCareUnit;
	private DateField intensiveCareUnitStart;
	private DateField intensiveCareUnitEnd;

	public HospitalizationForm(CaseDataDto caze, ViewMode viewMode, boolean isPseudonymized, boolean inJurisdiction, boolean isEditAllowed) {

		super(
			HospitalizationDto.class,
			HospitalizationDto.I18N_PREFIX,
			false,
			FieldVisibilityCheckers.withCountry(FacadeProvider.getConfigFacade().getCountryLocale())
				.add(new OutbreakFieldVisibilityChecker(viewMode)),
			FieldAccessHelper.getFieldAccessCheckers(inJurisdiction, isPseudonymized),
			isEditAllowed);
		this.caze = caze;
		this.viewMode = viewMode;
		addFields();
	}

	@SuppressWarnings("deprecation")
	@Override
	protected void addFields() {

		if (caze == null || viewMode == null) {
			return;
		}

		Label hospitalizationHeadingLabel = new Label(I18nProperties.getString(Strings.headingHospitalization));
		hospitalizationHeadingLabel.addStyleName(H3);
		getContent().addComponent(hospitalizationHeadingLabel, HOSPITALIZATION_HEADING_LOC);

		Label previousHospitalizationsHeadingLabel = new Label(I18nProperties.getString(Strings.headingPreviousHospitalizations));
		previousHospitalizationsHeadingLabel.addStyleName(H3);
		getContent().addComponent(previousHospitalizationsHeadingLabel, PREVIOUS_HOSPITALIZATIONS_HEADING_LOC);

		TextField facilityField = addCustomField(HEALTH_FACILITY, FacilityReferenceDto.class, TextField.class);
		FacilityReferenceDto healthFacility = caze.getHealthFacility();
		facilityField.setValue(getHospitalName(healthFacility, caze));
		facilityField.setReadOnly(true);

		if (!StringUtils.isEmpty(caze.getDepartment())) {
			TextField facilityDepartmentField = addCustomField(HEALTH_FACILITY_DEPARTMENT, String.class, TextField.class);
			String healthFacilityDepartment = caze.getDepartment();
			facilityDepartmentField.setValue(healthFacilityDepartment);
			facilityDepartmentField.setReadOnly(true);
		}

		final NullableOptionGroup admittedToHealthFacilityField = addField(HospitalizationDto.ADMITTED_TO_HEALTH_FACILITY, NullableOptionGroup.class);
		final NullableOptionGroup currentlyHospitalizedField = addField(HospitalizationDto.CURRENTLY_HOSPITALIZED, NullableOptionGroup.class);
		final DateField admissionDateField = addField(HospitalizationDto.ADMISSION_DATE, DateField.class);
		final DateField dischargeDateField = addDateField(HospitalizationDto.DISCHARGE_DATE, DateField.class, 7);

		// RSV-specific fields
		intensiveCareUnit = addField(HospitalizationDto.INTENSIVE_CARE_UNIT, NullableOptionGroup.class);
		intensiveCareUnitStart = addField(HospitalizationDto.INTENSIVE_CARE_UNIT_START, DateField.class);
		intensiveCareUnitStart.setVisible(false);
		intensiveCareUnitEnd = addField(HospitalizationDto.INTENSIVE_CARE_UNIT_END, DateField.class);
		intensiveCareUnitEnd.setVisible(false);
		DateComparisonValidator.addStartEndValidators(intensiveCareUnitStart, intensiveCareUnitEnd, true);

		if (List.of(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, Disease.GIARDIASIS, Disease.CRYPTOSPORIDIOSIS).contains(caze.getDisease())) {
			FieldHelper.setVisibleWhen(
				intensiveCareUnit,
				Arrays.asList(intensiveCareUnitStart, intensiveCareUnitEnd),
				Arrays.asList(YesNoUnknown.YES),
				true);
		} else {
			intensiveCareUnit.setVisible(false);
			intensiveCareUnitStart.setVisible(false);
			intensiveCareUnitEnd.setVisible(false);
		}

		// RSV-specific fields
		final TextField icuLengthOfStayField = addField(HospitalizationDto.ICU_LENGTH_OF_STAY, TextField.class);
		final NullableOptionGroup oxygenPrescribedField = addField(HospitalizationDto.OXYGEN_PRESCRIBED, NullableOptionGroup.class);
		final NullableOptionGroup stillHospitalizedField = addField(HospitalizationDto.STILL_HOSPITALIZED, NullableOptionGroup.class);

		if (!List.of(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, Disease.GIARDIASIS, Disease.CRYPTOSPORIDIOSIS, Disease.SALMONELLOSIS)
			.contains(caze.getDisease())) {
			icuLengthOfStayField.setVisible(false);
			oxygenPrescribedField.setVisible(false);
			stillHospitalizedField.setVisible(false);
		} else if (caze.getDisease() == Disease.SALMONELLOSIS) {
			// SAL renders only stillHospitalized from the RSV-family block; ICU length-of-stay, oxygen, and ICU dates are not relevant.
			icuLengthOfStayField.setVisible(false);
			oxygenPrescribedField.setVisible(false);
			intensiveCareUnit.setVisible(false);
			intensiveCareUnitStart.setVisible(false);
			intensiveCareUnitEnd.setVisible(false);
		}

		final DateField isolationDateField = addField(HospitalizationDto.ISOLATION_DATE, DateField.class);
		final TextArea descriptionField = addField(HospitalizationDto.DESCRIPTION, TextArea.class);
		descriptionField.setRows(4);
		final NullableOptionGroup isolatedField = addField(HospitalizationDto.ISOLATED, NullableOptionGroup.class);
		final NullableOptionGroup leftAgainstAdviceField = addField(HospitalizationDto.LEFT_AGAINST_ADVICE, NullableOptionGroup.class);

		final ComboBox hospitalizationReason = addField(HospitalizationDto.HOSPITALIZATION_REASON);
		final TextField otherHospitalizationReason = addField(HospitalizationDto.OTHER_HOSPITALIZATION_REASON, TextField.class);

		// Default hospitalization reason to REPORTED_DISEASE for RSV cases
		if (caze.getDisease() == Disease.RESPIRATORY_SYNCYTIAL_VIRUS && hospitalizationReason.getValue() == null) {
			hospitalizationReason.setValue(HospitalizationReasonType.REPORTED_DISEASE);
		}

		// Add listener to trigger RSV hospitalization reason defaulting when admitted to health facility
		admittedToHealthFacilityField.addValueChangeListener(event -> {
			final Object eventValue = event.getProperty().getValue();
			final boolean isAdmitted =
				eventValue != null && eventValue instanceof Collection<?> ? ((Collection<?>) eventValue).contains(YesNoUnknown.YES) : false;
			if (caze.getDisease() == Disease.RESPIRATORY_SYNCYTIAL_VIRUS && isAdmitted && hospitalizationReason.getValue() == null) {
				hospitalizationReason.setValue(HospitalizationReasonType.REPORTED_DISEASE);
			}
		});

		NullableOptionGroup hospitalizedPreviouslyField = addField(HospitalizationDto.HOSPITALIZED_PREVIOUSLY, NullableOptionGroup.class);
		CssStyles.style(hospitalizedPreviouslyField, CssStyles.ERROR_COLOR_PRIMARY);
		PreviousHospitalizationsField previousHospitalizationsField =
			addField(HospitalizationDto.PREVIOUS_HOSPITALIZATIONS, PreviousHospitalizationsField.class);
		final TextField durationOfHospitalization = addField(HospitalizationDto.DURATION_OF_HOSPITALIZATION, TextField.class);
		durationOfHospitalization.setVisible(false);

		// Fields should be enabled if either "admitted to health facility" is YES or "currently hospitalized" is YES
		final List<Field<?>> fieldsToEnableWhenAdmitted = Arrays.asList(
			facilityField,
			admissionDateField,
			dischargeDateField,
			intensiveCareUnit,
			intensiveCareUnitStart,
			intensiveCareUnitEnd,
			oxygenPrescribedField,
			stillHospitalizedField,
			isolationDateField,
			descriptionField,
			isolatedField,
			leftAgainstAdviceField,
			hospitalizationReason,
			icuLengthOfStayField,
			durationOfHospitalization,
			otherHospitalizationReason);

		// User-editable fields that should be cleared when disabling (not case-derived like facilityField)
		final List<Field<?>> userEditableFields = Arrays.asList(
			admissionDateField,
			dischargeDateField,
			intensiveCareUnit,
			intensiveCareUnitStart,
			intensiveCareUnitEnd,
			oxygenPrescribedField,
			stillHospitalizedField,
			isolationDateField,
			descriptionField,
			isolatedField,
			leftAgainstAdviceField,
			hospitalizationReason,
			icuLengthOfStayField,
			durationOfHospitalization,
			otherHospitalizationReason);

		final BooleanSupplier isAdmittedOrHospitalized = () -> YesNoUnknown.YES.equals(admittedToHealthFacilityField.getNullableValue())
			|| YesNoUnknown.YES.equals(currentlyHospitalizedField.getNullableValue());

		// #13446: a patient cannot have left against medical advice already when the discharge is only planned
		final Runnable updateLeftAgainstAdviceEnabled = () -> leftAgainstAdviceField.setEnabled(
			isEditableAllowed(leftAgainstAdviceField) && isAdmittedOrHospitalized.getAsBoolean() && !isInFuture(dischargeDateField.getValue()));

		// Helper method to update enabled state based on both fields
		// clearOnUserAction: true when called from a value change listener (user triggered), false for initial setup
		final BooleanSupplier updateEnabledState = () -> {
			boolean shouldEnable = isAdmittedOrHospitalized.getAsBoolean();

			for (Field<?> field : fieldsToEnableWhenAdmitted) {
				field.setEnabled(shouldEnable);
			}
			updateLeftAgainstAdviceEnabled.run();
			return shouldEnable;
		};

		// Helper method to clear user-editable fields (called on user-triggered disable)
		final Runnable clearUserEditableFields = () -> {
			for (Field<?> field : userEditableFields) {
				// we do not clear read only
				if (field.isReadOnly()) {
					continue;
				}
				field.clear();
			}
		};

		// Initialize enabled state on form load (without clearing data)
		updateEnabledState.getAsBoolean();

		// Add listeners for user-triggered changes
		admittedToHealthFacilityField.addValueChangeListener(e -> {
			boolean shouldEnable = updateEnabledState.getAsBoolean();
			if (!shouldEnable) {
				clearUserEditableFields.run();
			}
		});
		currentlyHospitalizedField.addValueChangeListener(e -> {
			boolean shouldEnable = updateEnabledState.getAsBoolean();
			if (!shouldEnable) {
				clearUserEditableFields.run();
			}
		});

		initializeVisibilitiesAndAllowedVisibilities();
		initializeAccessAndAllowedAccesses();

		if (List.of(Disease.GIARDIASIS, Disease.CRYPTOSPORIDIOSIS).contains(caze.getDisease())) {
			// Make hospitalization reason required when admitted to health facility or currently hospitalized
			admittedToHealthFacilityField.addValueChangeListener(e -> {
				YesNoUnknown value = (YesNoUnknown) admittedToHealthFacilityField.getNullableValue();
				hospitalizationReason.setRequired(value == YesNoUnknown.YES);
			});
			currentlyHospitalizedField.addValueChangeListener(e -> {
				YesNoUnknown value = (YesNoUnknown) currentlyHospitalizedField.getNullableValue();
				hospitalizationReason.setRequired(value == YesNoUnknown.YES);
			});
			durationOfHospitalization.setVisible(true);
		}

		if (isVisibleAllowed(HospitalizationDto.ISOLATION_DATE)) {
			FieldHelper.setVisibleWhen(
				getFieldGroup(),
				HospitalizationDto.ISOLATION_DATE,
				HospitalizationDto.ISOLATED,
				Arrays.asList(YesNoUnknown.YES),
				true);
		}
		if (isVisibleAllowed(HospitalizationDto.PREVIOUS_HOSPITALIZATIONS)) {
			FieldHelper.setVisibleWhen(
				getFieldGroup(),
				HospitalizationDto.PREVIOUS_HOSPITALIZATIONS,
				HospitalizationDto.HOSPITALIZED_PREVIOUSLY,
				Arrays.asList(YesNoUnknown.YES),
				true);
		}

		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			HospitalizationDto.OTHER_HOSPITALIZATION_REASON,
			HospitalizationDto.HOSPITALIZATION_REASON,
			Collections.singletonList(HospitalizationReasonType.OTHER),
			true);

		// Validations
		// Add a visual-only warning to check if symptomonsetdate<admissiondate, as saving should be possible either way
		admissionDateField.addValueChangeListener(event -> {
			if (caze.getSymptoms().getOnsetDate() != null
				&& DateComparator.getDateInstance().compare(admissionDateField.getValue(), caze.getSymptoms().getOnsetDate()) < 0) {
				SoftWarnings.show(
					admissionDateField,
					I18nProperties.getValidationError(
						Validations.afterDateSoft,
						admissionDateField.getCaption(),
						I18nProperties.getPrefixCaption(SymptomsDto.I18N_PREFIX, SymptomsDto.ONSET_DATE)));
			} else {
				// remove all invalidity-indicators and re-evaluate field
				SoftWarnings.clear(admissionDateField);
			}
			// re-evaluate validity of dischargeDate (necessary because discharge has to be after admission)
			dischargeDateField.markAsDirty();
		});
		admissionDateField.addValidator(
			new DateComparisonValidator(
				admissionDateField,
				dischargeDateField,
				true,
				false,
				I18nProperties.getValidationError(Validations.beforeDate, admissionDateField.getCaption(), dischargeDateField.getCaption())));
		dischargeDateField.addValidator(
			new DateComparisonValidator(
				dischargeDateField,
				admissionDateField,
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, dischargeDateField.getCaption(), admissionDateField.getCaption())));
		dischargeDateField.addValueChangeListener(event -> admissionDateField.markAsDirty()); // re-evaluate admission date for consistent validation of all fields
		dischargeDateField.addValueChangeListener(event -> {
			updateLeftAgainstAdviceEnabled.run();
			// an answer already saved together with this date is kept, so that opening the form does not change it
			if (isInFuture(dischargeDateField.getValue()) && !isSavedDate(dischargeDateField) && !leftAgainstAdviceField.isReadOnly()) {
				leftAgainstAdviceField.clear();
			}
		});

		// #13446: only checked while the user can correct the date, so that old dates in locked fields never block saving
		isolationDateField.addValidator(
			new DateComparisonValidator(
				isolationDateField,
				() -> isShownAndEditable(isolationDateField) ? admissionDateField.getValue() : null,
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, isolationDateField.getCaption(), admissionDateField.getCaption())));
		admissionDateField.addValueChangeListener(event -> isolationDateField.markAsDirty());

		// ICU validators + length-of-stay derivation: only diseases that actually render the ICU fields
		if (List.of(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, Disease.CRYPTOSPORIDIOSIS, Disease.GIARDIASIS).contains(caze.getDisease())) {
			intensiveCareUnitStart.addValidator(
				new DateComparisonValidator(
					intensiveCareUnitStart,
					admissionDateField,
					false,
					false,
					I18nProperties.getValidationError(Validations.afterDate, intensiveCareUnitStart.getCaption(), admissionDateField.getCaption())));
			intensiveCareUnitStart.addValidator(
				new DateComparisonValidator(
					intensiveCareUnitStart,
					intensiveCareUnitEnd,
					true,
					false,
					I18nProperties
						.getValidationError(Validations.beforeDate, intensiveCareUnitStart.getCaption(), intensiveCareUnitEnd.getCaption())));
			intensiveCareUnitEnd.addValidator(
				new DateComparisonValidator(
					intensiveCareUnitEnd,
					intensiveCareUnitStart,
					false,
					false,
					I18nProperties
						.getValidationError(Validations.afterDate, intensiveCareUnitEnd.getCaption(), intensiveCareUnitStart.getCaption())));
			intensiveCareUnitEnd.addValidator(
				new DateComparisonValidator(
					intensiveCareUnitEnd,
					dischargeDateField,
					true,
					false,
					I18nProperties.getValidationError(Validations.beforeDate, intensiveCareUnitEnd.getCaption(), dischargeDateField.getCaption())));
			// #14533: same rules as in PreviousHospitalizationEditForm, needed when the other ICU date is empty. Only checked while the
			// user can correct the date, so that old dates in locked fields never block saving
			intensiveCareUnitStart.addValidator(
				new DateComparisonValidator(
					intensiveCareUnitStart,
					() -> isShownAndEditable(intensiveCareUnitStart) ? dischargeDateField.getValue() : null,
					true,
					false,
					I18nProperties
						.getValidationError(Validations.beforeDate, intensiveCareUnitStart.getCaption(), dischargeDateField.getCaption())));
			intensiveCareUnitEnd.addValidator(
				new DateComparisonValidator(
					intensiveCareUnitEnd,
					() -> isShownAndEditable(intensiveCareUnitEnd) ? admissionDateField.getValue() : null,
					false,
					false,
					I18nProperties.getValidationError(Validations.afterDate, intensiveCareUnitEnd.getCaption(), admissionDateField.getCaption())));
			intensiveCareUnitStart.addValueChangeListener(event -> {
				intensiveCareUnitEnd.markAsDirty();
				updateIcuLengthOfStay(icuLengthOfStayField, intensiveCareUnitStart);
			});
			intensiveCareUnitEnd.addValueChangeListener(event -> {
				intensiveCareUnitStart.markAsDirty();
				updateIcuLengthOfStay(icuLengthOfStayField, intensiveCareUnitEnd);
			});
			// the ICU dates are compared with these dates: show or remove their errors when one of them changes
			for (DateField dateField : Arrays.asList(admissionDateField, dischargeDateField)) {
				dateField.addValueChangeListener(event -> {
					intensiveCareUnitStart.markAsDirty();
					intensiveCareUnitEnd.markAsDirty();
				});
			}
			// Show icuLengthOfStay when ICU dates are not available but survey has length information
			FieldHelper.setVisibleWhen(intensiveCareUnit, Collections.singletonList(icuLengthOfStayField), Arrays.asList(YesNoUnknown.YES), true);
		}

		// stillHospitalized should not be visible/writable if discharge date is filled.
		// Applies to every disease that renders the stillHospitalized field (RSV, Giardiasis, Cryptosporidiosis, Salmonellosis).
		if (List.of(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, Disease.CRYPTOSPORIDIOSIS, Disease.GIARDIASIS, Disease.SALMONELLOSIS)
			.contains(caze.getDisease())) {
			dischargeDateField.addValueChangeListener(event -> {
				boolean hasDischargeDate = dischargeDateField.getValue() != null;
				stillHospitalizedField.setVisible(!hasDischargeDate);
				stillHospitalizedField.setEnabled(!hasDischargeDate);
				if (hasDischargeDate) {
					stillHospitalizedField.setValue(null);
				}
				// If the discharge date is set, the duration of hospitalization must be calculated based on admission and discharge date
				if (hasDischargeDate && admissionDateField.getValue() != null) {
					durationOfHospitalization.setValue("" + DateHelper.getDaysBetween(admissionDateField.getValue(), dischargeDateField.getValue()));
				}
			});
		}

		hospitalizedPreviouslyField.addValueChangeListener(e -> updatePrevHospHint(hospitalizedPreviouslyField, previousHospitalizationsField));
		previousHospitalizationsField.addValueChangeListener(e -> updatePrevHospHint(hospitalizedPreviouslyField, previousHospitalizationsField));

		// #13414: no hospitalization start after the date of death, no current hospitalization of a deceased person
		// registration order = order of the fields in the single message for a dead person with a date of death
		final HospitalizationDeathDateRules deathDateRules = new HospitalizationDeathDateRules(caze, loadCasePerson());
		deathDateRules.addNotHospitalizedNowValidator(currentlyHospitalizedField, Validations.deceasedPersonCurrentlyHospitalized);
		for (Field<?> dateField : Arrays.asList(admissionDateField, intensiveCareUnitStart, isolationDateField)) {
			deathDateRules.addLatestDateValidator(dateField);
		}
		deathDateRules.addNotHospitalizedNowValidator(stillHospitalizedField, Validations.deceasedPersonStillHospitalized);
		// discharge and ICU end of a patient who died in hospital are often recorded later: only a warning
		deathDateRules.addLatestDateWarning(dischargeDateField);
		deathDateRules.addLatestDateWarning(intensiveCareUnitEnd);
		deathDateRules.updateDeathDateUnknownWarning(admittedToHealthFacilityField);
		// these two fields enable or disable the other fields, which shows or hides their warnings
		admittedToHealthFacilityField.addValueChangeListener(e -> {
			deathDateRules.updateDeathDateUnknownWarning(admittedToHealthFacilityField);
			deathDateRules.updateWarnings();
		});
		currentlyHospitalizedField.addValueChangeListener(e -> deathDateRules.updateWarnings());
		previousHospitalizationsField.setDeathDateRules(deathDateRules);
	}

	/**
	 * @return the person of the case with present condition, date of death and date of burial, or {@code null} if the case has
	 *         no person or the user may not view persons; then only the case outcome is checked. Example: a user without the
	 *         right to view persons opens the Hospitalization tab -> the tab opens, "currently hospitalized" = YES is still blocked
	 *         for a case with outcome Deceased, dates are not limited.
	 */
	private PersonDto loadCasePerson() {

		if (caze.getPerson() == null || caze.getPerson().getUuid() == null) {
			return null;
		}
		// PersonFacade#getByUuid requires this right and would otherwise throw, so that the tab could not be opened
		if (!UiUtil.permitted(UserRight.PERSON_VIEW)) {
			return null;
		}
		return FacadeProvider.getPersonFacade().getByUuid(caze.getPerson().getUuid());
	}

	/**
	 * Sets "Length of ICU stay (days)" to the days from ICU start to ICU end, both days included. Example: ICU start 3 Dec 2026, ICU
	 * end 5 Dec 2026 -> 3; start and end on 3 Dec 2026 -> 1. When one of the two dates is removed, the length is removed as well:
	 * 3 -> empty. A length entered by hand without both dates, e.g. 5 from a survey, is kept. Leaves the field unchanged when the
	 * end is before the start (the date validators report that) or when the field is read-only.
	 *
	 * @param changedDate
	 *            the ICU date field that was just changed, {@code null} if none was: then the length is never removed
	 */
	private void updateIcuLengthOfStay(TextField icuLengthOfStayField, DateField changedDate) {

		if (icuLengthOfStayField == null || icuLengthOfStayField.isReadOnly()) {
			return;
		}

		Date start = intensiveCareUnitStart.getValue();
		Date end = intensiveCareUnitEnd.getValue();
		if (start == null || end == null) {
			// the other date is still there, so both were set before this one was removed
			boolean oneOfTwoDatesRemoved = changedDate != null && changedDate.getValue() == null && (start != null || end != null);
			if (oneOfTwoDatesRemoved) {
				icuLengthOfStayField.clear();
			}
			return;
		}
		if (DateComparator.getDateInstance().compare(end, start) < 0) {
			return;
		}

		icuLengthOfStayField.setValue(String.valueOf(DateHelper.getDaysBetween(start, end)));
	}

	/**
	 * @return {@code true} if the date is after today; the time of day is ignored. Example: today is 17 Dec 2026 -> 18 Dec 2026:
	 *         {@code true}, 17 Dec 2026: {@code false}, {@code null}: {@code false}
	 */
	private boolean isInFuture(Date date) {
		return date != null && DateComparator.getDateInstance().compare(date, new Date()) > 0;
	}

	/**
	 * @return {@code true} if the field holds the same day as the value bound to it, i.e. the saved one. Fields are buffered, so the
	 *         bound value only changes when the form is saved. Example: discharge 20 Dec 2026 saved, form opened -> {@code true};
	 *         changed to 21 Dec 2026 -> {@code false}
	 */
	private boolean isSavedDate(DateField field) {

		Date value = field.getValue();
		Property<?> dataSource = field.getPropertyDataSource();
		Object savedValue = dataSource != null ? dataSource.getValue() : null;
		return value != null && savedValue instanceof Date && DateComparator.getDateInstance().compare(value, (Date) savedValue) == 0;
	}

	/**
	 * @return {@code true} if the user can see and change the field. Example: "Was the patient admitted ..." is not answered with
	 *         YES -> "Date of isolation" is disabled -> {@code false}
	 */
	private boolean isShownAndEditable(Field<?> field) {
		return field.isVisible() && field.isEnabled() && !field.isReadOnly();
	}

	private void updatePrevHospHint(NullableOptionGroup hospitalizedPreviouslyField, PreviousHospitalizationsField previousHospitalizationsField) {

		YesNoUnknown value = (YesNoUnknown) hospitalizedPreviouslyField.getNullableValue();
		Collection<PreviousHospitalizationDto> previousHospitalizations = previousHospitalizationsField.getValue();
		if (UiUtil.permitted(UserRight.CASE_EDIT)
			&& value == YesNoUnknown.YES
			&& (previousHospitalizations == null || previousHospitalizations.size() == 0)) {
			hospitalizedPreviouslyField.setComponentError(new UserError(I18nProperties.getValidationError(Validations.softAddEntryToList)));
		} else {
			hospitalizedPreviouslyField.setComponentError(null);
		}
		if (Objects.nonNull(previousHospitalizationsField.getValue())) {
			hospitalizedPreviouslyField.setEnabled(previousHospitalizationsField.isEmpty());
		} else {
			hospitalizedPreviouslyField.setEnabled(true);
		}

	}

	@Override
	protected String createHtmlLayout() {
		return HTML_LAYOUT;
	}

	private String getHospitalName(FacilityReferenceDto healthFacility, CaseDataDto caze) {
		final boolean noneFacility = healthFacility == null || healthFacility.getUuid().equalsIgnoreCase(FacilityDto.NONE_FACILITY_UUID);
		if (noneFacility || !FacilityType.HOSPITAL.equals(caze.getFacilityType())) {
			return null;
		}
		StringBuilder hospitalName = new StringBuilder();
		hospitalName.append(healthFacility.buildCaption());
		if (caze.getHealthFacilityDetails() != null && caze.getHealthFacilityDetails().trim().length() > 0) {
			hospitalName.append(String.format(HOSPITAL_NAME_DETAIL, caze.getHealthFacilityDetails()));
		}
		return hospitalName.toString();
	}
}
