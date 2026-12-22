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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.vaadin.server.AbstractErrorMessage.ContentMode;
import com.vaadin.server.UserError;
import com.vaadin.shared.ui.ErrorLevel;
import com.vaadin.v7.data.Property;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Field;

import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.PresentCondition;
import de.symeda.sormas.api.utils.DateComparator;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.ui.utils.DateFormatHelper;
import de.symeda.sormas.ui.utils.NullableOptionGroup;

/**
 * #13414 - Hospitalization rules for a deceased person, used by {@link HospitalizationForm} and
 * {@link PreviousHospitalizationEditForm}. Each form needs its own instance, see {@link #copyForAnotherForm()}.
 * <p>
 * Blocked (saving is not possible):
 * <ul>
 * <li>Admission, isolation and ICU start entered after the date of death, see {@link #addLatestDateValidator(Field)}. The date
 * of death is decisive: when it is set, this applies whatever the present condition is (also ALIVE or UNKNOWN). The same day is
 * allowed, as a patient can die in hospital. Without a date of death, a deceased person is limited by the date of burial.</li>
 * <li>"Currently / still hospitalized" = YES entered for a deceased person, see
 * {@link #addNotHospitalizedNowValidator(NullableOptionGroup, String)}. A person admitted and died on the same day is entered
 * as admitted = YES, currently hospitalized = NO, discharge on the day of death.</li>
 * </ul>
 * Only a warning (saving stays possible), as the data may be correct or cannot be judged:
 * <ul>
 * <li>Discharge / transfer and ICU end after the date of death: these are often recorded later, e.g. on the next working day,
 * see {@link #addLatestDateWarning(Field)}.</li>
 * <li>"Currently / still hospitalized" = YES that was already saved, e.g. before the person was marked as dead.</li>
 * <li>Admission, isolation and ICU start after the date of death that were already saved, e.g. before the date of death was
 * entered; changing such a date to another date after the date of death is blocked again.</li>
 * <li>A deceased person without date of death, see {@link #updateDeathDateUnknownWarning(NullableOptionGroup)}.</li>
 * </ul>
 * A DEAD or BURIED person with a date of death gets one single error message for all blocked fields, on the first of them.
 * Example: date of death 8 Dec 2026, "Currently hospitalized?" = YES and admission on 9 Dec 2026 -> only "The person died on
 * 12/8/2026. A deceased person cannot be currently hospitalized. Please answer NO and enter the date of discharge or transfer.
 * Date of visit or admission cannot be after the date of death.". In all other cases every field shows its own message, e.g.
 * present condition UNKNOWN with date of death 1 Dec 2026 and admission on 2 Dec 2026 -> "Date of visit or admission has to be
 * before or on the same day as Date of death (12/1/2026)". Dates are in the user's date format.
 * <p>
 * Fields that are hidden, disabled or read-only are never checked, so old values the user cannot see or change never block
 * saving.
 */
public class HospitalizationDeathDateRules implements Serializable {

	private static final long serialVersionUID = 1L;

	private final boolean deceased;
	private final boolean deathDateUnknown;
	private final boolean singleDeathMessage;
	private final Date latestAllowedDate;
	private final String latestAllowedDateCaption;

	/**
	 * Blocking fields of one form, in the order they appear in the single message. The value is the validation key of a
	 * "currently / still hospitalized" field, {@code null} for a date field.
	 */
	private final Map<Field<?>, String> blockingFields = new LinkedHashMap<>();
	/**
	 * Date fields of one form that only get a warning after {@link #latestAllowedDate}.
	 */
	private final List<DateField> warningDateFields = new ArrayList<>();
	/**
	 * Warnings currently shown on blocking date fields for an already saved date after {@link #latestAllowedDate}. Kept to remove
	 * only these warnings later: other code uses the same error indicator, e.g. the hint on the date of admission that it is
	 * before the symptom onset.
	 */
	private final Map<DateField, UserError> savedDateWarnings = new HashMap<>();

