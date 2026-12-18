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
import java.util.Date;

import com.vaadin.v7.ui.AbstractField;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;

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
import de.symeda.sormas.ui.utils.DateTimeField;
import de.symeda.sormas.ui.utils.FieldAccessHelper;
import de.symeda.sormas.ui.utils.FieldHelper;
import de.symeda.sormas.ui.utils.NullableOptionGroup;

public class TreatmentForm extends AbstractEditForm<TreatmentDto> {

	private static final long serialVersionUID = 1L;

	private static final String HTML_LAYOUT = fluidRowLocs(TreatmentDto.TREATMENT_TYPE, TreatmentDto.TREATMENT_DETAILS)
		+ loc(TreatmentDto.TYPE_OF_DRUG)
		+ fluidRowLocs(TreatmentDto.TREATMENT_DATE_TIME, TreatmentDto.EXECUTING_CLINICIAN)
		+ fluidRowLocs(TreatmentDto.DOSE, TreatmentDto.ROUTE)
		+ loc(TreatmentDto.ROUTE_DETAILS)
		+ loc(TreatmentDto.ADDITIONAL_NOTES);

	public TreatmentForm(boolean create, boolean isPseudonymized, boolean inJurisdiction) {
		super(
			TreatmentDto.class,
			TreatmentDto.I18N_PREFIX,
			true,
			new FieldVisibilityCheckers(),
			FieldAccessHelper.getFieldAccessCheckers(inJurisdiction, isPseudonymized));

		setWidth(680, Unit.PIXELS);

		if (create) {
			hideValidationUntilNextCommit();
		}
	}

	@Override
	protected void addFields() {

		ComboBox treatmentTypeField = addField(TreatmentDto.TREATMENT_TYPE, ComboBox.class);
		treatmentTypeField.setImmediate(true);
		TextField treatmentDetailsField = addField(TreatmentDto.TREATMENT_DETAILS, TextField.class);
		addField(TreatmentDto.TYPE_OF_DRUG, NullableOptionGroup.class);
		addField(TreatmentDto.TREATMENT_DATE_TIME, DateTimeField.class);
		addField(TreatmentDto.EXECUTING_CLINICIAN, TextField.class);
		addField(TreatmentDto.DOSE, TextField.class);
		ComboBox routeField = addField(TreatmentDto.ROUTE, ComboBox.class);
		addField(TreatmentDto.ROUTE_DETAILS, TextField.class);
		addField(TreatmentDto.ADDITIONAL_NOTES, TextArea.class).setRows(6);

		initializeAccessAndAllowedAccesses();

		setRequired(true, TreatmentDto.TREATMENT_TYPE, TreatmentDto.TREATMENT_DATE_TIME);
		if (isEditableAllowed(TreatmentDto.TREATMENT_DETAILS)) {
			FieldHelper.setRequiredWhen(
				getFieldGroup(),
				treatmentTypeField,
				Arrays.asList(TreatmentDto.TREATMENT_DETAILS),
				Arrays.asList(TreatmentType.OTHER, TreatmentType.DRUG_INTAKE));
		}
		if (isEditableAllowed(TreatmentDto.ROUTE_DETAILS)) {
			FieldHelper.setRequiredWhen(getFieldGroup(), routeField, Arrays.asList(TreatmentDto.ROUTE_DETAILS), Arrays.asList(TreatmentRoute.OTHER));
		}

		FieldHelper.setVisibleWhen(getFieldGroup(), TreatmentDto.ROUTE_DETAILS, TreatmentDto.ROUTE, Arrays.asList(TreatmentRoute.OTHER), true);
		FieldHelper
			.setVisibleWhen(getFieldGroup(), TreatmentDto.TYPE_OF_DRUG, TreatmentDto.TREATMENT_TYPE, Arrays.asList(TreatmentType.DRUG_INTAKE), true);

		treatmentTypeField.addValueChangeListener(e -> {
			if (e.getProperty().getValue() == TreatmentType.DRUG_INTAKE) {
				treatmentDetailsField.setCaption(I18nProperties.getPrefixCaption(TreatmentDto.I18N_PREFIX, TreatmentDto.DRUG_INTAKE_DETAILS));
			} else {
				treatmentDetailsField.setCaption(I18nProperties.getPrefixCaption(TreatmentDto.I18N_PREFIX, TreatmentDto.TREATMENT_DETAILS));
			}
		});
	}

	/**
	 * #13444 - Blocks a treatment date before the date its prescription was issued. Only the days are compared. Example:
	 * prescription issued on 18 Jun 2025, treatment on 17 Jun 2025 -> "Treatment date & time has to be after or on the same day as
	 * Date prescription issued (6/18/2025)"; 18 Jun 2025 at any time is allowed.
	 *
	 * @param prescription
	 *            the prescription of the treatment, {@code null} for a treatment without one: then nothing is added
	 */
	public void addPrescriptionDateValidator(PrescriptionDto prescription) {

		AbstractField<Date> treatmentDateField = getField(TreatmentDto.TREATMENT_DATE_TIME);
		if (prescription == null || prescription.getPrescriptionDate() == null || treatmentDateField == null) {
			return;
		}

		String prescriptionDateCaption = I18nProperties.getPrefixCaption(PrescriptionDto.I18N_PREFIX, PrescriptionDto.PRESCRIPTION_DATE) + " ("
			+ DateFormatHelper.formatDate(prescription.getPrescriptionDate()) + ")";
		treatmentDateField.addValidator(
			new DateComparisonValidator(
				treatmentDateField,
				prescription.getPrescriptionDate(),
				false,
				false,
				I18nProperties.getValidationError(Validations.afterDate, treatmentDateField.getCaption(), prescriptionDateCaption)));

		// the create form hides errors until the first save: show this one as soon as the date is changed
		treatmentDateField.addValueChangeListener(e -> treatmentDateField.setValidationVisible(!treatmentDateField.isValid()));
	}

	@Override
	protected String createHtmlLayout() {
		return HTML_LAYOUT;
	}
}
