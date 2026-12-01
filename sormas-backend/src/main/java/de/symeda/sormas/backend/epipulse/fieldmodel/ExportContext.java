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

package de.symeda.sormas.backend.epipulse.fieldmodel;

import java.util.List;

import de.symeda.sormas.api.epipulse.EpipulseSubjectCode;
import de.symeda.sormas.api.sample.PathogenTestType;

/**
 * Export-level context passed to readers: EpiPulse location code of the server country, the subject code the export was
 * created for, subject-code pathogen test types.
 */
public final class ExportContext {

	private final String serverCountryLocationCode;
	private final EpipulseSubjectCode subjectCode;
	private final List<PathogenTestType> subjectCodePathogenTestTypes;

	public ExportContext(String serverCountryLocationCode, EpipulseSubjectCode subjectCode, List<PathogenTestType> subjectCodePathogenTestTypes) {
		this.serverCountryLocationCode = serverCountryLocationCode;
		this.subjectCode = subjectCode;
		this.subjectCodePathogenTestTypes = subjectCodePathogenTestTypes;
	}

	/**
	 * The subject code selected for the export, which decides how its rows are built. It is not read from the rows: their
	 * {@code subject_code} column holds the text entered for the export, which may be any code (#14472).
	 */
	public EpipulseSubjectCode getSubjectCode() {
		return subjectCode;
	}

	/** EpiPulse location code of the server country, e.g. {@code "LU"} (not a column). */
	public String getServerCountryLocationCode() {
		return serverCountryLocationCode;
	}

	/** Pathogen test types valid for this subject code. */
	public List<PathogenTestType> getSubjectCodePathogenTestTypes() {
		return subjectCodePathogenTestTypes;
	}
}
