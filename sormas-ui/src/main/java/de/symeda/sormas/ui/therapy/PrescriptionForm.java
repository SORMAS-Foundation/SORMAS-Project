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

import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;
import static de.symeda.sormas.ui.utils.LayoutUtil.loc;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Field;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;

import de.symeda.sormas.api.i18n.Descriptions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.therapy.PrescriptionDto;
import de.symeda.sormas.api.therapy.TreatmentDto;
import de.symeda.sormas.api.therapy.TreatmentRoute;
import de.symeda.sormas.api.therapy.TreatmentType;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.DateComparisonValidator;
import de.symeda.sormas.ui.utils.DateFormatHelper;
import de.symeda.sormas.ui.utils.FieldAccessHelper;
import de.symeda.sormas.ui.utils.FieldHelper;
import de.symeda.sormas.ui.utils.NullableOptionGroup;

public class PrescriptionForm extends AbstractEditForm<PrescriptionDto> {

	private static final long serialVersionUID = 1L;

	private static final String HTML_LAYOUT = fluidRowLocs(PrescriptionDto.PRESCRIPTION_TYPE, PrescriptionDto.PRESCRIPTION_DETAILS)
		+ loc(PrescriptionDto.TYPE_OF_DRUG)
		+ fluidRowLocs(PrescriptionDto.PRESCRIPTION_DATE, PrescriptionDto.PRESCRIBING_CLINICIAN)
		+ fluidRowLocs(PrescriptionDto.PRESCRIPTION_START, PrescriptionDto.PRESCRIPTION_END)
		+ fluidRowLocs(PrescriptionDto.FREQUENCY, PrescriptionDto.DOSE)
		+ fluidRowLocs(PrescriptionDto.ROUTE, PrescriptionDto.ROUTE_DETAILS)
		+ loc(PrescriptionDto.ADDITIONAL_NOTES);

	public PrescriptionForm(boolean create, boolean readOnly, boolean isPseudonymized, boolean inJurisdiction) {
		super(
			PrescriptionDto.class,
			PrescriptionDto.I18N_PREFIX,
			false,
			new FieldVisibilityCheckers(),
			FieldAccessHelper.getFieldAccessCheckers(inJurisdiction, isPseudonymized));

		addFields();

		setWidth(680, Unit.PIXELS);

		if (create) {
			hideValidationUntilNextCommit();
		}
	}

	@Override
	protected void addFields() {

		ComboBox prescriptionTypeField = addField(PrescriptionDto.PRESCRIPTION_TYPE, ComboBox.class);
		prescriptionTypeField.setImmediate(true);
		TextField prescriptionDetailsField = addField(PrescriptionDto.PRESCRIPTION_DETAILS, TextField.class);
		addField(PrescriptionDto.TYPE_OF_DRUG, NullableOptionGroup.class);
		DateField prescriptionDateField = addField(PrescriptionDto.PRESCRIPTION_DATE, DateField.class);
		addField(PrescriptionDto.PRESCRIBING_CLINICIAN, TextField.class);
		DateField prescriptionStartField = addDateField(PrescriptionDto.PRESCRIPTION_START, DateField.class, -1);
		DateField prescriptionEndField = addDateField(PrescriptionDto.PRESCRIPTION_END, DateField.class, -1);
		prescriptionEndField.setImmediate(true);
		addField(PrescriptionDto.FREQUENCY, TextField.class);
		addField(PrescriptionDto.DOSE, TextField.class);
		ComboBox routeField = addField(PrescriptionDto.ROUTE, ComboBox.class);
		addField(PrescriptionDto.ROUTE_DETAILS, TextField.class);
		TextArea additionalNotes = addField(PrescriptionDto.ADDITIONAL_NOTES, TextArea.class);
		additionalNotes.setRows(6);
		additionalNotes.setDescription(
			I18nProperties.getPrefixDescription(PrescriptionDto.I18N_PREFIX, PrescriptionDto.ADDITIONAL_NOTES, "") + "\n"
				+ I18nProperties.getDescription(Descriptions.descGdpr));

		initializeAccessAndAllowedAccesses();

		setRequired(true, PrescriptionDto.PRESCRIPTION_TYPE, PrescriptionDto.PRESCRIPTION_DATE);

		if (isEditableAllowed(PrescriptionDto.PRESCRIPTION_DETAILS)) {
			FieldHelper.setRequiredWhen(
				getFieldGroup(),
				prescriptionTypeField,
				Collections.singletonList(PrescriptionDto.PRESCRIPTION_DETAILS),
				Arrays.asList(TreatmentType.OTHER, TreatmentType.DRUG_INTAKE));
		}

		if (isEditableAllowed(PrescriptionDto.ROUTE_DETAILS)) {
			FieldHelper
				.setRequiredWhen(getFieldGroup(), routeField, Arrays.asList(PrescriptionDto.ROUTE_DETAILS), Arrays.asList(TreatmentRoute.OTHER));
		}

		FieldHelper.setVisibleWhen(getFieldGroup(), PrescriptionDto.ROUTE_DETAILS, PrescriptionDto.ROUTE, Arrays.asList(TreatmentRoute.OTHER), true);
		FieldHelper.setVisibleWhen(
			getFieldGroup(),
			PrescriptionDto.TYPE_OF_DRUG,
			PrescriptionDto.PRESCRIPTION_TYPE,
			Arrays.asList(TreatmentType.DRUG_INTAKE),
			true);

		prescriptionTypeField.addValueChangeListener(e -> {
			if (e.getProperty().getValue() == TreatmentType.DRUG_INTAKE) {
				prescriptionDetailsField
					.setCaption(I18nProperties.getPrefixCaption(PrescriptionDto.I18N_PREFIX, PrescriptionDto.DRUG_INTAKE_DETAILS));
			} else {
				prescriptionDetailsField
					.setCaption(I18nProperties.getPrefixCaption(PrescriptionDto.I18N_PREFIX, PrescriptionDto.PRESCRIPTION_DETAILS));
			}
		});

		prescriptionStartField.addValidator(
			new DateComparisonValidator(
				prescriptionStartField,
				prescriptionEndField,
				true,
				false,
				I18nProperties.getValidationError(Validations.beforeDate, prescriptionStartField.getCaption(), prescriptionEndField.getCaption())));
		prescriptionEndField.addValidator(
			new DateComparisonValidator(
				prescriptionEndField,
				prescriptionStartField,
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, prescriptionEndField.getCaption(), prescriptionStartField.getCaption())));

