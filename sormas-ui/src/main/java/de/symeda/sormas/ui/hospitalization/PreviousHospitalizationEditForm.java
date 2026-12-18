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

import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;
import static de.symeda.sormas.ui.utils.LayoutUtil.loc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.vaadin.v7.data.util.converter.Converter;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Field;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;

import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.hospitalization.HospitalizationDto;
import de.symeda.sormas.api.hospitalization.HospitalizationReasonType;
import de.symeda.sormas.api.hospitalization.PreviousHospitalizationDto;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.community.CommunityReferenceDto;
import de.symeda.sormas.api.infrastructure.district.DistrictReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.infrastructure.region.RegionReferenceDto;
import de.symeda.sormas.api.utils.DateComparator;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.DateComparisonValidator;
import de.symeda.sormas.ui.utils.FieldHelper;
import de.symeda.sormas.ui.utils.NullableOptionGroup;

public class PreviousHospitalizationEditForm extends AbstractEditForm<PreviousHospitalizationDto> {

	private static final long serialVersionUID = 1L;
	private static final String PREVIOUS_HOSPITALIZATIONS_HEADING_LOC = "previousHospitalizationsHeadingLoc";

	private static final String HTML_LAYOUT = loc(PREVIOUS_HOSPITALIZATIONS_HEADING_LOC)
		+ fluidRowLocs(HospitalizationDto.ADMITTED_TO_HEALTH_FACILITY)
		+ fluidRowLocs(PreviousHospitalizationDto.ADMISSION_DATE, PreviousHospitalizationDto.DISCHARGE_DATE)
		+ fluidRowLocs(PreviousHospitalizationDto.REGION, PreviousHospitalizationDto.DISTRICT)
		+ fluidRowLocs(PreviousHospitalizationDto.COMMUNITY, PreviousHospitalizationDto.HEALTH_FACILITY)
		+ fluidRowLocs("", PreviousHospitalizationDto.HEALTH_FACILITY_DETAILS)
		+ fluidRowLocs("", PreviousHospitalizationDto.HEALTH_FACILITY_DEPARTMENT)
		+ fluidRowLocs(PreviousHospitalizationDto.ISOLATED, PreviousHospitalizationDto.ISOLATION_DATE)
		+ fluidRowLocs(PreviousHospitalizationDto.HOSPITALIZATION_REASON, PreviousHospitalizationDto.OTHER_HOSPITALIZATION_REASON)
		+ fluidRowLocs(
			PreviousHospitalizationDto.INTENSIVE_CARE_UNIT,
			PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START,
			PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END)
		+ fluidRowLocs(
			PreviousHospitalizationDto.ICU_LENGTH_OF_STAY,
			PreviousHospitalizationDto.OXYGEN_PRESCRIBED,
			PreviousHospitalizationDto.STILL_HOSPITALIZED)
		+ fluidRowLocs(PreviousHospitalizationDto.DESCRIPTION);

	private NullableOptionGroup intensiveCareUnit;
	private DateField intensiveCareUnitStart;
	private DateField intensiveCareUnitEnd;

	private ComboBox regionCombo;
	private ComboBox districtCombo;
	private ComboBox healthFacilityCombo;

	private final RegionReferenceDto unknownRegion;
	private final DistrictReferenceDto unknownDistrict;
	private final FacilityReferenceDto unknownFacility;

	private final boolean create;

	public PreviousHospitalizationEditForm(
		boolean create,
		FieldVisibilityCheckers fieldVisibilityCheckers,
		UiFieldAccessCheckers fieldAccessCheckers) {
		super(PreviousHospitalizationDto.class, PreviousHospitalizationDto.I18N_PREFIX, false, fieldVisibilityCheckers, fieldAccessCheckers);
		this.create = create;
		unknownRegion = new RegionReferenceDto("uuid-unknown-region", I18nProperties.getCaption(Captions.unknown), null);
		unknownDistrict = new DistrictReferenceDto("uuid-unknown-district", I18nProperties.getCaption(Captions.unknown), null);
		unknownFacility = new FacilityReferenceDto("uuid-unknown-facility", I18nProperties.getCaption(Captions.unknown), null);

		setWidth(540, Unit.PIXELS);

		addFields();

		if (create) {
			hideValidationUntilNextCommit();
		}
	}