	/**
	 * @param caze
	 *            the case the hospitalization belongs to; may be {@code null}, then only the person is checked
	 * @param person
	 *            the case person; may be {@code null} (e.g. not loadable), then only the case outcome is checked
	 */
	public HospitalizationDeathDateRules(CaseDataDto caze, PersonDto person) {

		Date deathDate = person != null ? person.getDeathDate() : null;
		Date burialDate = person != null ? person.getBurialDate() : null;
		PresentCondition presentCondition = person != null ? person.getPresentCondition() : null;
		boolean deadOrBuried = presentCondition == PresentCondition.DEAD || presentCondition == PresentCondition.BURIED;
		boolean outcomeDeceased = caze != null && caze.getOutcome() == CaseOutcome.DECEASED;

		deceased = deathDate != null || deadOrBuried || outcomeDeceased;
		deathDateUnknown = deceased && deathDate == null;
		singleDeathMessage = deathDate != null && deadOrBuried;

		if (deathDate != null) {
			latestAllowedDate = deathDate;
			latestAllowedDateCaption = I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.DEATH_DATE);
		} else if (deceased && burialDate != null) {
			latestAllowedDate = burialDate;
			latestAllowedDateCaption = I18nProperties.getPrefixCaption(PersonDto.I18N_PREFIX, PersonDto.BURIAL_DATE);
		} else {
			latestAllowedDate = null;
			latestAllowedDateCaption = null;
		}
	}

	private HospitalizationDeathDateRules(HospitalizationDeathDateRules source) {

		deceased = source.deceased;
		deathDateUnknown = source.deathDateUnknown;
		singleDeathMessage = source.singleDeathMessage;
		latestAllowedDate = source.latestAllowedDate;
		latestAllowedDateCaption = source.latestAllowedDateCaption;
	}

	/**
	 * @return the same rules without any registered field, for another form; e.g. each previous hospitalization popup gets a
	 *         copy, so that its fields never show up in the messages of the main hospitalization form
	 */
	public HospitalizationDeathDateRules copyForAnotherForm() {
		return new HospitalizationDeathDateRules(this);
	}

	/**
	 * @return {@code true} if the person has a date of death, is DEAD or BURIED, or the case outcome is DECEASED
	 */
	public boolean isDeceased() {
		return deceased;
	}

	/**
	 * @return {@code true} if the person is deceased (see {@link #isDeceased()}) but has no date of death; then only a warning
	 *         is shown, see {@link #updateDeathDateUnknownWarning(NullableOptionGroup)}
	 */
	public boolean isDeathDateUnknown() {
		return deathDateUnknown;
	}

	/**
	 * @return the date of death, or without it the date of burial of a deceased person, or {@code null} if no date limits the
	 *         hospitalization
	 */
	public Date getLatestAllowedDate() {
		return latestAllowedDate;
	}

	/**
	 * Blocks a date after {@link #getLatestAllowedDate()} entered in the given field; the same day is allowed. An already saved
	 * date after it only gets a warning. Does nothing if there is no such date or the field is no {@link DateField}.
	 * Example: present condition UNKNOWN, date of death 1 Dec 2026, "Date of isolation" set to 2 Dec 2026 -> invalid with "Date
	 * of isolation has to be before or on the same day as Date of death (12/1/2026)". With present condition DEAD the single
	 * message is used instead, see the class description. "Date of isolation" 2 Dec 2026 saved before the date of death was
	 * entered -> valid, with the warning "Date of isolation should normally not be after Date of death (12/1/2026). You are still
	 * allowed to save."
	 */
	public void addLatestDateValidator(Field<?> field) {

		if (latestAllowedDate == null || !(field instanceof DateField)) {
			return;
		}

		DateField dateField = (DateField) field;
		blockingFields.put(dateField, null);
		dateField.addValidator(value -> {
			if (!breaksBlockingRule(dateField)) {
				return;
			}
			throw new InvalidValueException(
				singleDeathMessage
					? buildSingleDeathMessage()
					: I18nProperties.getValidationError(
						Validations.beforeDateWithDate,
						dateField.getCaption(),
						latestAllowedDateCaption,
						DateFormatHelper.formatDate(latestAllowedDate)));
		});
		dateField.addValueChangeListener(e -> onRuleFieldChanged());
	}

	/**
	 * Only warns about a date after {@link #getLatestAllowedDate()} in the given field, saving stays possible. Meant for dates
	 * that are often recorded later, like the discharge of a patient who died in hospital. Does nothing if there is no such date
	 * or the field is no {@link DateField}.
	 * Example: date of death 9 Dec 2026, "Date of discharge or transfer" set to 10 Dec 2026 -> warning "Date of discharge or
	 * transfer should normally not be after Date of death (12/9/2026). You are still allowed to save."
	 */
	public void addLatestDateWarning(Field<?> field) {

		if (latestAllowedDate == null || !(field instanceof DateField)) {
			return;
		}

		DateField dateField = (DateField) field;
		warningDateFields.add(dateField);
		dateField.addValueChangeListener(e -> onRuleFieldChanged());
		updateWarnings();
	}

	/**
	 * Blocks the answer YES in a "currently / still hospitalized" field of a deceased person, when the user enters it. A YES
	 * that was already saved (e.g. before the person was marked as dead) only gets a warning, see {@link #updateWarnings()}.
	 * Example: present condition DEAD, user sets "Currently hospitalized?" to YES -> invalid with the message of
	 * {@code validationKey}; the form was opened with YES already saved -> warning "The person has died, but "Currently
	 * hospitalized?" is answered with YES. Please answer NO and enter the date of discharge or transfer. You are still allowed to
	 * save."
	 *
	 * @param validationKey
	 *            e.g. {@link Validations#deceasedPersonCurrentlyHospitalized}
	 */
	public void addNotHospitalizedNowValidator(NullableOptionGroup field, String validationKey) {

		if (field == null || !deceased) {
			return;
		}

		blockingFields.put(field, validationKey);
		field.addValidator(value -> {
			if (!breaksBlockingRule(field)) {
				return;
			}
			throw new InvalidValueException(
				singleDeathMessage ? buildSingleDeathMessage() : I18nProperties.getValidationError(validationKey));
		});
		field.addValueChangeListener(e -> onRuleFieldChanged());
		updateWarnings();
	}

	/**
	 * Shows or removes the warnings of {@link #addLatestDateWarning(Field)} and of an already saved "currently / still
	 * hospitalized" = YES. Called on every change of a registered field; the form also calls it when fields are enabled or
	 * disabled by other fields, e.g. "admitted as inpatient".
	 */
	public void updateWarnings() {

		for (DateField dateField : warningDateFields) {
			dateField.setComponentError(
				isShownAndEditable(dateField) && isAfterLatestAllowedDate(dateField.getValue())
					? warning(afterLatestAllowedDateWarning(dateField))
					: null);
		}

		for (Field<?> field : blockingFields.keySet()) {
			if (field instanceof DateField) {
				updateSavedDateWarning((DateField) field);
			} else if (field instanceof NullableOptionGroup) {
				NullableOptionGroup optionGroup = (NullableOptionGroup) field;
				optionGroup.setComponentError(
					isShownAndEditable(optionGroup) && isYes(optionGroup) && isSavedAsYes(optionGroup)
						? warning(I18nProperties.getValidationError(Validations.deceasedPersonHospitalizedNowSoft, optionGroup.getCaption()))
						: null);
			}
		}
	}

	/**
	 * Shows the warning of {@link #afterLatestAllowedDateWarning(DateField)} on a blocking date field whose already saved date is
	 * after {@link #latestAllowedDate}, and removes it again once it no longer applies. Only removes its own warning, never one
	 * set by other code.
	 * Example: admission 3 Dec 2026 saved before the date of death 1 Dec 2026 was entered -> warning "Date of admission should
	 * normally not be after Date of death (12/1/2026). You are still allowed to save."; admission changed to 25 Nov 2026 -> the
	 * warning disappears.
	 */
	private void updateSavedDateWarning(DateField dateField) {

		if (isShownAndEditable(dateField) && isAfterLatestAllowedDate(dateField.getValue()) && isSavedDate(dateField)) {
			UserError savedDateWarning = warning(afterLatestAllowedDateWarning(dateField));
			dateField.setComponentError(savedDateWarning);
			savedDateWarnings.put(dateField, savedDateWarning);
			return;
		}

		UserError shownWarning = savedDateWarnings.remove(dateField);
		if (shownWarning != null && dateField.getComponentError() == shownWarning) {
			dateField.setComponentError(null);
		}
	}

	/**
	 * @return e.g. "Date of discharge or transfer should normally not be after Date of death (12/9/2026). You are still allowed to
	 *         save."
	 */
	private String afterLatestAllowedDateWarning(DateField dateField) {
		return I18nProperties.getValidationError(
			Validations.beforeDateSoft,
			dateField.getCaption(),
			latestAllowedDateCaption + " (" + DateFormatHelper.formatDate(latestAllowedDate) + ")");
	}

	/**
	 * Shows (or removes) the soft warning that the date of death is unknown on the "admitted as inpatient" field. Saving stays
	 * possible.
	 * Example: present condition BURIED without date of death and burial, admitted = YES -> warning "The date of death of this
	 * person is unknown. Please check that the hospitalization took place before the death."; admitted = NO -> no warning.
	 */
	public void updateDeathDateUnknownWarning(NullableOptionGroup admittedField) {

		if (admittedField == null) {
			return;
		}

		admittedField.setComponentError(
			deathDateUnknown && isYes(admittedField)
				? warning(I18nProperties.getValidationError(Validations.deceasedPersonDeathDateUnknownHospitalization))
				: null);
	}

	/**
	 * Re-evaluates all registered fields, so that the error indicator of the single message moves to the new first blocking
	 * field, and updates the warnings.
	 */
	private void onRuleFieldChanged() {

		blockingFields.keySet().forEach(Field::markAsDirty);
		updateWarnings();
	}

	/**
	 * @return the single message naming every blocking field that breaks a rule.
	 *         Example: "The person died on 12/8/2026. A deceased person cannot be currently hospitalized. Please answer NO and
	 *         enter the date of discharge or transfer. Date of visit or admission, Date of isolation cannot be after the date of
	 *         death."
	 */
	private String buildSingleDeathMessage() {

		List<String> parts = new ArrayList<>();
		parts.add(I18nProperties.getValidationError(Validations.deceasedPersonDiedOn, DateFormatHelper.formatDate(latestAllowedDate)));
		List<String> dateCaptions = new ArrayList<>();
		for (Map.Entry<Field<?>, String> entry : blockingFields.entrySet()) {
			if (!isBlockingViolation(entry.getKey())) {
				continue;
			}
			if (entry.getValue() != null) {
				parts.add(I18nProperties.getValidationError(entry.getValue()));
			} else if (StringUtils.isNotBlank(entry.getKey().getCaption())) {
				dateCaptions.add(entry.getKey().getCaption());
			}
		}
		if (!dateCaptions.isEmpty()) {
			parts.add(I18nProperties.getValidationError(Validations.deceasedPersonDatesAfterDeath, String.join(", ", dateCaptions)));
		}
		return String.join(" ", parts);
	}

	/**
	 * @return {@code true} if the field breaks a blocking rule; with the single message only the first breaking field does, so
	 *         that the message is shown once
	 */
	private boolean breaksBlockingRule(Field<?> field) {

		if (!singleDeathMessage) {
			return isBlockingViolation(field);
		}
		for (Field<?> registeredField : blockingFields.keySet()) {
			if (isBlockingViolation(registeredField)) {
				return registeredField == field;
			}
		}
		return false;
	}

	/**
	 * @return {@code true} if the field is shown and editable and holds a date after {@link #latestAllowedDate} (compared by
	 *         day) that was not already saved, or a YES in a "currently / still hospitalized" field that was not already saved
	 */
	private boolean isBlockingViolation(Field<?> field) {

		if (!isShownAndEditable(field)) {
			return false;
		}
		if (field instanceof NullableOptionGroup) {
			NullableOptionGroup optionGroup = (NullableOptionGroup) field;
			return isYes(optionGroup) && !isSavedAsYes(optionGroup);
		}
		if (field instanceof DateField) {
			DateField dateField = (DateField) field;
			return isAfterLatestAllowedDate(dateField.getValue()) && !isSavedDate(dateField);
		}
		return false;
	}

	/**
	 * @return {@code true} if the field holds the same day as the value bound to it, i.e. the saved one. Fields are buffered, so
	 *         the bound value only changes when the form is saved. A new previous hospitalization has no saved date.
	 */
	private boolean isSavedDate(DateField field) {

		Date value = field.getValue();
		Property<?> dataSource = field.getPropertyDataSource();
		if (value == null || dataSource == null) {
			return false;
		}
		Object savedValue = dataSource.getValue();
		return savedValue instanceof Date && DateComparator.getDateInstance().compare(value, (Date) savedValue) == 0;
	}

	private boolean isAfterLatestAllowedDate(Date date) {
		return date != null && latestAllowedDate != null && DateComparator.getDateInstance().compare(date, latestAllowedDate) > 0;
	}

	private boolean isYes(NullableOptionGroup field) {
		return YesNoUnknown.YES.equals(field.getNullableValue());
	}

	/**
	 * @return {@code true} if the value bound to the field, i.e. the saved one, is YES. Fields are buffered, so the bound value
	 *         only changes when the form is saved.
	 */
	private boolean isSavedAsYes(NullableOptionGroup field) {

		Property<?> dataSource = field.getPropertyDataSource();
		if (dataSource == null) {
			return false;
		}
		Object savedValue = dataSource.getValue();
		return YesNoUnknown.YES.equals(savedValue) || (savedValue instanceof Collection && ((Collection<?>) savedValue).contains(YesNoUnknown.YES));
	}

	private boolean isShownAndEditable(Field<?> field) {
		return field.isVisible() && field.isEnabled() && !field.isReadOnly();
	}

	private UserError warning(String message) {
		return new UserError(message, ContentMode.TEXT, ErrorLevel.WARNING);
	}
}
