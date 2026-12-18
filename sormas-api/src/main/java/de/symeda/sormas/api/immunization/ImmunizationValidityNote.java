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

package de.symeda.sormas.api.immunization;

import de.symeda.sormas.api.i18n.Strings;

/**
 * Explains how a suggested validity date was determined, or why it could not be determined.
 * Warnings mean that a date was left empty; the other notes explain a date that was filled by a fallback.
 */
public enum ImmunizationValidityNote {

	/** Number of doses entered, but no date of the most recent dose to calculate from. */
	DOSE_DATE_MISSING(Strings.messageImmunizationValidityDoseDateMissing, true),
	/** The disease requires a number of doses, but none was entered. */
	NUMBER_OF_DOSES_MISSING(Strings.messageImmunizationValidityNumberOfDosesMissing, true),
	/** Fewer doses than the disease requires were entered. */
	NUMBER_OF_DOSES_INSUFFICIENT(Strings.messageImmunizationValidityNumberOfDosesInsufficient, true),
	/** No vaccination protection is configured for the disease: valid from falls back to the date of the most recent dose. */
	VALID_FROM_NO_PROTECTION_CONFIGURED(Strings.messageImmunizationValidityValidFromNoProtectionConfigured, false),
	/** Vaccination protection is configured without a start offset: valid from falls back to the date of the most recent dose. */
	VALID_FROM_NO_START_OFFSET(Strings.messageImmunizationValidityValidFromNoStartOffset, false),
	/** No vaccination protection is configured for the disease: valid until falls back to lifelong. */
	VALID_UNTIL_NO_PROTECTION_CONFIGURED(Strings.messageImmunizationValidityValidUntilNoProtectionConfigured, false),
	/** Vaccination protection is configured, but neither a duration nor lifelong protection: valid until is left empty. */
	VALID_UNTIL_NO_DURATION(Strings.messageImmunizationValidityValidUntilNoDuration, true);

	private final String messageKey;
	private final boolean warning;

	ImmunizationValidityNote(String messageKey, boolean warning) {
		this.messageKey = messageKey;
		this.warning = warning;
	}

	public String getMessageKey() {
		return messageKey;
	}

	public boolean isWarning() {
		return warning;
	}
}
