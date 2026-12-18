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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import de.symeda.sormas.api.audit.AuditedClass;

/**
 * Suggested validity dates of an immunization, together with the notes explaining how they were determined
 * or why they could not be determined.
 */
@AuditedClass
public class ImmunizationValiditySuggestion implements Serializable {

	private static final long serialVersionUID = -3268046539711934283L;

	private Date validFrom;
	private Date validUntil;
	private Integer requiredDoses;
	private final List<ImmunizationValidityNote> notes = new ArrayList<>();

	/**
	 * @return the valid from date: the one passed in, if any, otherwise the suggested one; {@code null} if it could not be
	 *         determined
	 */
	public Date getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(Date validFrom) {
		this.validFrom = validFrom;
	}

	/**
	 * @return the suggested valid until date; {@code null} if it could not be determined
	 */
	public Date getValidUntil() {
		return validUntil;
	}

	public void setValidUntil(Date validUntil) {
		this.validUntil = validUntil;
	}

	/**
	 * @return the number of doses the disease requires for vaccination protection, if configured
	 */
	public Integer getRequiredDoses() {
		return requiredDoses;
	}

	public void setRequiredDoses(Integer requiredDoses) {
		this.requiredDoses = requiredDoses;
	}

	public List<ImmunizationValidityNote> getNotes() {
		return notes;
	}

	public void addNote(ImmunizationValidityNote note) {
		notes.add(note);
	}
}