		// #13444: the prescription has to be issued before the treatment, the same day is allowed. The end is compared as well, because
		// the start can be empty, e.g. issued 18 Jun, no start, end 1 Jun
		for (DateField treatmentDateField : Arrays.asList(prescriptionStartField, prescriptionEndField)) {
			prescriptionDateField.addValidator(
				new DateComparisonValidator(
					prescriptionDateField,
					treatmentDateField,
					true,
					false,
					I18nProperties.getValidationError(Validations.beforeDate, prescriptionDateField.getCaption(), treatmentDateField.getCaption())));
			treatmentDateField.addValidator(
				new DateComparisonValidator(
					treatmentDateField,
					prescriptionDateField,
					false,
					false,
					I18nProperties.getValidationError(Validations.afterDate, treatmentDateField.getCaption(), prescriptionDateField.getCaption())));
		}

		// The create form hides errors until the first save, so wrong dates looked accepted. Show or remove the errors of all three
		// dates as soon as one of them changes. Example: start 1 Jun 2024, end 1 Jun 2023 -> error on both; end corrected to
		// 1 Jul 2024 -> the error on the start disappears as well
		List<DateField> comparedDates = Arrays.asList(prescriptionDateField, prescriptionStartField, prescriptionEndField);
		comparedDates.forEach(dateField -> dateField.addValueChangeListener(e -> comparedDates.forEach(comparedDate -> {
			comparedDate.setValidationVisible(!comparedDate.isValid());
			comparedDate.markAsDirty();
		})));
	}

	/**
	 * #13444 - Blocks a prescription date after the first treatment that was already documented for this prescription. Example:
	 * first treatment on 10 Jun 2025, prescription date changed from 9 Jun to 12 Jun 2025 -> "Date prescription issued has to be
	 * before or on the same day as Treatment date & time (6/10/2025)"; 10 Jun 2025 is allowed.
	 *
	 * @param firstTreatmentDate
	 *            the date of the earliest linked treatment, {@code null} if there is none: then nothing is added
	 */
	public void addFirstTreatmentDateValidator(Date firstTreatmentDate) {

		Field<Date> prescriptionDateField = getField(PrescriptionDto.PRESCRIPTION_DATE);
		if (firstTreatmentDate == null || prescriptionDateField == null) {
			return;
		}

		String treatmentDateCaption = I18nProperties.getPrefixCaption(TreatmentDto.I18N_PREFIX, TreatmentDto.TREATMENT_DATE_TIME) + " ("
			+ DateFormatHelper.formatDate(firstTreatmentDate) + ")";
		prescriptionDateField.addValidator(
			new DateComparisonValidator(
				prescriptionDateField,
				firstTreatmentDate,
				true,
				false,
				I18nProperties.getValidationError(Validations.beforeDate, prescriptionDateField.getCaption(), treatmentDateCaption)));
	}

	@Override
	protected String createHtmlLayout() {
		return HTML_LAYOUT;
	}
}