	@Override
	protected void addFields() {
		addField(PreviousHospitalizationDto.ADMITTED_TO_HEALTH_FACILITY, NullableOptionGroup.class);

		DateField admissionDate = addField(PreviousHospitalizationDto.ADMISSION_DATE, DateField.class);
		DateField dischargeDate = addField(PreviousHospitalizationDto.DISCHARGE_DATE, DateField.class);
		addField(PreviousHospitalizationDto.ISOLATED, NullableOptionGroup.class);
		DateField isolationDate = addField(PreviousHospitalizationDto.ISOLATION_DATE, DateField.class);
		addField(PreviousHospitalizationDto.DESCRIPTION, TextArea.class).setRows(4);

		regionCombo = addInfrastructureField(PreviousHospitalizationDto.REGION);
		districtCombo = addInfrastructureField(PreviousHospitalizationDto.DISTRICT);
		ComboBox facilityCommunity = addInfrastructureField(PreviousHospitalizationDto.COMMUNITY);
		facilityCommunity.setNullSelectionAllowed(true);
		healthFacilityCombo = addInfrastructureField(PreviousHospitalizationDto.HEALTH_FACILITY);
		TextField healthFacilityDetails = addField(CaseDataDto.HEALTH_FACILITY_DETAILS, TextField.class);
		healthFacilityDetails.setVisible(false);
		addField(PreviousHospitalizationDto.HEALTH_FACILITY_DEPARTMENT, TextField.class);

		addField(PreviousHospitalizationDto.HOSPITALIZATION_REASON);
		addField(PreviousHospitalizationDto.OTHER_HOSPITALIZATION_REASON, TextField.class);

		intensiveCareUnit = addField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT, NullableOptionGroup.class);
		intensiveCareUnitStart = addField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START, DateField.class);
		intensiveCareUnitStart.setVisible(false);
		intensiveCareUnitEnd = addField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END, DateField.class);
		intensiveCareUnitEnd.setVisible(false);
		FieldHelper
			.setVisibleWhen(intensiveCareUnit, Arrays.asList(intensiveCareUnitStart, intensiveCareUnitEnd), Arrays.asList(YesNoUnknown.YES), true);

		// RSV-specific fields
		final TextField icuLengthOfStayField = addField(PreviousHospitalizationDto.ICU_LENGTH_OF_STAY, TextField.class);
		final NullableOptionGroup oxygenPrescribedField = addField(PreviousHospitalizationDto.OXYGEN_PRESCRIBED, NullableOptionGroup.class);
		final NullableOptionGroup stillHospitalizedField = addField(PreviousHospitalizationDto.STILL_HOSPITALIZED, NullableOptionGroup.class);

		healthFacilityCombo.setImmediate(true);

		initializeAccessAndAllowedAccesses();

		if (isVisibleAllowed(PreviousHospitalizationDto.ISOLATION_DATE)) {
			FieldHelper.setVisibleWhen(
				getFieldGroup(),
				PreviousHospitalizationDto.ISOLATION_DATE,
				PreviousHospitalizationDto.ISOLATED,
				Arrays.asList(YesNoUnknown.YES),
				true);
		}
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			PreviousHospitalizationDto.OTHER_HOSPITALIZATION_REASON,
			PreviousHospitalizationDto.HOSPITALIZATION_REASON,
			Collections.singletonList(HospitalizationReasonType.OTHER),
			true);

		regionCombo.addValueChangeListener(e -> {
			RegionReferenceDto regionDto = (RegionReferenceDto) e.getProperty().getValue();
			boolean isEmpty = regionDto == null || regionDto.equals(unknownRegion);

			FieldHelper.removeItems(districtCombo);
			FieldHelper.updateItems(
				districtCombo,
				addUnknown(isEmpty ? null : FacadeProvider.getDistrictFacade().getAllActiveByRegion(regionDto.getUuid()), unknownDistrict));
		});
		districtCombo.addValueChangeListener(e -> {
			DistrictReferenceDto districtDto = (DistrictReferenceDto) e.getProperty().getValue();
			boolean isEmpty = districtDto == null || districtDto.equals(unknownDistrict);

			FieldHelper.removeItems(healthFacilityCombo);

			FieldHelper
				.updateItems(facilityCommunity, isEmpty ? null : FacadeProvider.getCommunityFacade().getAllActiveByDistrict(districtDto.getUuid()));
			FieldHelper.updateItems(
				healthFacilityCombo,
				addUnknown(isEmpty ? null : FacadeProvider.getFacilityFacade().getActiveHospitalsByDistrict(districtDto, true), unknownFacility));
		});
		facilityCommunity.addValueChangeListener(e -> {
			CommunityReferenceDto communityDto = (CommunityReferenceDto) e.getProperty().getValue();
			DistrictReferenceDto district = (DistrictReferenceDto) districtCombo.getValue();
			boolean isDistrictEmpty = district == null || district.equals(unknownDistrict);

			if (unknownFacility.equals(healthFacilityCombo.getValue())) {
				FieldHelper.removeItems(healthFacilityCombo);
			}

			FieldHelper.updateItems(
				healthFacilityCombo,
				addUnknown(
					communityDto != null
						? FacadeProvider.getFacilityFacade().getActiveHospitalsByCommunity(communityDto, true)
						: isDistrictEmpty ? null : FacadeProvider.getFacilityFacade().getActiveHospitalsByDistrict(district, true),
					unknownFacility));
		});
		regionCombo.addItems(addUnknown(FacadeProvider.getRegionFacade().getAllActiveByServerCountry(), unknownRegion));

		healthFacilityCombo.addValueChangeListener(e -> {
			if (e.getProperty().getValue() != null) {
				boolean otherHealthFacility = ((FacilityReferenceDto) e.getProperty().getValue()).getUuid().equals(FacilityDto.OTHER_FACILITY_UUID);
				boolean noneHealthFacility = ((FacilityReferenceDto) e.getProperty().getValue()).getUuid().equals(FacilityDto.NONE_FACILITY_UUID);
				boolean visibleAndRequired = otherHealthFacility || noneHealthFacility;

				healthFacilityDetails.setVisible(visibleAndRequired);
				healthFacilityDetails.setRequired(visibleAndRequired);

				if (otherHealthFacility) {
					healthFacilityDetails.setCaption(I18nProperties.getPrefixCaption(CaseDataDto.I18N_PREFIX, CaseDataDto.HEALTH_FACILITY_DETAILS));
				}
				if (noneHealthFacility) {
					healthFacilityDetails.setCaption(I18nProperties.getCaption(Captions.CaseData_noneHealthFacilityDetails));
				}
				if (!visibleAndRequired) {
					healthFacilityDetails.clear();
				}
			} else {
				healthFacilityDetails.setVisible(false);
				healthFacilityDetails.setRequired(false);
				healthFacilityDetails.clear();
			}
		});

		// Validations
		admissionDate.addValidator(
			new DateComparisonValidator(
				admissionDate,
				dischargeDate,
				true,
				false,
				I18nProperties.getValidationError(Validations.beforeDate, admissionDate.getCaption(), dischargeDate.getCaption())));
		dischargeDate.addValidator(
			new DateComparisonValidator(
				dischargeDate,
				admissionDate,
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, dischargeDate.getCaption(), admissionDate.getCaption())));
		// changeInvalidCommitted = false, as in HospitalizationForm: with true, a comparison that passes sets "invalid committed" on
		// the field, and saving then ignores every other validator of the field. Example: ICU start 3 Dec, ICU end 3 Dec, date of
		// death 1 Dec -> the date-of-death error was shown, but "Done" still saved the ICU start.
		intensiveCareUnitStart.addValidator(
			new DateComparisonValidator(
				intensiveCareUnitStart,
				admissionDate,
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, intensiveCareUnitStart.getCaption(), admissionDate.getCaption())));
		intensiveCareUnitStart.addValidator(
			new DateComparisonValidator(
				intensiveCareUnitStart,
				intensiveCareUnitEnd,
				true,
				false,
				I18nProperties.getValidationError(Validations.beforeDate, intensiveCareUnitStart.getCaption(), intensiveCareUnitEnd.getCaption())));
		intensiveCareUnitStart.addValidator(
			new DateComparisonValidator(
				intensiveCareUnitStart,
				dischargeDate,
				true,
				false,
				I18nProperties.getValidationError(Validations.beforeDate, intensiveCareUnitStart.getCaption(), dischargeDate.getCaption())));
		intensiveCareUnitEnd.addValidator(
			new DateComparisonValidator(
				intensiveCareUnitEnd,
				intensiveCareUnitStart,
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, intensiveCareUnitEnd.getCaption(), intensiveCareUnitStart.getCaption())));
		intensiveCareUnitEnd.addValidator(
			new DateComparisonValidator(
				intensiveCareUnitEnd,
				dischargeDate,
				true,
				false,
				I18nProperties.getValidationError(Validations.beforeDate, intensiveCareUnitEnd.getCaption(), dischargeDate.getCaption())));
		// #14533: needed when the ICU start is empty, e.g. admission 20 Nov, no ICU start, ICU end 18 Nov
		intensiveCareUnitEnd.addValidator(
			new DateComparisonValidator(
				intensiveCareUnitEnd,
				admissionDate,
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, intensiveCareUnitEnd.getCaption(), admissionDate.getCaption())));
		// #13446
		isolationDate.addValidator(
			new DateComparisonValidator(
				isolationDate,
				admissionDate,
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, isolationDate.getCaption(), admissionDate.getCaption())));
		// the dates are compared with each other: a change of one date must also show or remove the errors of the others. Example: ICU
		// start 25 Nov, ICU end 23 Nov -> error on both; ICU end corrected to 27 Nov -> the error on the ICU start disappears as well
		List<DateField> comparedDates = Arrays.asList(admissionDate, dischargeDate, intensiveCareUnitStart, intensiveCareUnitEnd, isolationDate);
		comparedDates.forEach(dateField -> dateField.addValueChangeListener(e -> comparedDates.forEach(DateField::markAsDirty)));

		// RSV-specific conditional visibility logic
		// stillHospitalized should not be visible/writable if discharge date is filled
		dischargeDate.addValueChangeListener(event -> {
			boolean hasDischargeDate = dischargeDate.getValue() != null;
			stillHospitalizedField.setVisible(!hasDischargeDate);
			stillHospitalizedField.setEnabled(!hasDischargeDate);
			if (hasDischargeDate) {
				stillHospitalizedField.setValue(null);
			}
		});

		// Show icuLengthOfStay when ICU dates are not available but survey has length information
		FieldHelper.setVisibleWhen(intensiveCareUnit, Collections.singletonList(icuLengthOfStayField), Arrays.asList(YesNoUnknown.YES), true);
		// same calculation as in HospitalizationForm
		intensiveCareUnitStart.addValueChangeListener(e -> updateIcuLengthOfStay(icuLengthOfStayField, intensiveCareUnitStart));
		intensiveCareUnitEnd.addValueChangeListener(e -> updateIcuLengthOfStay(icuLengthOfStayField, intensiveCareUnitEnd));

		if (isEditableAllowed(PreviousHospitalizationDto.HEALTH_FACILITY)) {
			setRequired(true, PreviousHospitalizationDto.REGION, PreviousHospitalizationDto.DISTRICT, PreviousHospitalizationDto.HEALTH_FACILITY);
		} else {
			setReadOnly(true, PreviousHospitalizationDto.REGION, PreviousHospitalizationDto.DISTRICT);
		}
	}

	/**
	 * Sets "Length of stay in the ICU" to the days from ICU start to ICU end, both days included. Example: ICU start 3 Dec 2026,
	 * ICU end 5 Dec 2026 -> 3; start and end on 3 Dec 2026 -> 1. When one of the two dates is removed, the length is removed as
	 * well: 3 -> empty. A length entered by hand without both dates, e.g. 5 from a survey, is kept. Leaves the field unchanged when
	 * the end is before the start (the date validators report that) or when the field cannot be edited.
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
	 * #13414 - Blocks admission, isolation and ICU start entered after the date of death (or date of burial) and a newly entered
	 * "still hospitalized" = YES for a deceased person; discharge and ICU end after it, and such dates already saved, only get a
	 * warning. Example: present condition UNKNOWN, date of death 1 Dec 2026, admission 3 Dec 2026 -> "Date of admission has to be
	 * before or on the same day as Date of death (12/1/2026)" (present condition DEAD: "The person died on 12/1/2026. Date of
	 * admission cannot be after the date of death."); discharge 2 Dec 2026 -> warning only. {@code null} adds nothing.
	 */
	public void addDeathDateValidators(HospitalizationDeathDateRules deathDateRules) {

		if (deathDateRules == null) {
			return;
		}

		for (String dateProperty : Arrays.asList(
			PreviousHospitalizationDto.ADMISSION_DATE,
			PreviousHospitalizationDto.ISOLATION_DATE,
			PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_START)) {
			deathDateRules.addLatestDateValidator(getField(dateProperty));
		}

		Field<?> stillHospitalized = getField(PreviousHospitalizationDto.STILL_HOSPITALIZED);
		if (stillHospitalized instanceof NullableOptionGroup) {
			deathDateRules.addNotHospitalizedNowValidator((NullableOptionGroup) stillHospitalized, Validations.deceasedPersonStillHospitalized);
		}

		deathDateRules.addLatestDateWarning(getField(PreviousHospitalizationDto.DISCHARGE_DATE));
		deathDateRules.addLatestDateWarning(getField(PreviousHospitalizationDto.INTENSIVE_CARE_UNIT_END));
	}

	@Override
	protected String createHtmlLayout() {
		return HTML_LAYOUT;
	}

	private <T> List<T> addUnknown(List<T> items, T unknownItem) {
		List<T> withUnknown = new ArrayList<>();

		if (items != null) {
			withUnknown.addAll(items);
		}

		withUnknown.add(unknownItem);

		return withUnknown;
	}

	@Override
	protected PreviousHospitalizationDto getInternalValue() {
		PreviousHospitalizationDto internalValue = super.getInternalValue();

		if (internalValue != null) {
			if (unknownRegion.equals(internalValue.getRegion())) {
				internalValue.setRegion(null);
			}
			if (unknownDistrict.equals(internalValue.getDistrict())) {
				internalValue.setDistrict(null);
			}
			if (unknownFacility.equals(internalValue.getHealthFacility())) {
				internalValue.setHealthFacility(null);
			}
		}

		return internalValue;
	}

	@Override
	public void setValue(PreviousHospitalizationDto newFieldValue) throws ReadOnlyException, Converter.ConversionException {
		super.setValue(newFieldValue);

		if (!create && newFieldValue != null) {
			if (newFieldValue.getRegion() == null) {
				regionCombo.setValue(unknownRegion);
			}
			if (newFieldValue.getDistrict() == null) {
				districtCombo.setValue(unknownDistrict);
			}
			if (newFieldValue.getHealthFacility() == null) {
				healthFacilityCombo.setValue(unknownFacility);
			}
		}

		// The length field is bound after the ICU dates, so the length their listeners calculate while the form is filled is
		// replaced by the saved one. Calculate it here when none was saved; a saved length is kept, it may have been entered by hand.
		// Example: saved ICU 23 Nov - 25 Nov 2026 without length -> 3 is shown.
		Field<?> icuLengthOfStayField = getField(PreviousHospitalizationDto.ICU_LENGTH_OF_STAY);
		if (icuLengthOfStayField instanceof TextField && StringUtils.isBlank(((TextField) icuLengthOfStayField).getValue())) {
			updateIcuLengthOfStay((TextField) icuLengthOfStayField, null);
		}
	}
}
